package org.jala.university.domain.repositories;

import org.jala.university.domain.entities.Solicitud;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.valueobjects.SolicitudId;

import java.util.List;
import java.util.Optional;

/**
 * HU7 - CA1, CA4: Interfaz de repositorio para solicitudes.
 */
public interface SolicitudRepository {

    /**
     * HU7 - CA1: Obtener todas las solicitudes en revisión.
     * @param estado el estado de la solicitud.
     * @return una lista de solicitudes.
     */
    List<Solicitud> findByEstado(EstadoSolicitud estado);

    /**
     * Buscar solicitud por ID.
     * @param id el ID de la solicitud.
     * @return un Optional de la solicitud.
     */
    Optional<Solicitud> findById(SolicitudId id);

    /**
     * HU7 - CA4, CA7: Guardar o actualizar solicitud.
     * @param solicitud la solicitud a guardar.
     */
    void save(Solicitud solicitud);

    /**
     * Obtener todas las solicitudes.
     * @return una lista de todas las solicitudes.
     */
    List<Solicitud> findAll();
}
