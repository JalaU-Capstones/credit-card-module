package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.enums.StatusResultCardApplication;
import org.springframework.stereotype.Service; // Import the Service annotation

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * HU7 - CA8: Implementación del servicio de notificaciones por correo electrónico.
 */
@Service // Add the @Service annotation here
public final class EmailNotificationService implements NotificationService {

    @Override
    public void notifyCardApplicationDecision(ResultCardApplication result) {
        if (result.getStatus() == StatusResultCardApplication.APROBADA) {
            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║              📧 NOTIFICACIÓN DE APROBACIÓN                    ║");
            System.out.println("╠════════════════════════════════════════════════════════════════╣");
            System.out.println("║ Para: [Email no disponible en ResultCardApplication] "); // Placeholder
            System.out.println("║ Cliente: " + result.getNombre());
            System.out.println("║ Solicitud: " + result.getRequestNumber());
            System.out.println("║ Estado: ✅ APROBADA");
            System.out.println("║ Tipo de Tarjeta: " + result.getCardType());
            System.out.println("║ Fecha: " + result.getCreatedAt()); // Using createdAt from BaseEntity
            System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
        } else if (result.getStatus() == StatusResultCardApplication.RECHAZADA) {
            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║              📧 NOTIFICACIÓN DE RECHAZO                       ║");
            System.out.println("╠════════════════════════════════════════════════════════════════╣");
            System.out.println("║ Para: [Email no disponible en ResultCardApplication] "); // Placeholder
            System.out.println("║ Cliente: " + result.getNombre());
            System.out.println("║ Solicitud: " + result.getRequestNumber());
            System.out.println("║ Estado: ❌ RECHAZADA");
            System.out.println("║ Motivo: [Motivo no disponible en ResultCardApplication] "); // Placeholder
            System.out.println("║ Fecha: " + result.getCreatedAt()); // Using createdAt from BaseEntity
            System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
        }
    }

    @Override
    public void notifyChange(CreditCardApplication application) {
        System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
        System.out.println("║              📧 NOTIFICACIÓN DE CAMBIO DE ESTADO              ║");
        System.out.println("╠════════════════════════════════════════════════════════════════╣");
        System.out.println("║ Solicitud: " + application.getRequestNumber());
        System.out.println("║ Nuevo Estado: " + application.getStatus());
        System.out.println("║ Fecha: " + application.getUpdatedAt());
        System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
    }

    @Override
    public List<ResultCardApplication> findNotificationsByUserId(UUID userId) {
        // EmailNotificationService is primarily for sending. Retrieval is handled by NotificationServiceImpl.
        return Collections.emptyList();
    }
}
