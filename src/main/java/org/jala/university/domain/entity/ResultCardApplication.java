package org.jala.university.domain.entity;

import jakarta.persistence.*;
import org.jala.university.commons.domain.entity.BaseEntity;

import java.util.UUID;

/**
 * Represents the recorded result of a credit card application decision.
 * This entity is designed to be persisted in the database to maintain a history of all notifications sent.
 */
@Entity
@Table(name = "result_card_applications")
public final class ResultCardApplication implements BaseEntity<UUID> {

    /**
     * The unique identifier for this notification record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "notification_id")
    private UUID notificationId;

    /**
     * The unique identifier of the user who submitted the application.
     */
    private UUID userId;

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
     * Constructs a new ResultCardApplication.
     *
     * @param userId         The unique identifier of the user.
     * @param nombre         The full name of the applicant.
     * @param identificacion The identification number of the applicant.
     * @param requestNumber  The unique tracking number of the application.
     * @param cardType       The type of card requested.
     * @param status         The final result of the application.
     */
    public ResultCardApplication(UUID userId, String nombre, String identificacion,
                                 String requestNumber, CardType cardType,
                                 StatusResultCardApplication status) {
        this.userId = userId;
        this.nombre = nombre;
        this.identificacion = identificacion;
        this.requestNumber = requestNumber;
        this.cardType = cardType;
        this.status = status;
    }

    public UUID getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(UUID notificationId) {
        this.notificationId = notificationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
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
    @Override
    public UUID getId() {
        return notificationId;
    }
}
