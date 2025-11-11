package org.jala.university.domain.valueobjects;

import java.time.LocalDate;
import java.util.Objects;

/**
 * HU7 - CA2: Value Object para datos personales del cliente.
 */
public final class DatosPersonales {

    private final String nombres;
    private final String apellidos;
    private final String dni;
    private final LocalDate fechaNacimiento;
    private final String telefono;
    private final Email email;
    private final Direccion direccion;
    private static final int MIN_AGE = 18;

    public DatosPersonales(String nombres, String apellidos, String dni,
                           LocalDate fechaNacimiento, String telefono,
                           Email email, Direccion direccion) {
        this.nombres = validarTexto(nombres, "Nombres");
        this.apellidos = validarTexto(apellidos, "Apellidos");
        this.dni = validarDni(dni);
        this.fechaNacimiento = validarFechaNacimiento(fechaNacimiento);
        this.telefono = validarTelefono(telefono);
        this.email = Objects.requireNonNull(email, "Email es requerido");
        this.direccion = Objects.requireNonNull(direccion, "Dirección es requerida");
    }

    private String validarTexto(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío");
        }
        return texto.trim();
    }

    private String validarDni(String dni) {
        if (dni == null || !dni.matches("\\d{8,10}")) {
            throw new IllegalArgumentException("DNI inválido");
        }
        return dni;
    }

    private LocalDate validarFechaNacimiento(LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now().minusYears(MIN_AGE))) {
            throw new IllegalArgumentException("El cliente debe ser mayor de " + MIN_AGE + " años");
        }
        return fecha;
    }

    private String validarTelefono(String telefono) {
        if (telefono == null || !telefono.matches("\\d{7,15}")) {
            throw new IllegalArgumentException("Teléfono inválido");
        }
        return telefono;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getDni() {
        return dni;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public String getTelefono() {
        return telefono;
    }

    public Email getEmail() {
        return email;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        DatosPersonales that = (DatosPersonales) o;
        return Objects.equals(dni, that.dni);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dni);
    }
}
