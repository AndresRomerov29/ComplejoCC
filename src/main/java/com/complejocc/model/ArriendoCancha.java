package com.complejocc.model;

import java.time.LocalDate;
import java.time.LocalTime;

public abstract class ArriendoCancha implements Comprobable {
    private int idArriendo;
    private Arrendatario arrendatario;
    private String numeroCancha;
    private LocalDate fechaArriendo;
    private LocalTime horaInicio;
    private int cantidadHoras;
    private boolean iluminacionNocturna;
    private String estado; // ACTIVO, FINALIZADO, CANCELADO

    protected ArriendoCancha() {
        this.estado = "ACTIVO";
    }

    protected ArriendoCancha(Arrendatario arrendatario, String numeroCancha, LocalDate fechaArriendo,
                             LocalTime horaInicio, int cantidadHoras, boolean iluminacionNocturna) {
        setArrendatario(arrendatario);
        setNumeroCancha(numeroCancha);
        setFechaArriendo(fechaArriendo);
        setHoraInicio(horaInicio);
        setCantidadHoras(cantidadHoras);
        this.iluminacionNocturna = iluminacionNocturna;
        this.estado = "ACTIVO";
    }

    // Métodos abstractos polimórficos
    public abstract String getTipoCancha();
    public abstract double getTarifaBaseHora();
    public abstract double getRecargoIluminacionHora();
    public abstract int getMaxHorasPorReserva();
    public abstract int getMaxArriendosPorClienteDia();

    public double calcularSubtotal() {
        return getTarifaBaseHora() * cantidadHoras;
    }

    public double calcularRecargoIluminacion() {
        return iluminacionNocturna ? (getRecargoIluminacionHora() * cantidadHoras) : 0.0;
    }

    public double calcularDescuento() {
        // 10% de descuento sobre el subtotal si arrienda 3 o más horas
        return (cantidadHoras >= 3) ? (calcularSubtotal() * 0.10) : 0.0;
    }

    public double calcularTotal() {
        return calcularSubtotal() + calcularRecargoIluminacion() - calcularDescuento();
    }

    @Override
    public String generarComprobante() {
        return """
               =========================================
               COMPROBANTE DE ARRIENDO - COMPLEJO CC
               =========================================
               ID Reserva   : %d
               Cliente      : %s (%s)
               Disciplina   : %s - Cancha %s
               Fecha        : %s
               Horario      : %s (%d hr/s)
               Iluminación  : %s
               -----------------------------------------
               Subtotal     : $%,.0f
               Iluminación  : $%,.0f
               Descuento    : -$%,.0f
               TOTAL A PAGAR: $%,.0f
               Estado       : %s
               =========================================
               """.formatted(
                idArriendo,
                arrendatario.getNombreCompleto(),
                arrendatario.getRut(),
                getTipoCancha(),
                numeroCancha,
                fechaArriendo,
                horaInicio,
                cantidadHoras,
                iluminacionNocturna ? "Sí" : "No",
                calcularSubtotal(),
                calcularRecargoIluminacion(),
                calcularDescuento(),
                calcularTotal(),
                estado
        );
    }

    public int getIdArriendo() {
        return idArriendo;
    }

    public void setIdArriendo(int idArriendo) {
        this.idArriendo = idArriendo;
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

    public String getNumeroCancha() {
        return numeroCancha;
    }

    public void setNumeroCancha(String numeroCancha) {
        if (numeroCancha == null || numeroCancha.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el identificador o número de cancha.");
        }
        this.numeroCancha = numeroCancha.trim();
    }

    public LocalDate getFechaArriendo() {
        return fechaArriendo;
    }

    public void setFechaArriendo(LocalDate fechaArriendo) {
        if (fechaArriendo == null) {
            throw new IllegalArgumentException("La fecha de arriendo es obligatoria.");
        }
        this.fechaArriendo = fechaArriendo;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        if (horaInicio == null) {
            throw new IllegalArgumentException("La hora de inicio es obligatoria.");
        }
        this.horaInicio = horaInicio;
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

    public boolean isIluminacionNocturna() {
        return iluminacionNocturna;
    }

    public void setIluminacionNocturna(boolean iluminacionNocturna) {
        this.iluminacionNocturna = iluminacionNocturna;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}