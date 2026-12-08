package com.complejocc.dao;

import com.complejocc.config.ConexionBD;
import com.complejocc.model.Arrendatario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArrendatarioDAO {

    public boolean insertar(Arrendatario arrendatario) throws SQLException {
        String sql = "INSERT INTO arrendatario (rut, nombre_completo, telefono, tipo_cliente) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, arrendatario.getRut());
            ps.setString(2, arrendatario.getNombreCompleto());
            ps.setString(3, arrendatario.getTelefono());
            ps.setString(4, arrendatario.getTipoCliente());
            return ps.executeUpdate() > 0;
        }
    }

    public Arrendatario buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, telefono, tipo_cliente FROM arrendatario WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Arrendatario(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getString("telefono"),
                            rs.getString("tipo_cliente")
                    );
                }
            }
        }
        return null;
    }

    public List<Arrendatario> listarTodos() throws SQLException {
        List<Arrendatario> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, tipo_cliente FROM arrendatario ORDER BY nombre_completo";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Arrendatario(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono"),
                        rs.getString("tipo_cliente")
                ));
            }
        }
        return lista;
    }

    public boolean actualizar(Arrendatario arrendatario) throws SQLException {
        String sql = "UPDATE arrendatario SET nombre_completo = ?, telefono = ?, tipo_cliente = ? WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, arrendatario.getNombreCompleto());
            ps.setString(2, arrendatario.getTelefono());
            ps.setString(3, arrendatario.getTipoCliente());
            ps.setString(4, arrendatario.getRut());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM arrendatario WHERE rut = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rut);
            return ps.executeUpdate() > 0;
        }
    }
}