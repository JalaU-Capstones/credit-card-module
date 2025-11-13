package org.jala.university.domain.entity;

import jakarta.persistence.*;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.StatusResultCardApplication;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents the recorded result of a credit card application decision.
 * This entity is designed to be persisted in the database to maintain a history of all notifications sent.
 */
@Entity
@Table(name = "result_card_applications")
public final class ResultCardApplication extends BaseEntity { // Extend BaseEntity

    /**
     * The unique identifier of the user who submitted the application.
     */
    private UUID userId;

    /**
     * The unique identifier of the credit card application.
     */
    private UUID applicationId; // Added field

    /**
     * The full name of the applicant.
     */
    private String nombre;

    /**
     * The identification number (e.g., DNI, Passport) of the applicant.
     */
    private String identificacion;

    /**
     * The unique tracking number of the original card application.
     */
    private String requestNumber;

    /**
     * The type of card that was requested (e.g., CREDIT, DEBIT).
     */
    @Enumerated(EnumType.STRING)
    private CardType cardType;

    /**
     * The final status of the application (e.g., APROBADA, RECHAZADA).
     */
    @Enumerated(EnumType.STRING)
    private StatusResultCardApplication status;

    /**
     * The message associated with the notification.
     */
    private String message; // Added field

    /**
     * The timestamp when the notification was created.
     */
    private LocalDateTime createdAt; // Added field

    // Default constructor for JPA
    public ResultCardApplication() {
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(UUID applicationId) {
        this.applicationId = applicationId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public String getRequestNumber() {
        return requestNumber;
    }

    public void setRequestNumber(String requestNumber) {
        this.requestNumber = requestNumber;
    }

    public CardType getCardType() {
        return cardType;
    }

    public void setCardType(CardType cardType) {
        this.cardType = cardType;
    }

    public StatusResultCardApplication getStatus() {
        return status;
    }

    public void setStatus(StatusResultCardApplication status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
