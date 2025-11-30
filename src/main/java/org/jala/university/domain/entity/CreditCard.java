package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
/**
 * Entidad que representa una tarjeta de crédito en el sistema bancario.
 * <p>
 * Contiene información esencial sobre la tarjeta, como su número, límites de crédito,
 * estado y fecha de vencimiento.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "credit_cards")
@EqualsAndHashCode(callSuper = true)
public class CreditCard extends BaseEntity {

    // Constantes para números mágicos
    private static final int MAX_PRECISION = 19; // Precisión máxima para valores monetarios
    private static final int SCALE = 4;          // Escala para valores monetarios (número de decimales)

    /**
     * Número de la tarjeta de crédito.
     * Debe ser único y se almacena como un String.
     */
    @Column(name = "card_number", unique = true, nullable = false)
    private String cardNumber;

    /**
     * Límite de crédito total asignado a esta tarjeta.
     */
    @Column(name = "credit_limit", nullable = false, precision = MAX_PRECISION, scale = SCALE) // Usando constantes
    private BigDecimal creditLimit;

    /**
     * Crédito disponible actualmente en la tarjeta.
     */
    @Column(name = "available_credit", nullable = false, precision = MAX_PRECISION, scale = SCALE) // Usando constantes
    private BigDecimal availableCredit;

    /**
     * Estado actual de la tarjeta (e.g., ACTIVA, BLOQUEADA, VENCIDA).
     */
    @Column(name = "status", nullable = false)
    private String status;

    /**
     * Fecha de vencimiento de la tarjeta.
     */
    @Column(name = "expiration_date", nullable = false)
    private LocalDate expirationDate;

    // Getters y Setters con JavaDoc (Lombok @Data se encarga de esto, pero se mantienen los comentarios para claridad)

    /**
     * Obtiene el número de la tarjeta de crédito.
     *
     * @return El número de la tarjeta de crédito.
     */
    public String getCardNumber() {
        return cardNumber;
    }

    /**
     * Establece el número de la tarjeta de crédito.
     *
     * @param cardNumber El nuevo número de la tarjeta de crédito.
     */
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    /**
     * Obtiene el límite de crédito total de la tarjeta.
     *
     * @return El límite de crédito.
     */
    public BigDecimal getCreditLimit() {
        return creditLimit;
    }

    /**
     * Establece el límite de crédito total de la tarjeta.
     *
     * @param creditLimit El nuevo límite de crédito.
     */
    public void setCreditLimit(BigDecimal creditLimit) {
        this.creditLimit = creditLimit;
    }

    /**
     * Obtiene el crédito disponible en la tarjeta.
     *
     * @return El crédito disponible.
     */
    public BigDecimal getAvailableCredit() {
        return availableCredit;
    }

    /**
     * Establece el crédito disponible en la tarjeta.
     *
     * @param availableCredit El nuevo crédito disponible.
     */
    public void setAvailableCredit(BigDecimal availableCredit) {
        this.availableCredit = availableCredit;
    }

    /**
     * Obtiene el estado actual de la tarjeta.
     *
     * @return El estado de la tarjeta.
     */
    public String getStatus() {
        return status;
    }

    /**
     * Establece el estado actual de la tarjeta.
     *
     * @param status El nuevo estado de la tarjeta.
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Obtiene la fecha de vencimiento de la tarjeta.
     *
     * @return La fecha de vencimiento.
     */
    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    /**
     * Establece la fecha de vencimiento de la tarjeta.
     *
     * @param expirationDate La nueva fecha de vencimiento.
     */
    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }
}
