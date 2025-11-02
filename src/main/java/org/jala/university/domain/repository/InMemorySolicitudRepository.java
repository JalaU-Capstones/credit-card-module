package org.jala.university.domain.repository;


import org.jala.university.domain.entity.Solicitud;

import java.util.ArrayList;
import java.util.List;

public final class InMemorySolicitudRepository implements SolicitudRepository {
    private final List<Solicitud> solicitudes = new ArrayList<>();

    @Override
    public void save(final Solicitud solicitud) {
        solicitudes.add(solicitud);
        System.out.println("Solicitud guardada: " + solicitud.getNombre());
    }
}
