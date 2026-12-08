package com.complejocc.model;

import java.time.LocalDate;

public abstract class ArriendoCancha implements Comprobable {
    private String codigoArriendo;
    private Arrendatario arrendatario;
    private int numeroCancha;
    private int cantidadHoras;
    private LocalDate fechaReserva;
    private String estado; // Agendada, Check-in, En juego, Tiempo finalizado

    protected ArriendoCancha() {
        this.estado = "Agendada";
    }

    protected ArriendoCancha(String codigoArriendo, Arrendatario arrendatario, int numeroCancha,
                             int cantidadHoras, LocalDate fechaReserva, String estado) {
        setCodigoArriendo(codigoArriendo);
        setArrendatario(arrendatario);
        setNumeroCancha(numeroCancha);
        setCantidadHoras(cantidadHoras);
        setFechaReserva(fechaReserva);
        setEstado(estado);
    }

    public abstract String getTipoCancha();
    public abstract double getTarifaBaseHora();
    public abstract int getMaxHorasPorReserva();
    public abstract int getMaxArriendosPorClienteDia();

    public double calcularSubtotal() {
        return getTarifaBaseHora() * cantidadHoras;
    }

    public double calcularDescuento() {
        // 15% de descuento si es cliente Frecuente
        if (arrendatario != null && "Frecuente".equalsIgnoreCase(arrendatario.getTipoCliente())) {
            return calcularSubtotal() * 0.15;
        }
        return 0.0;
    }

    public double calcularTotal() {
        return calcularSubtotal() - calcularDescuento();
    }

    @Override
    public String generarComprobante() {
        return """
               =========================================
               COMPROBANTE DE ARRIENDO - COMPLEJO CC
               =========================================
               Código       : %s
               Cliente      : %s (%s) - %s
               Disciplina   : %s - Cancha #%d
               Fecha        : %s (%d hr/s)
               Estado       : %s
               -----------------------------------------
               Subtotal     : $%,.0f
               Descuento    : -$%,.0f
               TOTAL A PAGAR: $%,.0f
               =========================================
               """.formatted(
                codigoArriendo,
                arrendatario.getNombreCompleto(),
                arrendatario.getRut(),
                arrendatario.getTipoCliente(),
                getTipoCancha(),
                numeroCancha,
                fechaReserva,
                cantidadHoras,
                estado,
                calcularSubtotal(),
                calcularDescuento(),
                calcularTotal()
        );
    }

    public String getCodigoArriendo() {
        return codigoArriendo;
    }

    public void setCodigoArriendo(String codigoArriendo) {
        if (codigoArriendo == null || !codigoArriendo.trim().matches("CAN-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener formato CAN-XXXX (ej: CAN-0190).");
        }
        this.codigoArriendo = codigoArriendo.trim().toUpperCase();
    }

    public Arrendatario getArrendatario() {
        return arrendatario;
    }

    public void setArrendatario(Arrendatario arrendatario) {
        if (arrendatario == null) {
            throw new IllegalArgumentException("Debe asociar un arrendatario válido.");
        }
        this.arrendatario = arrendatario;
    }

    public int getNumeroCancha() {
        return numeroCancha;
    }

    public void setNumeroCancha(int numeroCancha) {
        if (numeroCancha < 1 || numeroCancha > 10) {
            throw new IllegalArgumentException("El número de cancha debe estar entre 1 y 10.");
        }
        this.numeroCancha = numeroCancha;
    }

    public int getCantidadHoras() {
        return cantidadHoras;
    }

    public void setCantidadHoras(int cantidadHoras) {
        if (cantidadHoras < 1 || cantidadHoras > getMaxHorasPorReserva()) {
            throw new IllegalArgumentException(
                    "Para " + getTipoCancha() + " las horas deben estar entre 1 y " + getMaxHorasPorReserva() + "."
            );
        }
        this.cantidadHoras = cantidadHoras;
    }

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDate fechaReserva) {
        if (fechaReserva == null) {
            throw new IllegalArgumentException("La fecha de reserva es obligatoria.");
        }
        this.fechaReserva = fechaReserva;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()) {
            this.estado = "Agendada";
            return;
        }
        this.estado = estado.trim();
    }
}