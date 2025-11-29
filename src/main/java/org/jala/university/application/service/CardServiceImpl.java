package org.jala.university.application.service;

import java.time.LocalDate;
import java.util.UUID;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.repository.CardRepository;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public final class CardServiceImpl implements CardService {

  private static final int CARD_EXPIRATION_YEARS = 5;
  private final CardRepository cardRepository;
  private final CreditCardApplicationDAO creditCardApplicationDAO;

  @Autowired
  public CardServiceImpl(CardRepository cardRepository, CreditCardApplicationDAO creditCardApplicationDAO) {
    this.cardRepository = cardRepository;
    this.creditCardApplicationDAO = creditCardApplicationDAO;
  }

  @Override
  public Card getCardByUserId(UUID userId) {
    // Devuelve la tarjeta asociada a un usuario
    return cardRepository.findByUserId(userId);
  }

  @Override
  public Card createCard(CreditCardApplication application) {
    // Verifica si la solicitud de tarjeta es válida
    if (application == null || application.getUserId() == null) {
      throw new IllegalArgumentException("Invalid Credit Card Application.");
    }

    // Verifica si el usuario ya tiene una tarjeta activa
    if (cardRepository.findByUserId(application.getUserId()) != null) {
      throw new IllegalStateException("The user already has an active card.");
    }

    // Crea la tarjeta a partir de la solicitud
    CardType requestedType =
        application.getCardTypeRequested() == CardType.DEBIT
            ? CardType.DEBIT
            : CardType.CREDIT;

    Card card = new Card.Builder()
        .id(UUID.randomUUID())
        .type(requestedType)
        .cardNumber(generateCardNumber()) // Genera un número de tarjeta único
        .expirationDate(LocalDate.now().plusYears(CARD_EXPIRATION_YEARS))
        .cardHolderName(application.getFullName())
        .status("ACTIVE") // La tarjeta está activa por defecto
        .requestId(application.getId())
        .userId(application.getUserId())
        .build();

    // Guarda la tarjeta en el repositorio
    return cardRepository.save(card);
  }

  @Override
  public boolean existsAnyCard() {
    // Verifica si existe alguna tarjeta en la base de datos
    return cardRepository.count() > 0;
  }

  @Override
  public CreditCardApplication getCreditCardApplicationByUserId(UUID userId) {
    // Obtiene la solicitud de tarjeta asociada a un usuario
    return creditCardApplicationDAO.findById(userId)
        .orElseThrow(() -> new RuntimeException("Credit Card Application not found for user: " + userId));
  }

  private String generateCardNumber() {
    // Generación simplificada del número de tarjeta (en la práctica, debe ser más robusto y único)
    return "CARD-" + System.currentTimeMillis();  // Un número simple basado en el tiempo (mejorar en producción)
  }
}
