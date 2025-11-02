package org.jala.university.application.service;

import org.jala.university.domain.entity.Solicitud;
import org.jala.university.domain.repository.SolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service implementation for managing {@link Solicitud} entities.
 * This class provides the business logic for solicitud operations.
 */
public final class SolicitudService implements ISolicitudService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SolicitudService.class);
    private final SolicitudRepository repository;

    /**
     * Constructs a new {@code SolicitudService} with the given repository.
     * @param repository The repository for {@link Solicitud} persistence.
     */
    public SolicitudService(SolicitudRepository repository) {
        this.repository = repository;
    }

    /**
     * Saves a new solicitud or updates an existing one.
     * Logs the operation and handles potential exceptions during persistence.
     *
     * @param solicitud The {@link Solicitud} entity to be saved or updated.
     * @return {@code true} if the solicitud was successfully saved/updated, {@code false} otherwise.
     */
    @Override
    public boolean guardarSolicitud(Solicitud solicitud) {
        try {
            repository.save(solicitud);
            LOGGER.info("Solicitud with ID {} saved successfully.", solicitud.id());
            return true;
        } catch (Exception e) {
            LOGGER.error("Failed to save solicitud with ID {}: {}", solicitud.id(), e.getMessage(), e);
            // Depending on requirements, you might want to throw a custom application exception here.
            return false;
        }
    }
}
