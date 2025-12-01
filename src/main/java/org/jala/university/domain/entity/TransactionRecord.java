package org.jala.university.domain.entity;

import jakarta.persistence.*;
import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.exceptions.InvalidTransactionRecordException;

import java.math.BigDecimal; // Import for BigDecimal
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a single financial transaction record associated with a card.
 * This class is an immutable entity designed to be created using the Builder pattern.
 * It extends BaseEntity to conform to the project's architectural standards for persistence.
 *
 * Indicates that this class is a JPA entity and will be mapped to a database table.
 * Specifies the name of the table in the database.
 */
@Entity
@Table(name = "transaction_records")
public final class TransactionRecord extends BaseEntity {

    /**
     * Constant for the precision of the amount column in the database.
     */
    private static final int AMOUNT_PRECISION = 15;

    /**
     * Constant for the scale of the amount column in the database.
     */
    private static final int AMOUNT_SCALE = 2;

    // The primary key 'id' is inherited from BaseEntity.
    // No need to declare 'id' here again.

    /**
     * The card number associated with this transaction.
     */
    @Column(name = "card_number", nullable = false)
    private String cardNumber;

    /**
     * The exact date and time when the transaction occurred.
     */
    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime date;

    /**
     * The monetary amount of the transaction.
     * For MySQL, we use columnDefinition to force the DECIMAL type that supports scale.
     * This avoids the "scale has no meaning for SQL floating point types" error.
     */
    @Column(name = "amount", nullable = false,
            columnDefinition = "DECIMAL(" + AMOUNT_PRECISION + "," + AMOUNT_SCALE + ")")
    private BigDecimal amount; // Changed from Double to BigDecimal

    /**
     * The name of the source or destination of the transaction (e.g., merchant name, ATM location).
     */
    @Column(name = "source_name", nullable = false)
    private String sourceName;

    /**
     * The type of transaction (e.g., PURCHASE, WITHDRAWAL).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType type;

    /**
     * The current state of the transaction (e.g., APPROVED, PENDING, REJECTED).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_state", nullable = false)
    private TransactionState state;

    /**
     * The resulting balance on the card after this transaction was completed.
     */
    @Column(name = "resulting_balance", columnDefinition = "DECIMAL(" + AMOUNT_PRECISION + "," + AMOUNT_SCALE + ")")
    private BigDecimal resultingBalance; // Changed from Double to BigDecimal

    /**
     * Default constructor required by JPA.
     */
    public TransactionRecord() {
        super(); // Call to superclass constructor
    }

    /**
     * Private constructor to enforce the use of the Builder.
     *
     * @param builder The builder instance containing the data for this record.
     */
    private TransactionRecord(Builder builder) {
        super(); // Call to superclass constructor
        super.setId(builder.id); // Set the inherited ID
        this.cardNumber = builder.cardNumber;
        this.date = builder.date;
        this.amount = builder.amount;
        this.sourceName = builder.sourceName;
        this.type = builder.type;
        this.state = builder.state;
        this.resultingBalance = builder.resultingBalance;
    }

    /**
     * Gets the unique identifier for this transaction record.
     * This method implements the contract from the BaseEntity class.
     *
     * @return The UUID of this transaction record.
     */
    @Override
    public UUID getId() {
        return super.getId(); // Return the inherited ID
    }

    // --- Getters ---
    /**
     * @return The the card number of the transaction.
     */
    public String getCardNumber() {
        return cardNumber;
    }

    /**
     * @return The exact date and time of the transaction.
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * @return The monetary amount of the transaction.
     */
    public BigDecimal getAmount() { // Changed return type to BigDecimal
        return amount;
    }

    /**
     * @return The name of the source of the transaction (e.g., merchant, ATM).
     */
    public String getSourceName() {
        return sourceName;
    }

    /**
     * @return The type of transaction (e.g., COMPRA, RETIRO).
     */
    public TransactionType getType() {
        return type;
    }

