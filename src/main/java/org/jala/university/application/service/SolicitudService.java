package org.jala.university.application.service;

import org.jala.university.domain.entity.Solicitud;
import org.jala.university.domain.repository.SolicitudRepository;

public final class SolicitudService {
    private final SolicitudRepository repository;

    public SolicitudService(final SolicitudRepository repository) {
        this.repository = repository;
    }

    public boolean guardarSolicitud(final Solicitud solicitud) {
        repository.save(solicitud);
        return true;
    }
}
