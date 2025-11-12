package org.jala.university.application.service;

import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.repository.NotificationGateway;
import org.jala.university.domain.repository.ResultCardApplicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Implements the {@link NotificationService} interface. This service orchestrates the two main actions
 * for a card application result: persisting the result on database,
 * uses the {@link NotificationGateway} to delegate message generation and sending.
 */
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationGateway notificationGateway;
    private final ResultCardApplicationRepository resultRepository;

    /**
     * Creates an instance of {@code NotificationServiceImpl}.
     *
     * @param notificationGateway The gateway responsible for sending the notification (e.g., SMS, email).
     * @param resultRepository    The repository responsible for saving the notification record to the database.
     */
    public NotificationServiceImpl(NotificationGateway notificationGateway,
                                   ResultCardApplicationRepository resultRepository) {
        this.notificationGateway = notificationGateway;
        this.resultRepository = resultRepository;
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
     * Retrieves all notification records for a specific user by calling the repository.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link ResultCardApplication} records.
     */
    @Override
    public List<ResultCardApplication> findNotificationsByUserId(UUID userId) {
        return resultRepository.findByUserId(userId);
    }
}
