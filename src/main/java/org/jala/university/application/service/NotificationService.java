package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.application.dto.ReceiptDTO;

import java.util.List;
import java.util.UUID;

/**
 * Defines the contract for managing the notification process related to {@link ResultCardApplication} decisions.
 * This service provides methods for both sending new notifications and retrieving existing ones.
 */
public interface NotificationService {
    /**
     * Send a new notification.
     * This method is responsible for the process of persisting
     * the notification data and sending a notification about a card application result.
     *
     * @param result The data object containing all necessary details for the notification.
     */
    void notifyCardApplicationDecision(ResultCardApplication result);

    /**
     * Notifies about a change in the status of a credit card application.
     *
     * @param solicitud The CreditCardApplication object whose status has changed.
     */
    void notifyChange(CreditCardApplication solicitud);

    /**
     * Retrieve a user's notification history.
     * Fetches all notification records for a specific user from the database.
     *
     * @param userId The unique identifier of the user whose notifications are to be retrieved.
     * @return A list of {@link ResultCardApplication} records, which represents the user's inbox.
     */
    List<ResultCardApplication> findNotificationsByUserId(UUID userId);

    void sendReceiptEmail(String email, ReceiptDTO receipt);

    void notifyTransactionReceipt(ReceiptDTO dto);
}
