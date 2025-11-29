package org.eia.university.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad de dominio que representa una Tarjeta de Débito.
 * Contiene toda la información y lógica de negocio relacionada con una tarjeta de débito.
 */
public class DebitCard {
    private Long id;
    private String number;
    private Long userId;
    private BigDecimal availableBalance;
    private String currency;
    private CardStatus status;
    private LocalDate expirationDate;

    /**
     * Constructor vacío requerido para frameworks
     */
    public DebitCard() {
    }

    /**
     * Constructor completo para crear una tarjeta de débito
     *
     * @param id Identificador único de la tarjeta
     * @param number Número de la tarjeta (16 dígitos)
     * @param userId Identificador del usuario propietario
     * @param availableBalance Saldo disponible actual
     * @param currency Moneda de la tarjeta
     * @param status Estado actual de la tarjeta
     * @param expirationDate Fecha de vencimiento
     */
    public DebitCard(Long id, String number, Long userId, BigDecimal availableBalance,
                     String currency, CardStatus status, LocalDate expirationDate) {
        validateCardNumber(number);
        validateBalance(availableBalance);

        this.id = id;
        this.number = number;
        this.userId = userId;
        this.availableBalance = availableBalance;
        this.currency = currency;
        this.status = status;
        this.expirationDate = expirationDate;
    }

    /**
     * Valida que el número de tarjeta tenga exactamente 16 dígitos numéricos
     *
     * @param number Número de tarjeta a validar
     * @throws IllegalArgumentException si el formato es inválido
     */
    private void validateCardNumber(String number) {
        if (number == null || !number.matches("\\d{16}")) {
            throw new IllegalArgumentException("El número de tarjeta debe tener exactamente 16 dígitos numéricos");
        }
    }

    /**
     * Valida que el saldo sea positivo o cero
     *
     * @param balance Saldo a validar
     * @throws IllegalArgumentException si el saldo es negativo
     */
    private void validateBalance(BigDecimal balance) {
        if (balance != null && balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El saldo no puede ser negativo");
        }
    }

    /**
     * Retorna el número de tarjeta enmascarado mostrando solo los últimos 4 dígitos
     *
     * @return Número enmascarado en formato "●●●● ●●●● ●●●● 1234"
     */
    public String getMaskedNumber() {
        if (number == null || number.length() != 16) {
            return "●●●● ●●●● ●●●● ●●●●";
        }
        String lastFour = number.substring(12);
        return "●●●● ●●●● ●●●● " + lastFour;
    }

    /**
     * Verifica si la tarjeta está activa
     *
     * @return true si el estado es ACTIVA, false en caso contrario
     */
    public boolean isActive() {
        return CardStatus.ACTIVA.equals(this.status);
    }

    /**
     * Verifica si la tarjeta está vencida comparando con la fecha actual
     *
     * @return true si la fecha de vencimiento es anterior a hoy
     */
    public boolean isExpired() {
        return expirationDate != null && expirationDate.isBefore(LocalDate.now());
    }

    /**
     * Verifica si hay saldo suficiente para realizar una compra
     *
     * @param amount Monto a verificar
     * @return true si el saldo disponible es mayor o igual al monto
     */
    public boolean hasSufficientBalance(BigDecimal amount) {
        if (amount == null || availableBalance == null) {
            return false;
        }
        return availableBalance.compareTo(amount) >= 0;
    }

    /**
     * Calcula el nuevo saldo después de descontar un monto
     *
     * @param amount Monto a descontar
     * @return Nuevo saldo resultante
     */
    public BigDecimal calculateNewBalance(BigDecimal amount) {
        if (amount == null) {
            return availableBalance;
        }
        return availableBalance.subtract(amount);
    }

    /**
     * Verifica si la tarjeta puede realizar transacciones
     * Valida que esté activa, no vencida y con saldo suficiente
     *
     * @param amount Monto de la transacción
     * @return true si puede realizar la transacción
     */
    public boolean canMakeTransaction(BigDecimal amount) {
        return isActive() && !isExpired() && hasSufficientBalance(amount);
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        validateCardNumber(number);
        this.number = number;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public void setAvailableBalance(BigDecimal availableBalance) {
        validateBalance(availableBalance);
        this.availableBalance = availableBalance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public CardStatus getStatus() {
        return status;
    }

    public void setStatus(CardStatus status) {
        this.status = status;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DebitCard debitCard = (DebitCard) o;
        return Objects.equals(number, debitCard.number);
    }

    @Override
    public int hashCode() {
        return Objects.hash(number);
    }

    @Override
    public String toString() {
        return "DebitCard{" +
                "id=" + id +
                ", number='" + getMaskedNumber() + '\'' +
                ", userId=" + userId +
                ", availableBalance=" + availableBalance +
                ", currency='" + currency + '\'' +
                ", status=" + status +
                ", expirationDate=" + expirationDate +
                '}';
    }
}