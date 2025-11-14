package org.jala.university.domain.entity;
//CAMBIO MINIMO

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad que representa una tarjeta de crédito dentro del sistema.
 */
@Entity
@Table(name = "credit_card")
public final class CreditCard {
//CAMBIO MINIMO

  private static final int CARD_NUMBER_LENGTH = 16;
  private static final int SECURITY_CODE_LENGTH = 4;

  @Id
  @Column(columnDefinition = "BINARY(16)")
  private UUID id;

  @Column(name = "card_number", nullable = false, length = CARD_NUMBER_LENGTH, unique = true)
  private String cardNumber;

  @Column(name = "expiration_date", nullable = false)
  private LocalDate expirationDate;

  @Column(name = "security_code", nullable = false, length = SECURITY_CODE_LENGTH)
  private String securityCode;

  @Column(name = "is_active")
  private boolean active;

  @Column(name = "activation_date")
  private LocalDateTime activationDate;

  @Column(name = "request_id", columnDefinition = "BINARY(16)")
  private UUID requestId;

  @Column(name = "created_at", insertable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at", insertable = false, updatable = false)
  private LocalDateTime updatedAt;

  /**
   * Constructor vacío requerido por JPA.
   */
  public CreditCard() {
    // Constructor por defecto
  }

  /**
   * Constructor con parámetros.
   *
   * @param id             identificador único de la tarjeta.
   * @param cardNumber     número de tarjeta de crédito.
   * @param expirationDate fecha de expiración de la tarjeta.
   * @param securityCode   código de seguridad de la tarjeta.
   * @param requestId      identificador de la solicitud asociada.
   */
  public CreditCard(UUID id, String cardNumber, LocalDate expirationDate,
      String securityCode, UUID requestId) {
    this.id = id;
    this.cardNumber = cardNumber;
    this.expirationDate = expirationDate;
    this.securityCode = securityCode;
    this.requestId = requestId;
    this.active = false;
  }

  /**
   * Obtiene el identificador único de la tarjeta.
   *
   * @return el UUID de la tarjeta.
   */
  public UUID getId() {
    return id;
  }

  /**
   * Establece el identificador único de la tarjeta.
   *
   * @param id el UUID que se asignará a la tarjeta.
   */
  public void setId(UUID id) {
    this.id = id;
  }

  /**
   * Obtiene el número de tarjeta de crédito.
   *
   * @return el número de la tarjeta.
   */
  public String getCardNumber() {
    return cardNumber;
  }

  /**
   * Establece el número de tarjeta de crédito.
   *
   * @param cardNumber número de tarjeta que se asignará.
   */
  public void setCardNumber(String cardNumber) {
    this.cardNumber = cardNumber;
  }

  /**
   * Obtiene la fecha de expiración de la tarjeta.
   *
   * @return la fecha de expiración.
   */
  public LocalDate getExpirationDate() {
    return expirationDate;
  }

  /**
   * Establece la fecha de expiración de la tarjeta.
   *
   * @param expirationDate fecha de expiración que se asignará.
   */
  public void setExpirationDate(LocalDate expirationDate) {
    this.expirationDate = expirationDate;
  }

  /**
   * Obtiene el código de seguridad de la tarjeta.
   *
   * @return el código de seguridad.
   */
  public String getSecurityCode() {
    return securityCode;
  }

  /**
   * Establece el código de seguridad de la tarjeta.
   *
   * @param securityCode código de seguridad que se asignará.
   */
  public void setSecurityCode(String securityCode) {
    this.securityCode = securityCode;
  }

  /**
   * Indica si la tarjeta está activa.
   *
   * @return true si la tarjeta está activa, false en caso contrario.
   */
  public boolean isActive() {
    return active;
  }

  /**
   * Establece el estado de activación de la tarjeta.
   *
   * @param active true si la tarjeta estará activa, false en caso contrario.
   */
  public void setActive(boolean active) {
    this.active = active;
  }

  /**
   * Obtiene la fecha y hora de activación de la tarjeta.
   *
   * @return la fecha y hora en que la tarjeta fue activada.
   */
  public LocalDateTime getActivationDate() {
    return activationDate;
  }

  /**
   * Establece la fecha y hora de activación de la tarjeta.
   *
   * @param activationDate fecha y hora que se asignará.
   */
  public void setActivationDate(LocalDateTime activationDate) {
    this.activationDate = activationDate;
  }

  /**
   * Obtiene el identificador de la solicitud asociada.
   *
   * @return el UUID de la solicitud.
   */
  public UUID getRequestId() {
    return requestId;
  }

  /**
   * Establece el identificador de la solicitud asociada.
   *
   * @param requestId UUID de la solicitud que se asignará.
   */
  public void setRequestId(UUID requestId) {
    this.requestId = requestId;
  }

  /**
   * Obtiene la fecha y hora de creación de la tarjeta.
   *
   * @return la fecha y hora de creación.
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Obtiene la fecha y hora de actualización de la tarjeta.
   *
   * @return la fecha y hora de la última actualización.
   */
  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

}
