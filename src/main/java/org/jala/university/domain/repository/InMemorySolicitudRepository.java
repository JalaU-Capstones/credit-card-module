package org.jala.university.domain.repository;

import org.jala.university.domain.entity.Solicitud;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * An in-memory implementation of the {@link SolicitudRepository} interface.
 * This repository stores {@link Solicitud} objects in a {@link List} for demonstration
 * or testing purposes. It does not provide persistent storage.
 */
public final class InMemorySolicitudRepository implements SolicitudRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(InMemorySolicitudRepository.class);

    private final List<Solicitud> solicitudes = new ArrayList<>();

    /**
     * Saves a {@link Solicitud} to the in-memory list.
     * This method simulates saving a solicitud, but it will not be persisted across application restarts.
     *
     * @param solicitud The {@link Solicitud} to be saved.
     */
    @Override
    public void save(final Solicitud solicitud) {
        solicitudes.add(solicitud);
        LOGGER.info("Solicitud guardada en memoria: {}", solicitud.nombre());
    }
}
