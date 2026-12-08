package com.complejocc.model;

import java.time.LocalDate;

public class CanchaBasquetbol extends ArriendoCancha {
    private String tipoPiso;              // Madera / Sintético
    private boolean iluminacionNocturna;

    public CanchaBasquetbol() {
        super();
    }

    public CanchaBasquetbol(String codigoArriendo, Arrendatario arrendatario, int numeroCancha,
                            int cantidadHoras, LocalDate fechaReserva, String estado,
                            String tipoPiso, boolean iluminacionNocturna) {
        super(codigoArriendo, arrendatario, numeroCancha, cantidadHoras, fechaReserva, estado);
        setTipoPiso(tipoPiso);
        this.iluminacionNocturna = iluminacionNocturna;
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
    public int getMaxHorasPorReserva() {
        return 3;
    }

    @Override
    public int getMaxArriendosPorClienteDia() {
        return 1;
    }

    @Override
    public double calcularSubtotal() {
        double extraLuz = iluminacionNocturna ? (4000.0 * getCantidadHoras()) : 0.0;
        return super.calcularSubtotal() + extraLuz;
    }

    public String getTipoPiso() {
        return tipoPiso;
    }

    public void setTipoPiso(String tipoPiso) {
        if (tipoPiso == null || tipoPiso.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el tipo de piso (Madera o Sintético).");
        }
        this.tipoPiso = tipoPiso.trim();
    }

    public boolean isIluminacionNocturna() {
        return iluminacionNocturna;
    }

    public void setIluminacionNocturna(boolean iluminacionNocturna) {
        this.iluminacionNocturna = iluminacionNocturna;
    }
}