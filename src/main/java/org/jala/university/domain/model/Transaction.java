package org.jala.university.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entidad de dominio que representa una Transacción.
 * Almacena la información completa de una transacción realizada con una tarjeta.
 */
public class Transaction {
    private Long id;
    private Long cardId;
    private String transactionType;
    private BigDecimal amount;
    private String merchant;
    private String description;
    private LocalDateTime dateTime;
    private String status;

    /**
     * Constructor vacío
     */
    public Transaction() {
    }

    /**
     * Constructor completo para crear una transacción
     *
     * @param id Identificador único de la transacción
     * @param cardId Identificador de la tarjeta
     * @param transactionType Tipo de transacción (COMPRA, RETIRO, etc.)
     * @param amount Monto de la transacción
     * @param merchant Comercio donde se realizó
     * @param description Descripción o concepto
     * @param dateTime Fecha y hora de la transacción
     * @param status Estado de la transacción (APROBADA, RECHAZADA, etc.)
     */
    public Transaction(Long id, Long cardId, String transactionType, BigDecimal amount,
                       String merchant, String description, LocalDateTime dateTime, String status) {
        validateAmount(amount);
        validateMerchant(merchant);
        validateDescription(description);

        this.id = id;
        this.cardId = cardId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.merchant = merchant;
        this.description = description;
        this.dateTime = dateTime;
        this.status = status;
    }

    /**
     * Valida que el monto sea positivo
     *
     * @param amount Monto a validar
     * @throws IllegalArgumentException si el monto no es válido
     */
    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero");
        }
    }

    /**
     * Valida que el comercio no exceda 100 caracteres
     *
     * @param merchant Comercio a validar
     * @throws IllegalArgumentException si excede el límite
     */
    private void validateMerchant(String merchant) {
        if (merchant == null || merchant.trim().isEmpty()) {
            throw new IllegalArgumentException("El comercio es obligatorio");
        }
        if (merchant.length() > 100) {
            throw new IllegalArgumentException("El comercio no puede exceder 100 caracteres");
        }
    }

    /**
     * Valida que la descripción no exceda 200 caracteres
     *
     * @param description Descripción a validar
     * @throws IllegalArgumentException si excede el límite
     */
    private void validateDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria");
        }
        if (description.length() > 200) {
            throw new IllegalArgumentException("La descripción no puede exceder 200 caracteres");
        }
    }

    /**
     * Verifica si la transacción fue aprobada
     *
     * @return true si el estado es "APROBADA"
     */
    public boolean isApproved() {
        return "APROBADA".equals(this.status);
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        validateAmount(amount);
        this.amount = amount;
    }

    public String getMerchant() {
        return merchant;
    }

    public void setMerchant(String merchant) {
        validateMerchant(merchant);
        this.merchant = merchant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        validateDescription(description);
        this.description = description;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", cardId=" + cardId +
                ", transactionType='" + transactionType + '\'' +
                ", amount=" + amount +
                ", merchant='" + merchant + '\'' +
                ", description='" + description + '\'' +
                ", dateTime=" + dateTime +
                ", status='" + status + '\'' +
                '}';
    }
}