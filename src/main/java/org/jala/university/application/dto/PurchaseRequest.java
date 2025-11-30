package org.jala.university.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PurchaseRequest {
    private Long cardId;
    private BigDecimal amount;
    private String merchant;
    private String description;
    private LocalDateTime dateTime;

    public PurchaseRequest(Long cardId, BigDecimal amount, String merchant, String description, LocalDateTime dateTime) {
        this.cardId = cardId;
        this.amount = amount;
        this.merchant = merchant;
        this.description = description;
        this.dateTime = dateTime;
    }

    // Getters and Setters
    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMerchant() {
        return merchant;
    }

    public void setMerchant(String merchant) {
        this.merchant = merchant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }
}
