package com.complejocc.model;

import java.time.LocalDate;

public class CanchaFutbol7 extends ArriendoCancha {
    private String tipoSuperficie;   // Pasto Natural / Pasto Sintético
    private int cantidadJugadores;   // 10 a 16

    public CanchaFutbol7() {
        super();
    }

    public CanchaFutbol7(String codigoArriendo, Arrendatario arrendatario, int numeroCancha,
                         int cantidadHoras, LocalDate fechaReserva, String estado,
                         String tipoSuperficie, int cantidadJugadores) {
        super(codigoArriendo, arrendatario, numeroCancha, cantidadHoras, fechaReserva, estado);
        setTipoSuperficie(tipoSuperficie);
        setCantidadJugadores(cantidadJugadores);
    }

    @Override
    public String getTipoCancha() {
        return "Fútbol 7";
    }

    @Override
    public double getTarifaBaseHora() {
        return 30000.0;
    }

    @Override
    public int getMaxHorasPorReserva() {
        return 4;
    }

    @Override
    public int getMaxArriendosPorClienteDia() {
        return 2;
    }

    @Override
    public double calcularSubtotal() {
        double extraNatural = "Pasto Natural".equalsIgnoreCase(tipoSuperficie) ? (2000.0 * getCantidadHoras()) : 0.0;
        return super.calcularSubtotal() + extraNatural;
    }

    public String getTipoSuperficie() {
        return tipoSuperficie;
    }

    public void setTipoSuperficie(String tipoSuperficie) {
        if (tipoSuperficie == null || tipoSuperficie.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el tipo de superficie.");
        }
        this.tipoSuperficie = tipoSuperficie.trim();
    }

    public int getCantidadJugadores() {
        return cantidadJugadores;
    }

    public void setCantidadJugadores(int cantidadJugadores) {
        if (cantidadJugadores < 10 || cantidadJugadores > 16) {
            throw new IllegalArgumentException("Fútbol 7 admite entre 10 y 16 jugadores.");
        }
        this.cantidadJugadores = cantidadJugadores;
    }
}