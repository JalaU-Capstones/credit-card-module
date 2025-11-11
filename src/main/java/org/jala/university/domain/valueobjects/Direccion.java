package org.jala.university.domain.valueobjects;

import java.util.Objects;

/**
 * Value Object para Dirección completa.
 */
public final class Direccion {
    private final String calle;
    private final String ciudad;
    private final String departamento;
    private final String pais;

    public Direccion(String calle, String ciudad, String departamento, String pais) {
        this.calle = Objects.requireNonNull(calle, "Calle requerida");
        this.ciudad = Objects.requireNonNull(ciudad, "Ciudad requerida");
        this.departamento = Objects.requireNonNull(departamento, "Departamento requerido");
        this.pais = Objects.requireNonNull(pais, "País requerido");
    }

    public String getDireccionCompleta() {
        return String.format("%s, %s, %s, %s", calle, ciudad, departamento, pais);
    }

    // Getters
    public String getCalle() {
        return calle;
    }
    public String getCiudad() {
        return ciudad;
    }
    public String getDepartamento() {
        return departamento;
    }
    public String getPais() {
        return pais;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Direccion direccion = (Direccion) o;
        return Objects.equals(calle, direccion.calle)
                && Objects.equals(ciudad, direccion.ciudad)
                && Objects.equals(departamento, direccion.departamento)
                && Objects.equals(pais, direccion.pais);
    }

    @Override
    public int hashCode() {
        return Objects.hash(calle, ciudad, departamento, pais);
    }
}
