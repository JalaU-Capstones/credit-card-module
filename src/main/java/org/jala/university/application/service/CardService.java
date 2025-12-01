package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.CardStatus; // Import CardStatus

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardService {

    CreditCardApplication submitRequest(CreditCardApplication application);

    CreditCardApplication saveWithDocuments(CreditCardApplication application, List<AttachedDocumentDto> documents);

    Optional<CreditCardApplication> findById(UUID id);

    boolean validateCreditLimit(double requestedLimit, double maxLimit);

    double calculateMaxLimit(double monthlyIncome);

    CreditCardApplication updateCreditCardApplication(CreditCardApplication application);

    Transaction processPurchase(Transaction transaction);

    List<Card> getActiveCardsByUser(UUID userId);

    Card createCard(CreditCardApplication application);

    List<Card> getAllCards();

    Card getCardByUserId(UUID userId);

    /**
     * Updates the status of a card.
     *
     * @param cardId The ID of the card to update.
     * @param newStatus The new status for the card.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     * @return The updated Card entity.
     */
    Card updateCardStatus(UUID cardId, CardStatus newStatus, UUID actingUserId);

    /**
     * Blocks a card, changing its status to BLOCKED.
     * A notification will be sent to the cardholder.
     *
     * @param cardId The ID of the card to block.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     * @return The blocked Card entity.
     */
    Card blockCard(UUID cardId, UUID actingUserId);

    /**
     * Deletes a card from the system.
     * A notification will be sent to the cardholder before deletion.
     *
     * @param cardId The ID of the card to delete.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     */
    void deleteCard(UUID cardId, UUID actingUserId);
}
