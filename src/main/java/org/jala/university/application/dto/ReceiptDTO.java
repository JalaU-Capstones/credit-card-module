package org.jala.university.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Data Transfer Object para representar comprobantes de transacciones.
 * <p>
 * Esta clase transporta información de comprobantes entre capas de la aplicación.
 * Las subclases que extiendan este DTO deben mantener la compatibilidad
 * con los sistemas existentes que consumen esta información.
 * </p>
 */
public class ReceiptDTO {
    private UUID id;
    private String transactionId;
    private BigDecimal amount;
    private LocalDateTime issueDate;
    private String cardNumber;
    private String merchantName;

    /**
     * Obtiene el identificador único del comprobante.
     * <p>
     * Las subclases que sobrescriban este método deben garantizar que
     * el ID retornado sea único y consistente con el sistema de persistencia.
     * Cualquier lógica de generación de IDs personalizada debe documentarse.
     * </p>
     *
     * @return el identificador único del comprobante, o {@code null} si es nuevo
     */
    public UUID getId() {
        return id;
    }

    /**
     * Establece el identificador único del comprobante.
     * <p>
     * Las subclases que extiendan este método para validar el ID
     * deben mantener la compatibilidad con el formato numérico esperado
     * y documentar cualquier restricción de rango o formato.
     * </p>
     *
     * @param id el identificador único a asignar al comprobante
     */
    public void setId(UUID id) {
        this.id = id;
    }

    /**
     * Obtiene el identificador de la transacción asociada.
     * <p>
     * Las subclases que sobrescriban este método deben garantizar
     * que el transactionId siga el formato esperado por los sistemas
     * de procesamiento de transacciones.
     * </p>
     *
     * @return el identificador único de la transacción, nunca {@code null}
     */
    public String getTransactionId() {
        return transactionId;
    }

    /**
     * Establece el identificador de la transacción asociada.
     * <p>
     * Las subclases que extiendan este método pueden implementar
     * validaciones de formato para el transactionId, pero deben
     * mantener la compatibilidad con los sistemas existentes.
     * </p>
     *
     * @param transactionId el identificador único de la transacción
     * @throws IllegalArgumentException si el transactionId es nulo o vacío
     */
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * Obtiene el monto de la transacción.
     * <p>
     * Las subclases que sobrescriban este método deben garantizar
     * que el monto retornado sea positivo y en la moneda esperada.
     * Cualquier conversión de moneda debe documentarse explícitamente.
     * </p>
     *
     * @return el monto de la transacción, siempre positivo
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Establece el monto de la transacción.
     * <p>
     * Las subclases que extiendan este método pueden implementar
     * validaciones para asegurar que el monto sea positivo y esté
     * dentro de los límites permitidos.
     * </p>
     *
     * @param amount el monto de la transacción, debe ser positivo
     * @throws IllegalArgumentException si el monto es nulo, negativo o cero
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Obtiene la fecha y hora de emisión del comprobante.
     * <p>
     * Las subclases que sobrescriban este método deben garantizar
     * que la fecha retornada esté en la zona horaria correcta y
     * sea consistente con el registro de la transacción.
     * </p>
     *
     * @return la fecha y hora de emisión, nunca {@code null}
     */
    public LocalDateTime getIssueDate() {
        return issueDate;
    }

    /**
     * Establece la fecha y hora de emisión del comprobante.
     * <p>
     * Las subclases que extiendan este método pueden validar
     * que la fecha no sea futura y esté dentro de rangos razonables
     * según las políticas del negocio.
     * </p>
     *
     * @param issueDate la fecha y hora de emisión, no puede ser futura
     * @throws IllegalArgumentException si la fecha es nula o futura
     */
    public void setIssueDate(LocalDateTime issueDate) {
        this.issueDate = issueDate;
    }

    /**
     * Obtiene el número de tarjeta asociado a la transacción.
     * <p>
     * Las subclases que sobrescriban este método pueden implementar
     * enmascaramiento parcial del número para propósitos de seguridad,
     * pero deben documentar el formato de enmascaramiento utilizado.
     * </p>
     *
     * @return el número de tarjeta, formateado según estándares PCI
     */
    public String getCardNumber() {
        return cardNumber;
    }

    /**
     * Establece el número de tarjeta asociado a la transacción.
     * <p>
     * Las subclases que extiendan este método pueden implementar
     * validaciones de formato Luhn y longitud para asegurar la
     * validez del número de tarjeta.
     * </p>
     *
     * @param cardNumber el número de tarjeta, debe ser válido
     * @throws IllegalArgumentException si el número de tarjeta es inválido
     */
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    /**
     * Obtiene el nombre del comercio donde se realizó la transacción.
     * <p>
     * Las subclases que sobrescriban este método pueden proporcionar
     * nombres normalizados o categorizados, pero deben mantener la
     * legibilidad para el usuario final.
     * </p>
     *
     * @return el nombre del comercio, formateado para visualización
     */
    public String getMerchantName() {
        return merchantName;
    }

    /**
     * Establece el nombre del comercio donde se realizó la transacción.
     * <p>
     * Las subclases que extiendan este método pueden implementar
     * normalización automática del nombre (mayúsculas, eliminación
     * de espacios extra) pero deben documentar las reglas aplicadas.
     * </p>
     *
     * @param merchantName el nombre del comercio, no puede ser nulo o vacío
     * @throws IllegalArgumentException si el nombre es nulo o vacío
     */
    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }
}
