package org.jala.university.infrastructure.services;

import org.jala.university.application.services.NotificationService;
import org.jala.university.domain.entities.Solicitud;

/**
 * HU7 - CA8: Implementación del servicio de notificaciones.
 */
public final class EmailNotificationService implements NotificationService {

    @Override
    public void notificarAprobacion(Solicitud solicitud) {
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║              📧 NOTIFICACIÓN DE APROBACIÓN                    ║");
        System.out.println("╠════════════════════════════════════════════════════════════════╣");
        System.out.println("║ Para: " + solicitud.getDatosPersonales().getEmail().getValue());
        System.out.println("║ Cliente: " + solicitud.getDatosPersonales().getNombreCompleto());
        System.out.println("║ Solicitud: " + solicitud.getId());
        System.out.println("║ Estado: ✅ APROBADA");
        System.out.println("║ Límite de Crédito: " + solicitud.getLimiteCredito());
        System.out.println("║ Fecha: " + solicitud.getEvaluacion().getFechaEvaluacion());
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
    }

    @Override
    public void notificarRechazo(Solicitud solicitud) {
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║              📧 NOTIFICACIÓN DE RECHAZO                       ║");
        System.out.println("╠════════════════════════════════════════════════════════════════╣");
        System.out.println("║ Para: " + solicitud.getDatosPersonales().getEmail().getValue());
        System.out.println("║ Cliente: " + solicitud.getDatosPersonales().getNombreCompleto());
        System.out.println("║ Solicitud: " + solicitud.getId());
        System.out.println("║ Estado: ❌ RECHAZADA");
        System.out.println("║ Motivo: " + solicitud.getEvaluacion().getComentarios());
        System.out.println("║ Fecha: " + solicitud.getEvaluacion().getFechaEvaluacion());
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
    }
}
