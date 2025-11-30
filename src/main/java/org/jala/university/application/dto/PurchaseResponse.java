package org.jala.university.application.dto;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * DTO que encapsula la respuesta de una operación de compra.
 * Contiene el resultado del procesamiento y datos relevantes.
 */
public class PurchaseResponse {
    private boolean success;
    private String message;
    private Long transactionId;
    private BigDecimal newBalance;
    private String formattedBalance;

    /**
     * Constructor vacío
     */
    public PurchaseResponse() {
    }

    /**
     * Constructor para respuesta exitosa
     *
     * @param transactionId ID de la transacción generada
     * @param newBalance Nuevo saldo disponible
     * @param formattedBalance Saldo formateado para mostrar
     */
    public PurchaseResponse(Long transactionId, BigDecimal newBalance, String formattedBalance) {
        this.success = true;
        this.transactionId = transactionId;
        this.newBalance = newBalance;
        this.formattedBalance = formattedBalance;
        this.message = "Compra realizada exitosamente. Número de transacción: " + transactionId;
    }

    /**
     * Constructor para respuesta de error
     *
     * @param errorMessage Mensaje de error
     */
    public PurchaseResponse(String errorMessage) {
        this.success = false;
        this.message = errorMessage;
    }

    // Getters y Setters

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Long transactionId) {
        this.transactionId = transactionId;
    }

    public BigDecimal getNewBalance() {
        return newBalance;
    }

    public void setNewBalance(BigDecimal newBalance) {
        this.newBalance = newBalance;
    }

    public String getFormattedBalance() {
        return formattedBalance;
    }

    public void setFormattedBalance(String formattedBalance) {
        this.formattedBalance = formattedBalance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PurchaseResponse that = (PurchaseResponse) o;
        return success == that.success &&
                Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(success, transactionId);
    }

    @Override
    public String toString() {
        return "PurchaseResponse{" +
                "success=" + success +
                ", message='" + message + '\'' +
                ", transactionId=" + transactionId +
                ", newBalance=" + newBalance +
                ", formattedBalance='" + formattedBalance + '\'' +
                '}';
    }
}