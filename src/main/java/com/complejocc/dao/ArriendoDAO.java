package com.complejocc.dao;

import com.complejocc.config.ConexionBD;
import com.complejocc.model.Arrendatario;
import com.complejocc.model.ArriendoCancha;
import com.complejocc.model.CanchaBasquetbol;
import com.complejocc.model.CanchaFutbol7;
import com.complejocc.model.CanchaPadel;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ArriendoDAO {

    private final ArrendatarioDAO arrendatarioDAO = new ArrendatarioDAO();

    public boolean insertar(ArriendoCancha arriendo) throws SQLException {
        String sql = """
                INSERT INTO arriendo_cancha (
                    codigo_arriendo, id_tipo, rut_arrendatario, numero_cancha,
                    cantidad_horas, fecha_reserva, estado, precio_total,
                    tipo_superficie, cantidad_jugadores,
                    tipo_cierre, cantidad_palas,
                    tipo_piso, iluminacion_nocturna
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, arriendo.getCodigoArriendo());
            ps.setString(3, arriendo.getArrendatario().getRut());
            ps.setInt(4, arriendo.getNumeroCancha());
            ps.setInt(5, arriendo.getCantidadHoras());
            ps.setDate(6, Date.valueOf(arriendo.getFechaReserva()));
            ps.setString(7, arriendo.getEstado());
            ps.setDouble(8, arriendo.calcularTotal());

            // Inicializar columnas específicas en NULL por defecto
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.INTEGER);
            ps.setNull(11, Types.VARCHAR);
            ps.setNull(12, Types.INTEGER);
            ps.setNull(13, Types.VARCHAR);
            ps.setNull(14, Types.BOOLEAN);

            if (arriendo instanceof CanchaFutbol7 f7) {
                ps.setInt(2, 1);
                ps.setString(9, f7.getTipoSuperficie());
                ps.setInt(10, f7.getCantidadJugadores());
            } else if (arriendo instanceof CanchaPadel padel) {
                ps.setInt(2, 2);
                ps.setString(11, padel.getTipoCierre());
                ps.setInt(12, padel.getCantidadPalas());
            } else if (arriendo instanceof CanchaBasquetbol basquet) {
                ps.setInt(2, 3);
                ps.setString(13, basquet.getTipoPiso());
                ps.setBoolean(14, basquet.isIluminacionNocturna());
            } else {
                throw new SQLException("Subclase de ArriendoCancha no soportada.");
            }

            return ps.executeUpdate() > 0;
        }
    }

    public List<ArriendoCancha> listarTodos() throws SQLException {
        List<ArriendoCancha> lista = new ArrayList<>();
        String sql = "SELECT * FROM arriendo_cancha ORDER BY fecha_reserva DESC, codigo_arriendo";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearArriendo(rs));
            }
        }
        return lista;
    }

    public boolean actualizarEstado(String codigoArriendo, String nuevoEstado) throws SQLException {
        String sql = "UPDATE arriendo_cancha SET estado = ? WHERE codigo_arriendo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoArriendo);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String codigoArriendo) throws SQLException {
        String sql = "DELETE FROM arriendo_cancha WHERE codigo_arriendo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoArriendo);
            return ps.executeUpdate() > 0;
        }
    }

    public int contarArriendosClienteEnFecha(String rut, LocalDate fecha) throws SQLException {
        String sql = "SELECT COUNT(*) FROM arriendo_cancha WHERE rut_arrendatario = ? AND fecha_reserva = ? AND estado <> 'Cancelada'";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private ArriendoCancha mapearArriendo(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo_arriendo");
        int idTipo = rs.getInt("id_tipo");
        String rut = rs.getString("rut_arrendatario");
        int numeroCancha = rs.getInt("numero_cancha");
        int cantidadHoras = rs.getInt("cantidad_horas");
        LocalDate fecha = rs.getDate("fecha_reserva").toLocalDate();
        String estado = rs.getString("estado");

        Arrendatario arrendatario = arrendatarioDAO.buscarPorRut(rut);

        return switch (idTipo) {
            case 1 -> new CanchaFutbol7(
                    codigo, arrendatario, numeroCancha, cantidadHoras, fecha, estado,
                    rs.getString("tipo_superficie"),
                    rs.getInt("cantidad_jugadores")
            );
            case 2 -> new CanchaPadel(
                    codigo, arrendatario, numeroCancha, cantidadHoras, fecha, estado,
                    rs.getString("tipo_cierre"),
                    rs.getInt("cantidad_palas")
            );
            case 3 -> new CanchaBasquetbol(
                    codigo, arrendatario, numeroCancha, cantidadHoras, fecha, estado,
                    rs.getString("tipo_piso"),
                    rs.getBoolean("iluminacion_nocturna")
            );
            default -> throw new SQLException("Tipo de cancha desconocido en BD: " + idTipo);
        };
    }
}