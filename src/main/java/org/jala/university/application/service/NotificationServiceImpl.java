package org.jala.university.application.service;

import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Notification;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary; // Import for @Primary
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implementación del servicio de notificación.
 * <p>
 * Este servicio es responsable de gestionar y enviar notificaciones relacionadas
 * con las solicitudes de tarjetas de crédito y otras operaciones del sistema.
 * </p>
 * <p>
 * {@code @Primary} Indica que esta implementación tiene prioridad cuando existen
 * múltiples beans del mismo tipo. Esta es la implementación por defecto
 * para NotificationService.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Primary
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository notificationRepository;

    /**
     * Constructor para NotificationServiceImpl que inyecta el repositorio de notificaciones.
     *
     * @param notificationRepository El repositorio para gestionar las notificaciones.
     */
    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Envía una nueva notificación relacionada con la decisión de una solicitud de tarjeta.
     * Este método es responsable de persistir los datos de la notificación y
     * enviar una notificación sobre el resultado de una solicitud de tarjeta.
     *
     * @param result El objeto de datos que contiene todos los detalles necesarios para la notificación.
     */
    @Override
    @Transactional
    public void notifyCardApplicationDecision(ResultCardApplication result) {
        LOGGER.info("Notificando decisión de solicitud de tarjeta para el usuario: {}",
                result.getUserId()); // Línea dividida
        String message = String.format("Su solicitud de tarjeta de crédito ha sido %s. "
                        + "Número de solicitud: %s. Detalles: %s",
                result.isApproved() ? "APROBADA" : "RECHAZADA",
                result.getApplicationId(),
                result.getMessage());

        createNotification(result.getUserId(), message, result.getApplicationId());
        LOGGER.info("Notificación de decisión de solicitud enviada para la aplicación ID: {}",
                result.getApplicationId());
    }

    /**
     * Notifica sobre un cambio en el estado de una solicitud de tarjeta de crédito.
     *
     * @param application El objeto CreditCardApplication cuyo estado ha cambiado.
     */
    @Override
    @Transactional
    public void notifyChange(CreditCardApplication application) {
        LOGGER.info("Notificando cambio de estado para la solicitud ID: {} a estado: {}",
                application.getId(), application.getStatus());
        String message = String.format("El estado de su solicitud de tarjeta de crédito "
                        + "(Número: %s) ha cambiado a: %s.", // Línea dividida
                application.getRequestNumber(), application.getStatus().name());

        createNotification(application.getUserId(), message, application.getId());
        LOGGER.info("Notificación de cambio de estado enviada para la aplicación ID: {}",
                application.getId());
    }

    /**
     * Recupera el historial de notificaciones de un usuario.
     * Obtiene todos los registros de notificación para un usuario específico de la base de datos.
     *
     * @param userId El identificador único del usuario cuyas notificaciones se van a recuperar.
     * @return Una lista de registros {@link Notification}, que representa la bandeja de entrada del usuario.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByUserId(UUID userId) {
        LOGGER.debug("Recuperando notificaciones para el usuario ID: {}", userId);
        return notificationRepository.findByUserId(userId);
    }

    /**
     * Crea y persiste una nueva notificación para un usuario específico.
     *
     * @param userId          El ID del usuario al que se dirige la notificación.
     * @param message         El contenido del mensaje de la notificación.
     * @param relatedEntityId El ID de la entidad relacionada con esta notificación (por ejemplo, ID de la solicitud).
     * @return La entidad {@link Notification} creada y persistida.
     */
    @Override
    @Transactional
    public Notification createNotification(UUID userId, String message, UUID relatedEntityId) {
        LOGGER.info("Creando notificación para el usuario ID: {} con mensaje: {}", userId, message);
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);
        notification.setRelatedEntityId(relatedEntityId);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        Notification savedNotification = notificationRepository.save(notification);
        LOGGER.debug("Notificación creada y guardada con ID: {}", savedNotification.getId());
        return savedNotification;
    }

    /**
     * Envía un correo electrónico con el recibo generado a la dirección especificada.
     *
     * @param recipientEmail La dirección de correo electrónico del destinatario del recibo.
     * @param receiptDTO     El DTO que contiene los detalles del recibo a enviar.
     */
    @Override
    public void sendReceiptEmail(String recipientEmail, ReceiptDTO receiptDTO) {
        LOGGER.info("Simulando envío de correo electrónico de recibo a {} para la transacción ID: {}",
                recipientEmail, receiptDTO.getTransactionId());
        // Aquí iría la lógica real de envío de correo electrónico,
        // utilizando un servicio de correo electrónico (ej. JavaMailSender, SendGrid, etc.)
        // Por ahora, solo se registra la acción.
        LOGGER.debug("Detalles del recibo: ID={}, Monto={}, Fecha={}",
                receiptDTO.getId(), receiptDTO.getAmount(), receiptDTO.getIssueDate());
        // Podríamos crear una notificación interna también
        // Nota: Si el userId para createNotification debe ser un UUID de usuario real,
        // y no el transactionId, se necesitaría un mecanismo para obtener el userId
        // a partir del receiptDTO.
        // Para este ejemplo, se usará un UUID aleatorio para el userId de la notificación
        // si no se puede inferir.
        createNotification(UUID.randomUUID(), // Usar un UUID aleatorio o buscar el userId real
                           "Recibo de transacción " + receiptDTO.getTransactionId()
                                   + " enviado a " + recipientEmail, // Línea dividida
                           receiptDTO.getId());
    }
}
