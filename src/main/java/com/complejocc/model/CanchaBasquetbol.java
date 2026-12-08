package com.complejocc.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class CanchaBasquetbol extends ArriendoCancha {
    private boolean canchaTechada;

    public CanchaBasquetbol() {
        super();
    }

    public CanchaBasquetbol(Arrendatario arrendatario, String numeroCancha, LocalDate fechaArriendo,
                            LocalTime horaInicio, int cantidadHoras, boolean iluminacionNocturna,
                            boolean canchaTechada) {
        super(arrendatario, numeroCancha, fechaArriendo, horaInicio, cantidadHoras, iluminacionNocturna);
        this.canchaTechada = canchaTechada;
    }

    @Override
    public String getTipoCancha() {
        return "Básquetbol";
    }

    @Override
    public double getTarifaBaseHora() {
        return 22000.0;
    }

    @Override
    public double getRecargoIluminacionHora() {
        return 4000.0;
    }

    @Override
    public int getMaxHorasPorReserva() {
        return 3;
    }

    @Override
    public int getMaxArriendosPorClienteDia() {
        return 1;
    }

    @Override
    public double calcularTotal() {
        double extraTechada = canchaTechada ? (4000.0 * getCantidadHoras()) : 0.0;
        return super.calcularTotal() + extraTechada;
    }

    public boolean isCanchaTechada() {
        return canchaTechada;
    }

    public void setCanchaTechada(boolean canchaTechada) {
        this.canchaTechada = canchaTechada;
    }
}