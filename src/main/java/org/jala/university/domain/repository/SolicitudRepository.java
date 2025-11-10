package org.jala.university.domain.repository;

import org.jala.university.domain.entity.Solicitud;

/**
 * Defines the contract for data access operations related to {@link Solicitud} entities.
 * Implementations of this interface are responsible for persisting and retrieving Solicitud objects.
 */
public interface SolicitudRepository {

    /**
     * Saves a {@link Solicitud} entity to the persistent storage.
     * If the solicitud already exists, it should be updated; otherwise, a new one should be created.
     *
     * @param solicitud The {@link Solicitud} entity to be saved.
     */
    void save(Solicitud solicitud);
}
