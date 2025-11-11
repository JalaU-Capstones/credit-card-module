package org.jala.university.domain.enums;

/**
 * HU7 - CA1: Estados posibles de una solicitud.
 */
public enum EstadoSolicitud {
    EN_REVISION("En Revisión"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada"),
    PENDIENTE("Pendiente");

    private final String descripcion;

    EstadoSolicitud(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
