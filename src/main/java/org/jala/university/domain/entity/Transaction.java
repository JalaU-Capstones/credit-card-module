package org.jala.university.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a transaction entity.
 * This class is designed for extension and is not final.
 */
public class Transaction {
    private UUID id;
    private UUID cardId;
    private UUID userId;
    private String cardNumber; // Added cardNumber field
    private String type;
    private BigDecimal amount;
    private String commercialName;
    private String concept;
    private LocalDateTime timestamp;
    private String status;
    private BigDecimal resultingBalance; // New field for the resulting balance after the transaction

    /**
     * Gets the unique identifier of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The unique identifier.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param id The unique identifier.
     */
    public void setId(final UUID id) {
        this.id = id;
    }

    /**
     * Gets the ID of the card associated with the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The card ID.
     */
    public UUID getCardId() {
        return cardId;
    }

    /**
     * Sets the ID of the card associated with the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param cardId The card ID.
     */
    public void setCardId(final UUID cardId) {
        this.cardId = cardId;
    }

    /**
     * Gets the ID of the user who performed the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The user ID.
     */
    public UUID getUserId() {
        return userId;
    }

    /**
     * Sets the ID of the user who performed the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param userId The user ID.
     */
    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    /**
     * Gets the masked card number associated with the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The masked card number.
     */
    public String getCardNumber() {
        return cardNumber;
    }

    /**
     * Sets the masked card number associated with the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param cardNumber The masked card number.
     */
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    /**
     * Gets the type of the transaction (e.g., "COMPRA").
     * This method can be overridden by subclasses if customization is required.
     * @return The transaction type.
     */
    public String getType() {
        return type;
    }

    /**
     * Sets the type of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param type The transaction type.
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * Gets the amount of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The transaction amount.
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Sets the amount of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param amount The transaction amount.
     */
    public void setAmount(final BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Gets the commercial name where the transaction occurred.
     * This method can be overridden by subclasses if customization is required.
     * @return The commercial name.
     */
    public String getCommercialName() {
        return commercialName;
    }

    /**
     * Sets the commercial name where the transaction occurred.
     * This method can be overridden by subclasses if customization is required.
     * @param commercialName The commercial name.
     */
    public void setCommercialName(final String commercialName) {
        this.commercialName = commercialName;
    }

    /**
     * Gets the concept or description of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The transaction concept.
     */
    public String getConcept() {
        return concept;
    }

    /**
     * Sets the concept or description of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param concept The transaction concept.
     */
    public void setConcept(final String concept) {
        this.concept = concept;
    }

    /**
     * Gets the timestamp of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The transaction timestamp.
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Sets the timestamp of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param timestamp The transaction timestamp.
     */
    public void setTimestamp(final LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Gets the status of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @return The transaction status.
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the status of the transaction.
     * This method can be overridden by subclasses if customization is required.
     * @param status The transaction status.
     */
    public void setStatus(final String status) {
        this.status = status;
    }

    /**
     * Gets the resulting balance of the card after this transaction.
     * @return The resulting balance.
     */
    public BigDecimal getResultingBalance() {
        return resultingBalance;
    }

    /**
     * Sets the resulting balance of the card after this transaction.
     * @param resultingBalance The resulting balance.
     */
    public void setResultingBalance(final BigDecimal resultingBalance) {
        this.resultingBalance = resultingBalance;
    }

    /**
     * Checks if the transaction was approved.
     * This method can be overridden by subclasses if customization is required.
     * @return true if the status is "APROBADA", false otherwise.
     */
    public boolean isApproved() {
        return "APROBADA".equalsIgnoreCase(this.status);
    }

    /**
     * Indicates whether some other object is "equal to" this one.
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.equals(o)} if the superclass has a meaningful equals.</li>
     *   <li>Ensure consistency with {@code hashCode()}.</li>
     *   <li>Add custom equality logic for new fields.</li>
     * </ul>
     * </p>
     * @param o the reference object with which to compare.
     * @return {@code true} if this object is the same as the obj argument; {@code false} otherwise.
     */
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    /**
     * Returns a hash code value for the object.
     * <p>This method is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.hashCode()} if the superclass has a meaningful hashCode.</li>
     *   <li>Ensure consistency with {@code equals(Object)}.</li>
     *   <li>Include new fields in the hash calculation.</li>
     * </ul>
     * </p>
     * @return a hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
