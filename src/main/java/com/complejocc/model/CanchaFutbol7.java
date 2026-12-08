package com.complejocc.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class CanchaFutbol7 extends ArriendoCancha {
    private boolean incluyePecheras;

    public CanchaFutbol7() {
        super();
    }

    public CanchaFutbol7(Arrendatario arrendatario, String numeroCancha, LocalDate fechaArriendo,
                         LocalTime horaInicio, int cantidadHoras, boolean iluminacionNocturna,
                         boolean incluyePecheras) {
        super(arrendatario, numeroCancha, fechaArriendo, horaInicio, cantidadHoras, iluminacionNocturna);
        this.incluyePecheras = incluyePecheras;
    }

    @Override
    public String getTipoCancha() {
        return "Fútbol 7";
    }

    @Override
    public double getTarifaBaseHora() {
        return 28000.0;
    }

    @Override
    public double getRecargoIluminacionHora() {
        return 5000.0;
    }

    @Override
    public int getMaxHorasPorReserva() {
        return 3;
    }

    @Override
    public int getMaxArriendosPorClienteDia() {
        return 2;
    }

    @Override
    public double calcularTotal() {
        double extraPecheras = incluyePecheras ? 3000.0 : 0.0;
        return super.calcularTotal() + extraPecheras;
    }

    public boolean isIncluyePecheras() {
        return incluyePecheras;
    }

    public void setIncluyePecheras(boolean incluyePecheras) {
        this.incluyePecheras = incluyePecheras;
    }
}