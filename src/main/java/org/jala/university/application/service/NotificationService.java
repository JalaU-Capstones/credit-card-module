package org.jala.university.application.service;

import org.jala.university.application.dto.ReceiptDTO; // Import añadido
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Notification;
import org.jala.university.domain.entity.ResultCardApplication;

import java.util.List;
import java.util.UUID;

/**
 * Interfaz que define el contrato para la gestión del proceso de notificación
 * relacionado con las decisiones de {@link ResultCardApplication} y las entidades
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
    /**
     * Envía una nueva notificación relacionada con la decisión de una solicitud de tarjeta.
     * Este método es responsable de persistir los datos de la notificación y
     * enviar una notificación sobre el resultado de una solicitud de tarjeta.
     *
     * @param result El objeto de datos que contiene todos los detalles necesarios para la notificación.
     */
    void notifyCardApplicationDecision(ResultCardApplication result);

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
     * Envía un correo electrónico con el recibo generado a la dirección especificada.
     *
     * @param recipientEmail La dirección de correo electrónico del destinatario del recibo.
     * @param receiptDTO     El DTO que contiene los detalles del recibo a enviar.
     */
    void sendReceiptEmail(String recipientEmail, ReceiptDTO receiptDTO); // Método añadido
}
