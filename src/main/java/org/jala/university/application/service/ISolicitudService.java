package org.jala.university.application.service;

import org.jala.university.domain.entity.Solicitud;

/**
 * Defines the contract for managing {@link Solicitud} entities.
 * Implementations of this interface provide business logic for solicitud operations.
 */
public interface ISolicitudService {

    /**
     * Saves a new solicitud or updates an existing one.
     *
     * @param solicitud The {@link Solicitud} entity to be saved or updated.
     * @return {@code true} if the solicitud was successfully saved/updated, {@code false} otherwise.
     */
    boolean guardarSolicitud(Solicitud solicitud);
}
