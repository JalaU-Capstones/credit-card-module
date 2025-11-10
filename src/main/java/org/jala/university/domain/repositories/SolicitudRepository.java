package org.jala.university.domain.repositories;

import org.jala.university.domain.entities.Solicitud;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.valueobjects.SolicitudId;

import java.util.List;
import java.util.Optional;

/**
 * HU7 - CA1, CA4: Interfaz de repositorio para solicitudes
 */
public interface SolicitudRepository {

    /**
     * HU7 - CA1: Obtener todas las solicitudes en revisión
     */
    List<Solicitud> findByEstado(EstadoSolicitud estado);

    /**
     * Buscar solicitud por ID
     */
    Optional<Solicitud> findById(SolicitudId id);

    /**
     * HU7 - CA4, CA7: Guardar o actualizar solicitud
     */
    void save(Solicitud solicitud);

    /**
     * Obtener todas las solicitudes
     */
    List<Solicitud> findAll();
}