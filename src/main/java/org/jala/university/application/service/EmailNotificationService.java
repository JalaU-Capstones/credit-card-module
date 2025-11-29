package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Notification;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.enums.StatusResultCardApplication;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public final class EmailNotificationService implements NotificationService {

    @Override
    public void notifyCardApplicationDecision(ResultCardApplication result) {
        if (result.getStatus() == StatusResultCardApplication.APROBADA) {
            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║              📧 NOTIFICACIÓN DE APROBACIÓN                    ║");
            System.out.println("╠════════════════════════════════════════════════════════════════╣");
            System.out.println("║ Para: [Email no disponible en ResultCardApplication] ");
            System.out.println("║ Cliente: " + result.getNombre());
            System.out.println("║ Solicitud: " + result.getRequestNumber());
            System.out.println("║ Estado: ✅ APROBADA");
            System.out.println("║ Tipo de Tarjeta: " + result.getCardType());
            System.out.println("║ Fecha: " + result.getCreatedAt());
            System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
        } else if (result.getStatus() == StatusResultCardApplication.RECHAZADA) {
            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║              📧 NOTIFICACIÓN DE RECHAZO                       ║");
            System.out.println("╠════════════════════════════════════════════════════════════════╣");
            System.out.println("║ Para: [Email no disponible en ResultCardApplication] ");
            System.out.println("║ Cliente: " + result.getNombre());
            System.out.println("║ Solicitud: " + result.getRequestNumber());
            System.out.println("║ Estado: ❌ RECHAZADA");
            System.out.println("║ Motivo: [Motivo no disponible en ResultCardApplication] ");
            System.out.println("║ Fecha: " + result.getCreatedAt());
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
    public List<Notification> getNotificationsByUserId(UUID userId) {
        return Collections.emptyList();
    }

    @Override

    public Notification createNotification(UUID userId, String message, UUID relatedEntityId) {
        System.out.println("EmailNotificationService: Creating notification for user " + userId + ": " + message);
        return Notification.builder()
                .userId(userId)
                .message(message)
                .relatedEntityId(relatedEntityId)
                .build();
    }
}
