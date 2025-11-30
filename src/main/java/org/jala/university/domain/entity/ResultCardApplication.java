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
public class ResultCardApplication extends BaseEntity {

    private UUID userId;
    private UUID applicationId;
    private String nombre;
    private String identificacion;
    private String requestNumber;
    @Enumerated(EnumType.STRING)
    private CardType cardType;
    @Enumerated(EnumType.STRING)
    private StatusResultCardApplication status;
    private String message;
    private LocalDateTime createdAt;

    public ResultCardApplication() {
    }

    /**
     * Gets the user's unique identifier.
     * Subclasses can override this method to provide custom logic for obtaining the user ID.
     * @return The user's unique identifier.
     */
    public UUID getUserId() {
        return userId;
    }

    /**
     * Sets the user's unique identifier.
     * Subclasses can override this method to add custom logic before setting the user ID.
     * @param userId The user's unique identifier.
     */
    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    /**
     * Gets the application's unique identifier.
     * Subclasses can override this method to provide custom logic for obtaining the application ID.
     * @return The application's unique identifier.
     */
    public UUID getApplicationId() {
        return applicationId;
    }

    /**
     * Sets the application's unique identifier.
     * Subclasses can override this method to add custom logic before setting the application ID.
     * @param applicationId The application's unique identifier.
     */
    public void setApplicationId(UUID applicationId) {
        this.applicationId = applicationId;
    }

    /**
     * Gets the applicant's name.
     * Subclasses can override this method to provide custom logic for obtaining the name.
     * @return The applicant's name.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Sets the applicant's name.
     * Subclasses can override this method to add custom logic before setting the name.
     * @param nombre The applicant's name.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Gets the applicant's identification number.
     * Subclasses can override this method to provide custom logic for obtaining the identification.
     * @return The applicant's identification number.
     */
    public String getIdentificacion() {
        return identificacion;
    }

    /**
     * Sets the applicant's identification number.
     * Subclasses can override this method to add custom logic before setting the identification.
     * @param identificacion The applicant's identification number.
     */
    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    /**
     * Gets the request number.
     * Subclasses can override this method to provide custom logic for obtaining the request number.
     * @return The request number.
     */
    public String getRequestNumber() {
        return requestNumber;
    }

    /**
     * Sets the request number.
     * Subclasses can override this method to add custom logic before setting the request number.
     * @param requestNumber The request number.
     */
    public void setRequestNumber(String requestNumber) {
        this.requestNumber = requestNumber;
    }

    /**
     * Gets the card type.
     * Subclasses can override this method to provide custom logic for obtaining the card type.
     * @return The card type.
     */
    public CardType getCardType() {
        return cardType;
    }

    /**
     * Sets the card type.
     * Subclasses can override this method to add custom logic before setting the card type.
     * @param cardType The card type.
     */
    public void setCardType(CardType cardType) {
        this.cardType = cardType;
    }

    /**
     * Gets the application status.
     * Subclasses can override this method to provide custom logic for obtaining the status.
     * @return The application status.
     */
    public StatusResultCardApplication getStatus() {
        return status;
    }

    /**
     * Sets the application status.
     * Subclasses can override this method to add custom logic before setting the status.
     * @param status The application status.
     */
    public void setStatus(StatusResultCardApplication status) {
        this.status = status;
    }

    /**
     * Gets the notification message.
     * Subclasses can override this method to provide custom logic for obtaining the message.
     * @return The notification message.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the notification message.
     * Subclasses can override this method to add custom logic before setting the message.
     * @param message The notification message.
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Gets the creation timestamp.
     * Subclasses can override this method to provide custom logic for obtaining the creation timestamp.
     * @return The creation timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp.
     * Subclasses can override this method to add custom logic before setting the creation timestamp.
     * @param createdAt The creation timestamp.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Checks if the application was approved.
     * Subclasses can override this method to provide custom approval logic.
     * @return true if the status is APROBADA, false otherwise.
     */
    public boolean isApproved() {
        return this.status == StatusResultCardApplication.APROBADA;
    }
}
