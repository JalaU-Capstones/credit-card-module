package org.jala.university.domain.entity;

import java.util.UUID;

/**
 * Represents the essential data (payload) required to generate and send
 * the notification about the credit officer's decision (Approval or Rejection).
 */
public final class ResultCardApplication {

    private final UUID userId;
    private final String nombre;
    private final String identificacion;
    private final String requestNumber;
    private final CardType cardType;
    private final StatusResultCardApplication status;

    /**
     * Constructs an immutable ResultCardApplication object.
     *
     * @param userId The unique identifier of the user who submitted the request.
     * @param nombre The full name of the applicant.
     * @param identificacion The identification number of the applicant.
     * @param requestNumber The unique tracking number of the card application.
     * @param cardType The type of card requested (Credit or Debit).
     * @param status The final result of the application (APROBADA or RECHAZADA).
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
    /**
     * Gets the unique identifier of the user (used for routing/security).
     * @return The user's UUID.
     */
    public UUID getUserId() {
        return userId; }

    /**
     * Gets the full name of the applicant.
     * @return The client's full name.
     */
    public String getNombre() {
        return nombre; }

    /**
     * Gets the identification number of the applicant.
     * @return The client's identification document number.
     */
    public String getIdentificacion() {
        return identificacion; }

    /**
     * Gets the unique tracking number of the application.
     * @return The application request number.
     */
    public String getRequestNumber() {
        return requestNumber; }

    /**
     * Gets the type of card requested (e.g., Credit, Debit).
     * @return The CardType enum value.
     */
    public CardType getCardType() {
        return cardType; }

    /**
     * Gets the final decision status of the application.
     * @return The StatusResultCardApplication enum value.
     */
    public StatusResultCardApplication getStatus() {
        return status; }
}
