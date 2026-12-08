package com.complejocc.repository;

import com.complejocc.dao.ArrendatarioDAO;
import com.complejocc.dao.ArriendoDAO;
import com.complejocc.model.Arrendatario;
import com.complejocc.model.ArriendoCancha;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ComplejoRepository {
    private final ArrendatarioDAO arrendatarioDAO;
    private final ArriendoDAO arriendoDAO;

    public ComplejoRepository() {
        this.arrendatarioDAO = new ArrendatarioDAO();
        this.arriendoDAO = new ArriendoDAO();
    }

    // ==================== GESTIÓN DE ARRENDATARIOS ====================

    public boolean registrarArrendatario(Arrendatario arrendatario) throws SQLException {
        if (arrendatario == null) {
            throw new IllegalArgumentException("Datos de arrendatario obligatorios.");
        }
        Arrendatario existente = arrendatarioDAO.buscarPorRut(arrendatario.getRut());
        if (existente != null) {
            throw new IllegalArgumentException("Ya existe un arrendatario registrado con el RUT " + arrendatario.getRut() + ".");
        }
        return arrendatarioDAO.insertar(arrendatario);
    }

    public boolean actualizarArrendatario(Arrendatario arrendatario) throws SQLException {
        if (arrendatario == null) {
            throw new IllegalArgumentException("Datos de arrendatario obligatorios.");
        }
        return arrendatarioDAO.actualizar(arrendatario);
    }

    public boolean eliminarArrendatario(String rut) throws SQLException {
        String rutFormateado = Arrendatario.formatearRut(rut);
        List<ArriendoCancha> arriendos = arriendoDAO.listarTodos();
        boolean tieneReservas = arriendos.stream()
                .anyMatch(a -> a.getArrendatario().getRut().equalsIgnoreCase(rutFormateado));
        if (tieneReservas) {
            throw new IllegalStateException("No se puede eliminar el cliente porque tiene arriendos registrados.");
        }
        return arrendatarioDAO.eliminar(rutFormateado);
    }

    public Arrendatario buscarArrendatarioPorRut(String rut) throws SQLException {
        if (!Arrendatario.validarRut(rut)) {
            throw new IllegalArgumentException("El formato o dígito verificador del RUT es inválido.");
        }
        return arrendatarioDAO.buscarPorRut(Arrendatario.formatearRut(rut));
    }

    public List<Arrendatario> listarArrendatarios() throws SQLException {
        return arrendatarioDAO.listarTodos();
    }

    // ==================== GESTIÓN DE ARRIENDOS ====================

    public boolean registrarArriendo(ArriendoCancha nuevoArriendo) throws SQLException {
        if (nuevoArriendo == null) {
            throw new IllegalArgumentException("Debe completar los datos del arriendo.");
        }

        // 1. Validar que el cliente exista en la base de datos
        Arrendatario clienteBD = arrendatarioDAO.buscarPorRut(nuevoArriendo.getArrendatario().getRut());
        if (clienteBD == null) {
            throw new IllegalArgumentException("El arrendatario no está registrado en el sistema.");
        }
        nuevoArriendo.setArrendatario(clienteBD);

        List<ArriendoCancha> todos = arriendoDAO.listarTodos();

        // 2. Validar código único
        boolean codigoExiste = todos.stream()
                .anyMatch(a -> a.getCodigoArriendo().equalsIgnoreCase(nuevoArriendo.getCodigoArriendo()));
        if (codigoExiste) {
            throw new IllegalArgumentException("El código de arriendo " + nuevoArriendo.getCodigoArriendo() + " ya existe.");
        }

        LocalDate fecha = nuevoArriendo.getFechaReserva();

        // 3. Validar disponibilidad de cancha (mismo tipo, mismo número y misma fecha sin finalizar)
        boolean canchaOcupada = todos.stream().anyMatch(a ->
                a.getTipoCancha().equalsIgnoreCase(nuevoArriendo.getTipoCancha()) &&
                        a.getNumeroCancha() == nuevoArriendo.getNumeroCancha() &&
                        a.getFechaReserva().equals(fecha) &&
                        !"Tiempo finalizado".equalsIgnoreCase(a.getEstado())
        );
        if (canchaOcupada) {
            throw new IllegalStateException(
                    "La cancha #" + nuevoArriendo.getNumeroCancha() + " de " + nuevoArriendo.getTipoCancha() +
                            " ya se encuentra reservada para el " + fecha + "."
            );
        }

        // 4. Validar límite diario de arriendos por cliente según disciplina
        long arriendosClienteMismoDia = todos.stream().filter(a ->
                a.getArrendatario().getRut().equalsIgnoreCase(clienteBD.getRut()) &&
                        a.getTipoCancha().equalsIgnoreCase(nuevoArriendo.getTipoCancha()) &&
                        a.getFechaReserva().equals(fecha)
        ).count();

        if (arriendosClienteMismoDia >= nuevoArriendo.getMaxArriendosPorClienteDia()) {
            throw new IllegalStateException(
                    "El cliente alcanzó el máximo de " + nuevoArriendo.getMaxArriendosPorClienteDia() +
                            " arriendo(s) diario(s) para " + nuevoArriendo.getTipoCancha() + "."
            );
        }

        return arriendoDAO.insertar(nuevoArriendo);
    }

    public boolean avanzarEstadoArriendo(String codigoArriendo) throws SQLException {
        ArriendoCancha arriendo = arriendoDAO.listarTodos().stream()
                .filter(a -> a.getCodigoArriendo().equalsIgnoreCase(codigoArriendo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el arriendo " + codigoArriendo + "."));

        String siguienteEstado = switch (arriendo.getEstado()) {
            case "Agendada" -> "Check-in";
            case "Check-in" -> "En juego";
            case "En juego" -> "Tiempo finalizado";
            case "Tiempo finalizado" -> throw new IllegalStateException("Este arriendo ya finalizó su tiempo.");
            default -> "Agendada";
        };

        return arriendoDAO.actualizarEstado(codigoArriendo, siguienteEstado);
    }

    public boolean eliminarArriendo(String codigoArriendo) throws SQLException {
        return arriendoDAO.eliminar(codigoArriendo);
    }

    public List<ArriendoCancha> listarArriendos() throws SQLException {
        return arriendoDAO.listarTodos();
    }

    public String generarSiguienteCodigo() throws SQLException {
        List<ArriendoCancha> todos = arriendoDAO.listarTodos();
        int maxNum = 100;
        for (ArriendoCancha a : todos) {
            try {
                int num = Integer.parseInt(a.getCodigoArriendo().replace("CAN-", ""));
                if (num > maxNum) {
                    maxNum = num;
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return String.format("CAN-%04d", maxNum + 1);
    }
}