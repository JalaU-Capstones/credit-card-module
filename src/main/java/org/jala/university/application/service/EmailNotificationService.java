package org.jala.university.application.service;

import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Notification;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.enums.StatusResultCardApplication;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class EmailNotificationService implements NotificationService {

    /**
     * Notifies the decision of a card application.
     * Subclasses can override this method to customize the notification format.
     * @param result The result of the card application.
     */
    @Override
    public void notifyCardApplicationDecision(ResultCardApplication result) {
        if (result.getStatus() == StatusResultCardApplication.APROBADA) {
            System.out.println("\n╔════════════════════════════════════════════════════════════════╗");
            System.out.println("║              📧 NOTIFICACIÓN DE APROBACIÓN                    ║");
            System.out.println("╠════════════════════════════════════════════════════════════════╣");
            System.out.println("║ Para: [Email no disponible en ResultCardApplication]");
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
            System.out.println("║ Para: [Email no disponible en ResultCardApplication]");
            System.out.println("║ Cliente: " + result.getNombre());
            System.out.println("║ Solicitud: " + result.getRequestNumber());
            System.out.println("║ Estado: ❌ RECHAZADA");
            System.out.println("║ Motivo: [Motivo no disponible en ResultCardApplication]");
            System.out.println("║ Fecha: " + result.getCreatedAt());
            System.out.println("╚════════════════════════════════════════════════════════════════╝\n");
        }
    }

    /**
     * Notifies a change in the application status.
     * Subclasses can override this method to customize the notification message.
     * @param application The application that has changed.
     */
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

    /**
     * Retrieves notifications for a specific user.
     * Subclasses can override this method to fetch notifications from different sources.
     * @param userId The user's unique identifier.
     * @return A list of notifications.
     */
    @Override
    public List<Notification> getNotificationsByUserId(UUID userId) {
        return Collections.emptyList();
    }

    /**
     * Creates a new notification.
     * Subclasses can override this method to add custom logic before creating the notification.
     * @param userId The user's unique identifier.
     * @param message The notification message.
     * @param relatedEntityId The ID of the related entity.
     * @return The created notification.
     */
    @Override
    public Notification createNotification(UUID userId, String message, UUID relatedEntityId) {
        System.out.println("EmailNotificationService: Creating notification for user " + userId + ": " + message);
        return Notification.builder()
                .userId(userId)
                .message(message)
                .relatedEntityId(relatedEntityId)
                .build();
    }

    /**
     * Sends a transaction receipt to the user's email.
     * Subclasses can override this method to use a different email sending mechanism.
     * @param email   The recipient's email address.
     * @param receipt The receipt data transfer object.
     */
    @Override
    public void sendReceiptEmail(String email, ReceiptDTO receipt) {
        String subject = "Recibo de Transacción - " + receipt.getTransactionId();
        String body = buildReceiptEmailBody(receipt);
        System.out.println("Sending email to: " + email);
        System.out.println("Subject: " + subject);
        System.out.println("Body: " + body);
    }

    private String buildReceiptEmailBody(ReceiptDTO receipt) {
        return String.format("""
            Estimado cliente,
            Recibo de transacción:
            ID: %s
            Monto: $%.2f
            Fecha: %s
            Gracias por su preferencia.
            """, receipt.getTransactionId(), receipt.getAmount(), receipt.getIssueDate());
    }
}
