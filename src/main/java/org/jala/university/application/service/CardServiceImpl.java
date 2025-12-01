package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.exceptions.InsufficientCreditException;
import org.jala.university.domain.exceptions.InvalidCardException;
import org.jala.university.domain.exceptions.TransactionProcessingException;
import org.jala.university.domain.repository.CardRepository;
import org.jala.university.domain.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CardServiceImpl implements CardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CardServiceImpl.class);

    private static final int CARD_EXPIRATION_YEARS = 5;
    private static final int CREDIT_CARD_CUTOFF_DAYS = 30;
    private static final int CREDIT_CARD_PAYMENT_DUE_DAYS = 50;
    private static final long CARD_NUMBER_RANDOM_MULTIPLIER = 1_000_000_000_000_000L;
    private static final int CVV_RANDOM_MULTIPLIER = 1000;

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final CreditCardApplicationService creditCardApplicationService;

    public CardServiceImpl(final CardRepository cardRepository,
                           final TransactionRepository transactionRepository,
                           final CreditCardApplicationService creditCardApplicationService) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.creditCardApplicationService = creditCardApplicationService;
    }

    /**
     * Submits a credit card application for processing.
     * This method is not designed for extension and should not be overridden.
     *
     * @param application The credit card application to submit.
     * @return The submitted credit card application.
     */
    @Override
    public CreditCardApplication submitRequest(CreditCardApplication application) {
        return creditCardApplicationService.submitRequest(application);
    }

    /**
     * Saves a credit card application along with its attached documents.
     * This method is not designed for extension and should not be overridden.
     *
     * @param application The credit card application to save.
     * @param documents A list of attached documents.
     * @return The saved credit card application.
     */
    @Override
    public CreditCardApplication saveWithDocuments(CreditCardApplication application,
                                                   List<AttachedDocumentDto> documents) {
        return creditCardApplicationService.saveWithDocuments(application, documents);
    }

    /**
     * Finds a credit card application by its unique identifier.
     * This method is not designed for extension and should not be overridden.
     *
     * @param id The ID of the application to find.
     * @return An Optional containing the found application, or empty if not found.
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        return creditCardApplicationService.findById(id);
    }

    /**
     * Validates the requested credit limit against the maximum allowed limit.
     * This method is not designed for extension and should not be overridden.
     *
     * @param requestedLimit The credit limit requested by the user.
     * @param maxLimit The maximum credit limit allowed.
     * @return true if the requested limit is valid, false otherwise.
     */
    @Override
    public boolean validateCreditLimit(double requestedLimit, double maxLimit) {
        return creditCardApplicationService.validateCreditLimit(requestedLimit, maxLimit);
    }

    /**
     * Calculates the maximum credit limit based on the monthly income.
     * This method is not designed for extension and should not be overridden.
     *
     * @param monthlyIncome The monthly income of the applicant.
     * @return The calculated maximum credit limit.
     */
    @Override
    public double calculateMaxLimit(double monthlyIncome) {
        return creditCardApplicationService.calculateMaxLimit(monthlyIncome);
    }

    /**
     * Updates an existing credit card application.
     * This method is not designed for extension and should not be overridden.
     *
     * @param application The application with updated details.
     * @return The updated credit card application.
     */
    @Override
    public CreditCardApplication updateCreditCardApplication(CreditCardApplication application) {
        return creditCardApplicationService.updateCreditCardApplication(application);
    }

    /**
     * Processes a purchase transaction using a card.
     * This method is not designed for extension and should not be overridden.
     *
     * @param transaction The transaction to process.
     * @return The processed transaction.
     * @throws TransactionProcessingException if the transaction cannot be processed.
     */
    @Override
    @Transactional
    public Transaction processPurchase(Transaction transaction) {
        LOGGER.info("Processing purchase transaction: {}", transaction.getId());

        try {
            Card card = cardRepository.findById(transaction.getCardId())
                    .orElseThrow(() -> new InvalidCardException("Card not found"));

            if (card.getCardType() != org.jala.university.domain.enums.CardType.CREDIT) {
                throw new InvalidCardException("Only credit cards are allowed for this type of transaction");
            }

            if (card.getStatus() != CardStatus.ACTIVE) {
                throw new InvalidCardException("Card is not active: " + card.getStatus());
            }

            if (card.getAvailableCredit().compareTo(transaction.getAmount()) < 0) {
                throw new InsufficientCreditException("Insufficient credit for the transaction");
            }

            card.setAvailableCredit(card.getAvailableCredit().subtract(transaction.getAmount()));

            cardRepository.update(card);
            transactionRepository.save(transaction);

            LOGGER.info("Purchase transaction processed successfully: {}", transaction.getId());
            return transaction;

        } catch (InvalidCardException | InsufficientCreditException e) {
            LOGGER.error("Error processing purchase transaction: {}", e.getMessage());
            throw new TransactionProcessingException("Error processing purchase: " + e.getMessage(), e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error processing purchase transaction: {}", e.getMessage(), e);
            throw new TransactionProcessingException("Error processing purchase: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves a list of active cards for a specific user.
     * This method is not designed for extension and should not be overridden.
     *
     * @param userId The ID of the user.
     * @return A list of active cards belonging to the user.
     */
    @Override
    public List<Card> getActiveCardsByUser(UUID userId) {
        return cardRepository.findActiveByUserId(userId);
    }

    /**
     * Creates a new card based on a credit card application.
     * This method is not designed for extension and should not be overridden.
     *
     * @param application The credit card application.
     * @return The newly created card.
     */
    @Override
    public Card createCard(CreditCardApplication application) {
        Card card = new Card();
        card.setCardType(application.getCardTypeRequested());
        card.setCardNumber(generateCardNumber());
        card.setExpirationDate(LocalDate.now().plusYears(CARD_EXPIRATION_YEARS));
        card.setCvv(generateCvv());
        card.setStatus(CardStatus.PENDING_ACTIVATION);
        card.setUserId(application.getUserId());

        if (card.getCardType() == org.jala.university.domain.enums.CardType.CREDIT) {
            card.setCreditLimit(BigDecimal.valueOf(application.getCreditLimit()));
            card.setAvailableCredit(BigDecimal.valueOf(application.getCreditLimit()));
            card.setCutoffDate(LocalDate.now().plusDays(CREDIT_CARD_CUTOFF_DAYS));
            card.setPaymentDueDate(LocalDate.now().plusDays(CREDIT_CARD_PAYMENT_DUE_DAYS));
        }

        return cardRepository.save(card);
    }

    /**
     * Retrieves all cards in the system.
     * This method is not designed for extension and should not be overridden.
     *
     * @return A list of all cards.
     */
    @Override
    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    /**
     * Retrieves a card by its associated user ID.
     * This method is not designed for extension and should not be overridden.
     *
     * @param userId The ID of the user.
     * @return The card associated with the user.
     * @throws InvalidCardException if no card is found for the given user ID.
     */
    @Override
    public Card getCardByUserId(UUID userId) {
        return cardRepository.findByUserId(userId)
                .orElseThrow(() -> new InvalidCardException("Card not found for user: " + userId));
    }

    private String generateCardNumber() {
        // Simple number generation. In a real scenario, this should be more robust.
        return "4" + (long) (Math.random() * CARD_NUMBER_RANDOM_MULTIPLIER);
    }

    private String generateCvv() {
        return String.format("%03d", (int) (Math.random() * CVV_RANDOM_MULTIPLIER));
    }
}
