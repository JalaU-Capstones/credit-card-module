package org.jala.university.domain.entity;

import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.exceptions.InvalidTransactionRecordException;

import java.time.LocalDateTime;
import java.util.UUID;
//Step 2: Green minimal code to pass test
/**
 * Represents a single financial transaction record associated with a card.
 * This class is an immutable entity designed to be created using the Builder pattern.
 * It extends BaseEntity to conform to the project's architectural standards for persistence.
 */
public final class TransactionRecord extends BaseEntity {

    /**
     * The unique identifier for this transaction record.
     */
    private final UUID recordId;

    /**
     * The card number associated with this transaction.
     */
    private final String cardNumber;

    /**
     * The exact date and time when the transaction occurred.
     */
    private final LocalDateTime date;

    /**
     * The monetary amount of the transaction.
     */
    private final Double amount;

    /**
     * The name of the source or destination of the transaction (e.g., merchant name, ATM location).
     */
    private final String sourceName;

    /**
     * The type of transaction (e.g., PURCHASE, WITHDRAWAL).
     */
    private final TransactionType type;

    /**
     * The current state of the transaction (e.g., APPROVED, PENDING, REJECTED).
     */
    private final TransactionState state;

    /**
     * The resulting balance on the card after this transaction was completed.
     */
    private final Double resultingBalance;

    /**
     * Private constructor to enforce the use of the Builder.
     *
     * @param builder The builder instance containing the data for this record.
     */
    private TransactionRecord(Builder builder) {
        this.recordId = builder.recordId;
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
        return this.recordId;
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
    public Double getAmount() {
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
    public Double getResultingBalance() {
        return resultingBalance;
    }

    /**
     * A builder for creating {@link TransactionRecord} instances.
     * This class is final to prevent extension, complying with Checkstyle's DesignForExtension rule.
     */
    public static final class Builder {
        private UUID recordId;
        private String cardNumber;
        private LocalDateTime date;
        private Double amount;
        private String sourceName;
        private TransactionType type;
        private TransactionState state;
        private Double resultingBalance;

        /**
         * Sets the record ID for the transaction.
         * @param recordId The unique identifier.
         * @return The builder instance for chaining.
         */
        public Builder withRecordId(UUID recordId) {
            this.recordId = recordId;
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
        public Builder withAmount(Double amount) {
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
        public Builder withResultingBalance(Double resultingBalance) {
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
            if (recordId == null) {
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
