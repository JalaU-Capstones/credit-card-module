package org.jala.university.application.services;

import org.jala.university.domain.entities.Solicitud;

/**
 * HU7 - CA8: Servicio de notificaciones.
 */
public interface NotificationService {

    void notificarAprobacion(Solicitud solicitud);

    void notificarRechazo(Solicitud solicitud);
}
