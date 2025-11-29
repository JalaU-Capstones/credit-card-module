package org.jala.university.application.service;

import java.util.List;
import java.util.UUID;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Notification;
import org.jala.university.domain.entity.ResultCardApplication;

/**
 * Defines the contract for managing the notification process related to
 * {@link ResultCardApplication} decisions and general {@link Notification} entities.
 * This service provides methods for both creating and retrieving notifications.
 * This interface can be extended by subclasses if customization is required.
 */
public interface NotificationService {
    /**
     * Sends a new notification related to a card application decision.
     * This method is responsible for persisting the notification data and
     * sending a notification about a card application result.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param result The data object containing all necessary details for the notification.
     */
    void notifyCardApplicationDecision(ResultCardApplication result);

    /**
     * Notifies about a change in the status of a credit card application.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param application The CreditCardApplication object whose status has changed.
     */
    void notifyChange(CreditCardApplication application);

    /**
     * Retrieves a user's notification history.
     * Fetches all notification records for a specific user from the database.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param userId The unique identifier of the user whose notifications are to be retrieved.
     * @return A list of {@link Notification} records, which represents the user's inbox.
     */
    List<Notification> getNotificationsByUserId(UUID userId);

    /**
     * Creates and persists a new notification for a specific user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param userId          The ID of the user to whom the notification is addressed.
     * @param message         The content of the notification message.
     * @param relatedEntityId The ID of the entity related to this notification (e.g., application ID).
     * @return The created and persisted {@link Notification} entity.
     */
    Notification createNotification(UUID userId, String message, UUID relatedEntityId);
}
