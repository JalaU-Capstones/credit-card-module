package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.CardStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Defines the contract for card-related business operations.
 * This interface provides methods for managing credit card applications,
 * processing transactions, and handling card lifecycle events.
 */
public interface CardService {

    /**
     * Submits a credit card application for processing.
     *
     * @param application The credit card application to submit.
     * @return The submitted credit card application.
     */
    CreditCardApplication submitRequest(CreditCardApplication application);

    /**
     * Saves a credit card application along with its attached documents.
     *
     * @param application The credit card application to save.
     * @param documents   A list of attached documents.
     * @return The saved credit card application.
     */
    CreditCardApplication saveWithDocuments(CreditCardApplication application, List<AttachedDocumentDto> documents);

    /**
     * Finds a credit card application by its unique identifier.
     *
     * @param id The ID of the application to find.
     * @return An Optional containing the found application, or empty if not found.
     */
    Optional<CreditCardApplication> findById(UUID id);

    /**
     * Validates the requested credit limit against the maximum allowed limit.
     *
     * @param requestedLimit The credit limit requested by the user.
     * @param maxLimit       The maximum credit limit allowed.
     * @return true if the requested limit is valid, false otherwise.
     */
    boolean validateCreditLimit(double requestedLimit, double maxLimit);

    /**
     * Calculates the maximum credit limit based on the monthly income.
     *
     * @param monthlyIncome The monthly income of the applicant.
     * @return The calculated maximum credit limit.
     */
    double calculateMaxLimit(double monthlyIncome);

    /**
     * Updates an existing credit card application.
     *
     * @param application The application with updated details.
     * @return The updated credit card application.
     */
    CreditCardApplication updateCreditCardApplication(CreditCardApplication application);

    /**
     * Processes a purchase transaction using a card.
     *
     * @param transaction The transaction to process.
     * @return The processed transaction.
     * @throws org.jala.university.domain.exceptions.TransactionProcessingException
     * if the transaction cannot be processed.
     */
    Transaction processPurchase(Transaction transaction)
        throws org.jala.university.domain.exceptions.TransactionProcessingException;

    /**
     * Retrieves a list of active cards for a specific user.
     *
     * @param userId The ID of the user.
     * @return A list of active cards belonging to the user.
     */
    List<Card> getActiveCardsByUser(UUID userId);

    /**
     * Creates a new card based on a credit card application.
     *
     * @param application The credit card application.
     * @return The newly created card.
     */
    Card createCard(CreditCardApplication application);

    /**
     * Creates an account for the user based on the approved credit card application.
     *
     * @param application The approved credit card application.
     * @return The UUID of the newly created account.
     */
    UUID createAccountForApplication(CreditCardApplication application); // Changed return type to UUID

    /**
     * Retrieves all cards in the system.
     *
     * @return A list of all cards.
     */
    List<Card> getAllCards();

    /**
     * Retrieves a card by its associated user ID.
     *
     * @param userId The ID of the user.
     * @return An Optional containing the card associated with the user, or empty if not found.
     */
    Optional<Card> findByUserId(UUID userId); // Changed return type to Optional<Card>

    /**
     * Updates the status of a card.
     *
     * @param cardId    The ID of the card to update.
     * @param newStatus The new status for the card.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     * @return The updated Card entity.
     */
    Card updateCardStatus(UUID cardId, CardStatus newStatus, UUID actingUserId);

    /**
     * Blocks a card, changing its status to BLOCKED.
     * A notification will be sent to the cardholder.
     *
     * @param cardId    The ID of the card to block.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     * @return The blocked Card entity.
     */
    Card blockCard(UUID cardId, UUID actingUserId);

    /**
     * Deletes a card from the system.
     * A notification will be sent to the cardholder before deletion.
     *
     * @param cardId    The ID of the card to delete.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     */
    void deleteCard(UUID cardId, UUID actingUserId);
}
