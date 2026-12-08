package com.complejocc.model;

import java.time.LocalDate;

public class CanchaPadel extends ArriendoCancha {
    private String tipoCierre;  // Vidrio / Reja
    private int cantidadPalas;  // 0 a 4

    public CanchaPadel() {
        super();
    }

    public CanchaPadel(String codigoArriendo, Arrendatario arrendatario, int numeroCancha,
                       int cantidadHoras, LocalDate fechaReserva, String estado,
                       String tipoCierre, int cantidadPalas) {
        super(codigoArriendo, arrendatario, numeroCancha, cantidadHoras, fechaReserva, estado);
        setTipoCierre(tipoCierre);
        setCantidadPalas(cantidadPalas);
    }

    @Override
    public String getTipoCancha() {
        return "Pádel";
    }

    @Override
    public double getTarifaBaseHora() {
        return 16000.0;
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
    public double calcularSubtotal() {
        double extraPalas = cantidadPalas * 2000.0;
        return super.calcularSubtotal() + extraPalas;
    }

    public String getTipoCierre() {
        return tipoCierre;
    }

    public void setTipoCierre(String tipoCierre) {
        if (tipoCierre == null || tipoCierre.isBlank()) {
            throw new IllegalArgumentException("Debe indicar el tipo de cierre (Vidrio o Reja).");
        }
        this.tipoCierre = tipoCierre.trim();
    }

    public int getCantidadPalas() {
        return cantidadPalas;
    }

    public void setCantidadPalas(int cantidadPalas) {
        if (cantidadPalas < 0 || cantidadPalas > 4) {
            throw new IllegalArgumentException("La cantidad de palas debe estar entre 0 y 4.");
        }
        this.cantidadPalas = cantidadPalas;
    }
}