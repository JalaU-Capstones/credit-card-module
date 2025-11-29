package org.jala.university.application.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Notification;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.enums.StatusResultCardApplication;
import org.jala.university.domain.repository.NotificationGateway;
import org.jala.university.domain.repository.NotificationRepository;
import org.jala.university.domain.repository.ResultCardApplicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements the {@link NotificationService} interface. This service orchestrates the two main actions
 * for a card application result: persisting the result on database,
 * uses the {@link NotificationGateway} to delegate message generation and sending.
 * This class is designed for extension and is not final.
 */
@Primary // Mark this as the primary NotificationService bean
@Service
public final class NotificationServiceImpl implements NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationGateway notificationGateway;
    private final ResultCardApplicationRepository resultRepository;
    private final NotificationRepository notificationRepository; // New repository for Notification entity
    private final EmailNotificationService emailNotificationService;
    private final EmailNotificationSender emailSender;
    private final SmsNotificationSender smsNotificationSender;
    private final AppNotificationSender appNotificationSender;
    private final AuditService auditService;

    /**
     * Creates an instance of {@code NotificationServiceImpl}.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param notificationGateway      The gateway responsible for sending the notification (e.g., SMS, email).
     * @param resultRepository         The repository for saving {@link ResultCardApplication} records.
     * @param notificationRepository   The repository for saving {@link Notification} entities.
     * @param emailNotificationService The service for email notifications.
     * @param emailSender              The sender for direct email notifications.
     * @param smsNotificationSender    The sender for SMS notifications.
     * @param appNotificationSender    The sender for in-app notifications.
     * @param auditService             The service for auditing events.
     */
    public NotificationServiceImpl(final NotificationGateway notificationGateway,
                                   final ResultCardApplicationRepository resultRepository,
                                   final NotificationRepository notificationRepository,
                                   final EmailNotificationService emailNotificationService,
                                   final EmailNotificationSender emailSender,
                                   final SmsNotificationSender smsNotificationSender,
                                   final AppNotificationSender appNotificationSender,
                                   final AuditService auditService) {
        this.notificationGateway = notificationGateway;
        this.resultRepository = resultRepository;
        this.notificationRepository = notificationRepository;
        this.emailNotificationService = emailNotificationService;
        this.emailSender = emailSender;
        this.smsNotificationSender = smsNotificationSender;
        this.appNotificationSender = appNotificationSender;
        this.auditService = auditService;
    }

    /**
     * Handles the complete process for a card application decision.
     * It first saves the result to the database and then triggers the notification.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param result The {@link ResultCardApplication} containing all required details.
     */
    @Override
    @Transactional
    public void notifyCardApplicationDecision(final ResultCardApplication result) {
        resultRepository.save(result);
        String message = notificationGateway.generateMessage(result);
        // Assuming notificationGateway.sendNotification can handle the new Notification entity or a generic message
        // For now, we'll keep the existing call, but this might need adjustment based on NotificationGatewayImpl
        notificationGateway.sendNotification(result, message);
    }

    /**
     * Notifies about a change in the status of a credit card application.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param application The CreditCardApplication object whose status has changed.
     */
    @Override
    @Transactional
    public void notifyChange(final CreditCardApplication application) {
        EstadoSolicitud estado = application.getStatus();
        String message = "Su solicitud ha sido " + estado.name().toLowerCase();

        // Save as ResultCardApplication for historical compatibility if needed
        ResultCardApplication notificationResult = new ResultCardApplication();
        notificationResult.setApplicationId(application.getId());
        notificationResult.setUserId(application.getUserId());
        notificationResult.setStatus(StatusResultCardApplication.valueOf(estado.name()));
        notificationResult.setMessage(message);
        notificationResult.setCreatedAt(LocalDateTime.now());
        resultRepository.save(notificationResult);

        // Create and save the new Notification entity
        createNotification(application.getUserId(), message, application.getId());

        LOGGER.info("Notification created for application {} with status {}",
                application.getId(), application.getStatus().name());

        // Assuming a user ID and contact info are available in CreditCardApplication
        // For simplicity, sending to all channels. In a real app, this would be user-configurable.
        String recipient = application.getUserId().toString(); // Or get email/phone from user details

        emailNotificationService.notifyChange(application);
        emailSender.sendNotification(recipient, message);
        smsNotificationSender.sendNotification(recipient, message);
        appNotificationSender.sendNotification(recipient, message);

        auditService.registerLog(
                application.getUserId().toString(),
                LocalDateTime.now(),
                OperationType.NOTIFICATION_SENT,
                "Solicitud ID: " + application.getId() + ", Nuevo Estado: " + estado.name()
        );
    }

    /**
     * Retrieves all notification records for a specific user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link Notification} entities.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Notification> getNotificationsByUserId(final UUID userId) {
        return notificationRepository.findByUserId(userId);
    }

    /**
     * Creates and persists a new notification for a specific user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param userId          The ID of the user to whom the notification is addressed.
     * @param message         The content of the notification message.
     * @param relatedEntityId The ID of the entity related to this notification (e.g., application ID).
     * @return The created and persisted {@link Notification} entity.
     */
    @Override
    @Transactional
    public Notification createNotification(final UUID userId, final String message, final UUID relatedEntityId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setMessage(message);
        notification.setRelatedEntityId(relatedEntityId);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setRead(false); // Default to unread

        Notification savedNotification = notificationRepository.save(notification);
        LOGGER.info("New notification created for user {} with message: {}", userId, message);
        return savedNotification;
    }

    @Override
    public void sendReceiptEmail(String email, ReceiptDTO receipt) {
        emailNotificationService.sendReceiptEmail(email, receipt);
    }

    @Override
    public void notifyTransactionReceipt(ReceiptDTO dto) {
        emailNotificationService.notifyTransactionReceipt(dto);
    }
}
