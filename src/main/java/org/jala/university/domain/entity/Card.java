package org.jala.university.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.jala.university.domain.enums.CardType;

@Entity
@Table(name = "card")
public final class Card {

    private static final int CARD_NUMBER_LENGTH = 16;
    private static final int MASK_VISIBLE_DIGITS = 4;

    @Id
    @Column(columnDefinition = "BINARY(16)")
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardType type;

    @Column(name = "card_number", nullable = false, length = CARD_NUMBER_LENGTH, unique = true)
    private String cardNumber;

    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    @Column(name = "cardholder_name", nullable = false)
    private String cardholderName;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "request_id", columnDefinition = "BINARY(16)")
    private UUID requestId;

    @Column(name = "user_id", columnDefinition = "BINARY(16)")
    private UUID userId;

    @Column(name = "available_credit", nullable = false)
    private BigDecimal availableCredit;

    @Column(name = "credit_limit", nullable = false)
    private BigDecimal creditLimit;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Card() {
    }

    private Card(Builder builder) {
        this.id = builder.id;
        this.type = builder.type;
        this.cardNumber = builder.cardNumber;
        this.expirationDate = builder.expirationDate;
        this.cardholderName = builder.cardholderName;
        this.status = builder.status;
        this.requestId = builder.requestId;
        this.userId = builder.userId;
        this.availableCredit = builder.availableCredit;
        this.creditLimit = builder.creditLimit;
    }

    public static final class Builder {
        private UUID id;
        private CardType type;
        private String cardNumber;
        private LocalDate expirationDate;
        private String cardholderName;
        private String status;
        private UUID requestId;
        private UUID userId;
        private BigDecimal availableCredit;
        private BigDecimal creditLimit;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder type(CardType type) {
            this.type = type;
            return this;
        }

        public Builder cardNumber(String cardNumber) {
            this.cardNumber = cardNumber;
            return this;
        }

        public Builder expirationDate(LocalDate expirationDate) {
            this.expirationDate = expirationDate;
            return this;
        }

        public Builder cardholderName(String cardholderName) {
            this.cardholderName = cardholderName;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public Builder requestId(UUID requestId) {
            this.requestId = requestId;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder availableCredit(BigDecimal availableCredit) {
            this.availableCredit = availableCredit;
            return this;
        }

        public Builder creditLimit(BigDecimal creditLimit) {
            this.creditLimit = creditLimit;
            return this;
        }

        public Card build() {
            return new Card(this);
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public CardType getType() {
        return type;
    }

    public void setType(CardType type) {
        this.type = type;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public String getCardholderName() {
        return cardholderName;
    }

    public void setCardholderName(String cardholderName) {
        this.cardholderName = cardholderName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public UUID getRequestId() {
        return requestId;
    }

    public void setRequestId(UUID requestId) {
        this.requestId = requestId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public BigDecimal getAvailableCredit() {
        return availableCredit;
    }

    public void setAvailableCredit(BigDecimal availableCredit) {
        this.availableCredit = availableCredit;
    }

    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getMaskedCardNumber() {
        if (cardNumber != null && cardNumber.length() > MASK_VISIBLE_DIGITS) {
            return "**** **** **** " + cardNumber.substring(cardNumber.length() - MASK_VISIBLE_DIGITS);
        }
        return "";
    }
}
