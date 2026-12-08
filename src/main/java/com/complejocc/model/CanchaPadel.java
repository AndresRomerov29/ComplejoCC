package com.complejocc.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class CanchaPadel extends ArriendoCancha {
    private int cantidadPalasArrendadas;

    public CanchaPadel() {
        super();
    }

    public CanchaPadel(Arrendatario arrendatario, String numeroCancha, LocalDate fechaArriendo,
                       LocalTime horaInicio, int cantidadHoras, boolean iluminacionNocturna,
                       int cantidadPalasArrendadas) {
        super(arrendatario, numeroCancha, fechaArriendo, horaInicio, cantidadHoras, iluminacionNocturna);
        setCantidadPalasArrendadas(cantidadPalasArrendadas);
    }

    @Override
    public String getTipoCancha() {
        return "Pádel";
    }

    @Override
    public double getTarifaBaseHora() {
        return 18000.0;
    }

    @Override
    public double getRecargoIluminacionHora() {
        return 3500.0;
    }

    @Override
    public int getMaxHorasPorReserva() {
        return 2;
    }

    @Override
    public int getMaxArriendosPorClienteDia() {
        return 2;
    }

    @Override
    public double calcularTotal() {
        double extraPalas = cantidadPalasArrendadas * 2500.0;
        return super.calcularTotal() + extraPalas;
    }

    public int getCantidadPalasArrendadas() {
        return cantidadPalasArrendadas;
    }

    public void setCantidadPalasArrendadas(int cantidadPalasArrendadas) {
        if (cantidadPalasArrendadas < 0 || cantidadPalasArrendadas > 4) {
            throw new IllegalArgumentException("Solo se pueden arrendar entre 0 y 4 palas por cancha.");
        }
        this.cantidadPalasArrendadas = cantidadPalasArrendadas;
    }
}