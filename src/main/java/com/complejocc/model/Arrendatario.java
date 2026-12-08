package com.complejocc.model;

import java.util.Objects;

public class Arrendatario {
    private int idArrendatario;
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Arrendatario() {
    }

    public Arrendatario(String rut, String nombreCompleto, String telefono, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public Arrendatario(int idArrendatario, String rut, String nombreCompleto, String telefono, String correo) {
        this.idArrendatario = idArrendatario;
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public static boolean validarRut(String rut) {
        if (rut == null || rut.isBlank()) {
            return false;
        }
        String rutLimpio = rut.toUpperCase().replace(".", "").replace("-", "").trim();
        if (rutLimpio.length() < 8 || rutLimpio.length() > 9) {
            return false;
        }

        String cuerpo = rutLimpio.substring(0, rutLimpio.length() - 1);
        char dvIngresado = rutLimpio.charAt(rutLimpio.length() - 1);

        int suma = 0;
        int multiplicador = 2;

        try {
            for (int i = cuerpo.length() - 1; i >= 0; i--) {
                int digito = Integer.parseInt(String.valueOf(cuerpo.charAt(i)));
                suma += digito * multiplicador;
                multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
            }
        } catch (NumberFormatException e) {
            return false;
        }

        int resto = 11 - (suma % 11);
        char dvEsperado;
        if (resto == 11) {
            dvEsperado = '0';
        } else if (resto == 10) {
            dvEsperado = 'K';
        } else {
            dvEsperado = (char) (resto + '0');
        }

        return dvIngresado == dvEsperado;
    }

    public static String formatearRut(String rut) {
        String limpio = rut.toUpperCase().replace(".", "").replace("-", "").trim();
        String cuerpo = limpio.substring(0, limpio.length() - 1);
        char dv = limpio.charAt(limpio.length() - 1);
        return cuerpo + "-" + dv;
    }

    public int getIdArrendatario() {
        return idArrendatario;
    }

    public void setIdArrendatario(int idArrendatario) {
        this.idArrendatario = idArrendatario;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (!validarRut(rut)) {
            throw new IllegalArgumentException("RUT inválido: " + rut);
        }
        this.rut = formatearRut(rut);
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
            throw new IllegalArgumentException("El nombre completo debe tener al menos 3 caracteres.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono es obligatorio.");
        }
        this.telefono = telefono.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("El correo electrónico no es válido.");
        }
        this.correo = correo.trim();
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Arrendatario that)) return false;
        return Objects.equals(rut, that.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}