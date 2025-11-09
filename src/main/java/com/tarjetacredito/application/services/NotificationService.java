package com.tarjetacredito.application.services;

import com.tarjetacredito.domain.entities.Solicitud;

/**
 * HU7 - CA8: Servicio de notificaciones
 */
public interface NotificationService {

    void notificarAprobacion(Solicitud solicitud);

    void notificarRechazo(Solicitud solicitud);
}