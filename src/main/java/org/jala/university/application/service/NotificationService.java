package org.jala.university.application.service;

import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Notification;
// Removed import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.enums.UserRole; // Import UserRole

import java.util.List;
import java.util.UUID;

/**
 * Interfaz que define el contrato para la gestión del proceso de notificación
 * relacionado con las decisiones de solicitudes y las entidades
 * generales de {@link Notification}.
 * <p>
 * Este servicio proporciona métodos para crear, recuperar y enviar notificaciones
 * a los usuarios.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface NotificationService {
    // Removed notifyCardApplicationDecision method

    /**
     * Notifica sobre un cambio en el estado de una solicitud de tarjeta de crédito.
     *
     * @param application El objeto CreditCardApplication cuyo estado ha cambiado.
     */
    void notifyChange(CreditCardApplication application);

    /**
     * Recupera el historial de notificaciones de un usuario.
     * Obtiene todos los registros de notificación para un usuario específico de la base de datos.
     *
     * @param userId El identificador único del usuario cuyas notificaciones se van a recuperar.
     * @return Una lista de registros {@link Notification}, que representa la bandeja de entrada del usuario.
     */
    List<Notification> getNotificationsByUserId(UUID userId);

    /**
     * Crea y persiste una nueva notificación para un usuario específico.
     *
     * @param userId          El ID del usuario al que se dirige la notificación.
     * @param message         El contenido del mensaje de la notificación.
     * @param relatedEntityId El ID de la entidad relacionada con esta notificación (por ejemplo, ID de la solicitud).
     * @return La entidad {@link Notification} creada y persistida.
     */
    Notification createNotification(UUID userId, String message, UUID relatedEntityId);

    /**
     * Crea y persiste una nueva notificación para un usuario específico.
     * Este método es un alias para {@code createNotification} para mayor claridad.
     *
     * @param userId          El ID del usuario al que se dirige la notificación.
     * @param message         El contenido del mensaje de la notificación.
     * @param relatedEntityId El ID de la entidad relacionada con esta notificación (por ejemplo, ID de la solicitud).
     * @return La entidad {@link Notification} creada y persistida.
     */
    default Notification createNotificationToUser(UUID userId, String message, UUID relatedEntityId) {
        return createNotification(userId, message, relatedEntityId);
    }

    /**
     * Crea y persiste una nueva notificación para todos los usuarios con un rol específico.
     *
     * @param role            El rol de los usuarios a los que se dirige la notificación.
     * @param message         El contenido del mensaje de la notificación.
     * @param relatedEntityId El ID de la entidad relacionada con esta notificación.
     */
    void createNotificationToRole(UserRole role, String message, UUID relatedEntityId);

    /**
     * Envía un correo electrónico con el recibo generado a la dirección especificada.
     *
     * @param recipientEmail La dirección de correo electrónico del destinatario del recibo.
     * @param receiptDTO     El DTO que contiene los detalles del recibo a enviar.
     */
    void sendReceiptEmail(String recipientEmail, ReceiptDTO receiptDTO);
}
