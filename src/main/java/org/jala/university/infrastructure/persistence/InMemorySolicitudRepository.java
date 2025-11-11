package org.jala.university.infrastructure.persistence;

import org.jala.university.domain.entities.Solicitud;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.repositories.SolicitudRepository;
import org.jala.university.domain.valueobjects.SolicitudId;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * HU7: Implementación en memoria del repositorio de solicitudes.
 */
public final class InMemorySolicitudRepository implements SolicitudRepository {

    private final Map<SolicitudId, Solicitud> database = new ConcurrentHashMap<>();

    @Override
    public List<Solicitud> findByEstado(EstadoSolicitud estado) {
        return database.values().stream()
                .filter(s -> s.getEstado() == estado)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Solicitud> findById(SolicitudId id) {
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public void save(Solicitud solicitud) {
        database.put(solicitud.getId(), solicitud);
    }

    @Override
    public List<Solicitud> findAll() {
        return new ArrayList<>(database.values());
    }
}
