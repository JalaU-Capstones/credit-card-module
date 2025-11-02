package org.jala.university.domain.entity;

import java.util.regex.Pattern;

public final class Solicitud {
    private final String nombre;
    private final String identificacion;
    private final String correo;
    private final double ingresos;
    private final String ocupacion;
    private final String direccion;
    private final String contacto;

    public Solicitud(final String nombre, final String identificacion, final String correo,
                     final double ingresos, final String ocupacion, final String direccion, final String contacto) {
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.correo = correo;
        this.ingresos = ingresos;
        this.ocupacion = ocupacion;
        this.direccion = direccion;
        this.contacto = contacto;
    }

    // Validaciones de formato
    public static boolean validarNombre(final String nombre) {
        return nombre != null && nombre.matches("[A-Za-zÁÉÍÓÚáéíóúñÑ ]+");
    }

    public static boolean validarIdentificacion(final String id) {
        return id != null && id.matches("\\d{6,10}"); // ejemplo: 6-10 dígitos
    }

    public static boolean validarCorreo(final String correo) {
        if (correo == null) {
            return false;
        }
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return Pattern.matches(regex, correo);
    }

    public static boolean validarIngresos(final String ingresos) {
        try {
            double val = Double.parseDouble(ingresos);
            return val >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Getters
    public String getNombre() {
        return nombre;
    }
    public String getIdentificacion() {
        return identificacion;
    }
    public String getCorreo() {
        return correo;
    }
    public double getIngresos() {
        return ingresos;
    }
    public String getOcupacion() {
        return ocupacion;
    }
    public String getDireccion() {
        return direccion;
    }
    public String getContacto() {
        return contacto;
    }
}
