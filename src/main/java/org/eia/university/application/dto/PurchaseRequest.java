package org.eia.university.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * DTO (Data Transfer Object) que encapsula los datos de una solicitud de compra.
 * Utilizado para transferir información desde la capa de presentación a la de aplicación.
 */
public class PurchaseRequest {
    private Long cardId;
    private BigDecimal amount;
    private String merchant;
    private String description;
    private LocalDateTime dateTime;

    /**
     * Constructor vacío
     */
    public PurchaseRequest() {
    }

    /**
     * Constructor completo
     *
     * @param cardId ID de la tarjeta
     * @param amount Monto de la compra
     * @param merchant Comercio
     * @param description Descripción
     * @param dateTime Fecha y hora
     */
    public PurchaseRequest(Long cardId, BigDecimal amount, String merchant,
                           String description, LocalDateTime dateTime) {
        this.cardId = cardId;
        this.amount = amount;
        this.merchant = merchant;
        this.description = description;
        this.dateTime = dateTime;
    }

    // Getters y Setters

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PurchaseRequest that = (PurchaseRequest) o;
        return Objects.equals(cardId, that.cardId) &&
                Objects.equals(amount, that.amount) &&
                Objects.equals(merchant, that.merchant) &&
                Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cardId, amount, merchant, description);
    }

    @Override
    public String toString() {
        return "PurchaseRequest{" +
                "cardId=" + cardId +
                ", amount=" + amount +
                ", merchant='" + merchant + '\'' +
                ", description='" + description + '\'' +
                ", dateTime=" + dateTime +
                '}';
    }
}