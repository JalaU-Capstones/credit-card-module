package org.jala.university.domain.entity;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Represents a credit card application with its details.
 * This class is final to prevent extension.
 */
public final class Application {

    private final UUID id;
    private final LocalDate submissionDate;
    private final String cardType;
    private final String status;
    private final String comments;

    /**
     * Constructs a new Application.
     *
     * @param id             The ID of the application.
     * @param submissionDate The date the application was submitted.
     * @param cardType       The type of card requested.
     * @param status         The current status of the application.
     * @param comments       Any comments from the credit officer.
     */
    public Application(
            final UUID id,
            final LocalDate submissionDate,
            final String cardType,
            final String status,
            final String comments) {
        this.id = id;
        this.submissionDate = submissionDate;
        this.cardType = cardType;
        this.status = status;
        this.comments = comments;
    }

    /**
     * Returns the ID of the application.
     * @return The application ID.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the submission date of the application.
     * @return The submission date.
     */
    public LocalDate getSubmissionDate() {
        return submissionDate;
    }

    /**
     * Returns the type of card requested.
     * @return The card type.
     */
    public String getCardType() {
        return cardType;
    }

    /**
     * Returns the status of the application.
     * @return The application status.
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns any comments on the application.
     * @return The comments.
     */
    public String getComments() {
        return comments;
    }
}