    /**
     * @return The state of the transaction (e.g., APROBADA, RECHAZADA).
     */
    public TransactionState getState() {
        return state;
    }

    /**
     * @return The resulting balance on the card after this transaction.
     */
    public BigDecimal getResultingBalance() { // Changed return type to BigDecimal
        return resultingBalance;
    }

    /**
     * A builder for creating {@link TransactionRecord} instances.
     * This class is final to prevent extension, complying with Checkstyle's DesignForExtension rule.
     */
    public static final class Builder {
        private UUID id; // This 'id' is for the builder's internal state, not the entity's field
        private String cardNumber;
        private LocalDateTime date;
        private BigDecimal amount; // Changed from Double to BigDecimal
        private String sourceName;
        private TransactionType type;
        private TransactionState state;
        private BigDecimal resultingBalance; // Changed from Double to BigDecimal

        /**
         * Sets the record ID for the transaction.
         * @param id The unique identifier.
         * @return The builder instance for chaining.
         */
        public Builder withRecordId(UUID id) { // This sets the builder's internal 'id'
            this.id = id;
            return this;
        }

        /**
         * Sets the card number for the transaction.
         * @param cardNumber The card number.
         * @return The builder instance for chaining.
         */
        public Builder withCardNumber(String cardNumber) {
            this.cardNumber = cardNumber;
            return this;
        }

        /**
         * Sets the date for the transaction.
         * @param date The date and time.
         * @return The builder instance for chaining.
         */
        public Builder withDate(LocalDateTime date) {
            this.date = date;
            return this;
        }

        /**
         * Sets the amount for the transaction.
         * @param amount The monetary amount.
         * @return The builder instance for chaining.
         */
        public Builder withAmount(BigDecimal amount) { // Changed parameter type to BigDecimal
            this.amount = amount;
            return this;
        }

        /**
         * Sets the source name for the transaction.
         * @param sourceName The merchant or source.
         * @return The builder instance for chaining.
         */
        public Builder withSourceName(String sourceName) {
            this.sourceName = sourceName;
            return this;
        }

        /**
         * Sets the type of the transaction.
         * @param type The transaction type.
         * @return The builder instance for chaining.
         */
        public Builder withType(TransactionType type) {
            this.type = type;
            return this;
        }

        /**
         * Sets the state of the transaction.
         * @param state The transaction state.
         * @return The builder instance for chaining.
         */
        public Builder withState(TransactionState state) {
            this.state = state;
            return this;
        }

        /**
         * Sets the resulting balance after the transaction.
         * @param resultingBalance The new balance.
         * @return The builder instance for chaining.
         */
        public Builder withResultingBalance(BigDecimal resultingBalance) { // Changed parameter type to BigDecimal
            this.resultingBalance = resultingBalance;
            return this;
        }

        /**
         * Creates and returns a new {@link TransactionRecord} instance.
         * It validates that all essential fields are not null before creating the object.
         * @return A new, immutable TransactionRecord.
         * @throws InvalidTransactionRecordException if any of the essential fields are null or invalid.
         */
        public TransactionRecord build() {
            if (id == null) { // Refers to builder's id
                throw new InvalidTransactionRecordException("Record ID cannot be null.");
            }
            if (cardNumber == null || cardNumber.trim().isEmpty()) {
                throw new InvalidTransactionRecordException("Card number cannot be null or empty.");
            }
            if (date == null) {
                throw new InvalidTransactionRecordException("Date cannot be null.");
            }
            if (amount == null) {
                throw new InvalidTransactionRecordException("Amount cannot be null.");
            }
            if (type == null) {
                throw new InvalidTransactionRecordException("Transaction type cannot be null.");
            }
            if (state == null) {
                throw new InvalidTransactionRecordException("Transaction state cannot be null.");
            }

            return new TransactionRecord(this);
        }
    }
}
