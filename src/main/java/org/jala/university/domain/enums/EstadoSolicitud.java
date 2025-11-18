package org.jala.university.domain.enums;

/**
 * HU7 - CA1: Estados posibles de una solicitud.
 */
public enum EstadoSolicitud {
    APROBADA("Aprobada"),
    EN_REVISION("En Revisión"),
    ENVIADA("Enviada"), // Added ENVIADA
    PENDIENTE("Pendiente"),
    RECHAZADA("Rechazada");

    private final String descripcion;

    EstadoSolicitud(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
