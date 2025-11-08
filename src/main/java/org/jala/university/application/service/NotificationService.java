package org.jala.university.application.service;

import org.jala.university.domain.entity.ResultCardApplication;

/**
 * Defines the contract for managing the notification process related to {@link ResultCardApplication} decisions.
 */
public interface NotificationService {
    /**
     * Sends a notification to the client about the final result of their
     * card application.
     *
     * @param result the {@link ResultCardApplication} containing all necessary
     *               details to generate and deliver the notification.
     */
    void notifyCardApplicationDecision(ResultCardApplication result);
}
