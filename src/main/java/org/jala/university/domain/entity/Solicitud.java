package org.jala.university.domain.entity;

import java.util.UUID;

/**
 * Represents a credit card application (solicitud) in the domain layer.
 * This record encapsulates the core data of a solicitud, ensuring immutability.
 *
 * @param id The unique identifier of the solicitud.
 * @param nombre The full name of the applicant.
 * @param identificacion The identification number of the applicant.
 * @param correo The email address of the applicant.
 * @param ingresos The monthly income of the applicant.
 * @param ocupacion The occupation of the applicant.
 * @param direccion The address of the applicant.
 * @param contacto The contact phone number of the applicant.
 */
public record Solicitud(
        UUID id,
        String nombre,
        String identificacion,
        String correo,
        double ingresos,
        String ocupacion,
        String direccion,
        String contacto
) {
    /**
     * Primary constructor for Solicitud, generating a new UUID for the ID.
     *
     * @param nombre The full name of the applicant.
     * @param identificacion The identification number of the applicant.
     * @param correo The email address of the applicant.
     * @param ingresos The monthly income of the applicant.
     * @param ocupacion The occupation of the applicant.
     * @param direccion The address of the applicant.
     * @param contacto The contact phone number of the applicant.
     */
    public Solicitud(
            String nombre,
            String identificacion,
            String correo,
            double ingresos,
            String ocupacion,
            String direccion,
            String contacto) {
        this(UUID.randomUUID(), nombre, identificacion, correo, ingresos, ocupacion, direccion, contacto);
    }
}
