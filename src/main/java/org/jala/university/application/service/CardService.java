package org.jala.university.application.service;

import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.UUID;

/**
 * Service interface for card operations.
 */
public interface CardService {

    /**
     * Retrieves a card by user ID.
     *
     * @param userId the user's UUID
     * @return the card if found, null otherwise
     */
    Card getCardByUserId(UUID userId);

    /**
     * Creates a new card based on a credit card application.
     *
     * @param application the application to create the card from
     * @return the created card
     */
    Card createCard(CreditCardApplication application);

    /**
     * Checks if any card exists in the system.
     *
     * @return true if any card exists, false otherwise
     */
    boolean existsAnyCard();

    /**
     * Retrieves all cards in the system.
     * This method is restricted to administrators.
     *
     * @return list of all cards
     */
    List<Card> getAllCards();
}
