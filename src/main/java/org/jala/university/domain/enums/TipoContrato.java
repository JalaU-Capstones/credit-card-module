package org.jala.university.domain.enums;

public enum TipoContrato {
    INDEFINIDO("Indefinido"),
    PLAZO_FIJO("Plazo Fijo"),
    FREELANCE("Freelance"),
    OTRO("Otro");

    private final String descripcion;

    TipoContrato(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
