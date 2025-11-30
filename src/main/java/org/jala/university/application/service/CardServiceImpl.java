package org.jala.university.application.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for card operations.
 * Provides business logic for credit and debit card management.
 */
@Service
public class CardServiceImpl implements CardService {

  private static final int CARD_EXPIRATION_YEARS = 5;
  private final CardRepository cardRepository;

    /**
     * Constructs a new CardServiceImpl with the required repository.
     *
     * @param cardRepository The repository for card data access.
     */
    @Autowired
    public CardServiceImpl(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    /**
     * Retrieves a card associated with a specific user ID.
     *
     * @param userId The UUID of the user whose card is to be retrieved.
     * @return The {@link Card} associated with the user, or null if no card is found.
     */
    @Override
    @Transactional(readOnly = true)
    public Card getCardByUserId(UUID userId) {
        return cardRepository.findByUserId(userId);
    }

    /**
     * Creates a new card based on the details of an approved credit card application.
     *
     * @param application The {@link CreditCardApplication} from which to create the card.
     * @return The newly created and persisted {@link Card}.
     */
    @Override
    @Transactional
    public Card createCard(CreditCardApplication application) {
        CardType requestedType =
                application.getCardTypeRequested() == CardType.DEBIT
                        ? CardType.DEBIT
                        : CardType.CREDIT;

        Card card = new Card.Builder()
                .id(UUID.randomUUID())
                .type(requestedType)
                .cardNumber(generateCardNumber())
                .expirationDate(LocalDate.now().plusYears(CARD_EXPIRATION_YEARS))
                .cardholderName(application.getFullName())
                .status("ACTIVE")
                .requestId(application.getId())
                .userId(application.getUserId())
                .build();
        return cardRepository.save(card);
    }

    /**
     * Checks if at least one card exists in the system.
     *
     * @return {@code true} if at least one card exists, {@code false} otherwise.
     */
    @Override
    @Transactional(readOnly = true)
    public boolean existsAnyCard() {
        return cardRepository.count() > 0;
    }

    /**
     * Retrieves a list of all cards currently in the system.
     *
     * @return A {@link List} of all {@link Card} entities; an empty list if no cards exist.
     */
    @Override
    @Transactional(readOnly = true)
    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    private String generateCardNumber() {
        return String.valueOf(System.currentTimeMillis());
    }
}
