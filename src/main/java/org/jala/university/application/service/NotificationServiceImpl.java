package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.enums.StatusResultCardApplication; // Import StatusResultCardApplication
import org.jala.university.domain.repository.NotificationGateway;
import org.jala.university.domain.repository.ResultCardApplicationRepository;
import org.jala.university.application.dto.ReceiptDTO;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Implements the {@link NotificationService} interface. This service orchestrates the two main actions
 * for a card application result: persisting the result on database,
 * uses the {@link NotificationGateway} to delegate message generation and sending.
 */
@Primary // Mark this as the primary NotificationService bean
@Service
public final class NotificationServiceImpl implements NotificationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationGateway notificationGateway;
    private final ResultCardApplicationRepository resultRepository;
    private final EmailNotificationService emailNotificationService; // Changed name and type
    private final EmailNotificationSender emailSender; // Added new field
    private final SmsNotificationSender smsNotificationSender;
    private final AppNotificationSender appNotificationSender;
    private final AuditService auditService;

    /**
     * Creates an instance of {@code NotificationServiceImpl}.
     *
     * @param notificationGateway The gateway responsible for sending the notification (e.g., SMS, email).
     * @param resultRepository    The repository responsible for saving the notification record to the database.
     * @param emailNotificationService The service for email notifications (implements NotificationService).
     * @param emailSender         The sender for direct email notifications (String recipient, String message).
     * @param smsNotificationSender The sender for SMS notifications.
     * @param appNotificationSender The sender for in-app notifications.
     * @param auditService        The service for auditing events.
     */
    public NotificationServiceImpl(NotificationGateway notificationGateway,
                                   ResultCardApplicationRepository resultRepository,
                                   EmailNotificationService emailNotificationService, // Updated parameter
                                   EmailNotificationSender emailSender, // Added new parameter
                                   SmsNotificationSender smsNotificationSender,
                                   AppNotificationSender appNotificationSender,
                                   AuditService auditService) {
        this.notificationGateway = notificationGateway;
        this.resultRepository = resultRepository;
        this.emailNotificationService = emailNotificationService; // Assigned to new field
        this.emailSender = emailSender; // Assigned to new field
        this.smsNotificationSender = smsNotificationSender;
        this.appNotificationSender = appNotificationSender;
        this.auditService = auditService;
    }

    /**
     * Handles the complete process for a card application decision.
     * It first saves the result to the database and then triggers the notification.
     *
     * @param result The {@link ResultCardApplication} containing all required details.
     */
    @Override
    public void notifyCardApplicationDecision(ResultCardApplication result) {
        resultRepository.save(result);
        String message = notificationGateway.generateMessage(result);
        notificationGateway.sendNotification(result, message);
    }

    /**
     * Notifies about a change in the status of a credit card application.
     *
     * @param application The CreditCardApplication object whose status has changed.
     */
    @Override
    public void notifyChange(CreditCardApplication application) {
        EstadoSolicitud estado = EstadoSolicitud.valueOf(application.getStatus());
        String message = "Su solicitud ha sido " + estado.name().toLowerCase();

        ResultCardApplication notificationResult = new ResultCardApplication();
        notificationResult.setApplicationId(application.getId());
        notificationResult.setUserId(application.getUserId()); // Corrected from getUser()
        notificationResult.setStatus(StatusResultCardApplication.valueOf(estado.name())); // Corrected enum conversion
        notificationResult.setMessage(message);
        notificationResult.setCreatedAt(LocalDateTime.now());

        resultRepository.save(notificationResult);
        LOGGER.info("Notification created for application {} with status {}",
                application.getId(), application.getStatus());

        // Assuming a user ID and contact info are available in CreditCardApplication
        // For simplicity, sending to all channels. In a real app, this would be user-configurable.
        String recipient;
        recipient = application.getUserId().toString(); // Or get email/phone from user details

        emailNotificationService.notifyChange(application); // Corrected call for service
        emailSender.sendNotification(recipient, message); // Corrected call for sender
        smsNotificationSender.sendNotification(recipient, message);
        appNotificationSender.sendNotification(recipient, message);

        // Log the event
        auditService.registerLog(
                application.getUserId().toString(),
                LocalDateTime.now(),
                OperationType.NOTIFICATION_SENT,
                "Solicitud ID: " + application.getId() + ", Nuevo Estado: " + estado.name()
        );
    }

    /**
     * Retrieves all notification records for a specific user by calling the repository.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link ResultCardApplication} records.
     */
    @Override
    public List<ResultCardApplication> findNotificationsByUserId(UUID userId) {
        return resultRepository.findByUserId(userId);
    }

    @Override
    public void sendReceiptEmail(String email, ReceiptDTO receipt) {
        // Aquí puedes delegar al EmailNotificationService si quieres
        emailNotificationService.sendReceiptEmail(email, receipt);
    }

    @Override
    public void notifyTransactionReceipt(ReceiptDTO dto) {
        // Aquí puedes delegar al EmailNotificationService si quieres
        emailNotificationService.notifyTransactionReceipt(dto);
    }
}
