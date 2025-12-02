package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.enums.TransactionStatus;
import org.jala.university.domain.enums.UserRole;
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

/**
 * Service implementation for managing credit card operations and applications.
 * This class provides methods for submitting applications, processing transactions,
 * and managing card statuses.
 */
@Service
public class CardServiceImpl implements CardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CardServiceImpl.class);

    private static final int CARD_EXPIRATION_YEARS = 5;
    private static final int CREDIT_CARD_CUTOFF_DAYS = 30;
    private static final int CREDIT_CARD_PAYOFF_DUE_DAYS = 50;
    private static final long CARD_NUMBER_RANDOM_MULTIPLIER = 1_000_000_000_000_000L;
    private static final int CVV_RANDOM_MULTIPLIER = 1000;
    private static final int ACCOUNT_NUMBER_UUID_SUBSTRING_LENGTH = 8;

    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final CreditCardApplicationService creditCardApplicationService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final AccountService accountService;

    /**
     * Constructs a CardServiceImpl with necessary dependencies.
     *
     * @param cardRepository               Repository for card entities.
     * @param transactionRepository        Repository for transaction entities.
     * @param creditCardApplicationService Service for credit card application logic.
     * @param notificationService          Service for sending notifications.
     * @param userService                  Service for user-related operations.
     * @param accountService               Service for account-related operations.
     */
    public CardServiceImpl(final CardRepository cardRepository,
                           final TransactionRepository transactionRepository,
                           final CreditCardApplicationService creditCardApplicationService,
                           final NotificationService notificationService,
                           final UserService userService,
                           final AccountService accountService) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.creditCardApplicationService = creditCardApplicationService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.accountService = accountService;
    }

    /**
     * Submits a credit card application for processing.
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
     *
     * @param application The credit card application to save.
     * @param documents   A list of attached documents.
     * @return The saved credit card application.
     */
    @Override
    public CreditCardApplication saveWithDocuments(CreditCardApplication application,
                                                   List<AttachedDocumentDto> documents) {
        return creditCardApplicationService.saveWithDocuments(application, documents);
    }

    /**
     * Finds a credit card application by its unique identifier.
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
     *
     * @param requestedLimit The credit limit requested by the user.
     * @param maxLimit       The maximum credit limit allowed.
     * @return true if the requested limit is valid, false otherwise.
     */
    @Override
    public boolean validateCreditLimit(double requestedLimit, double maxLimit) {
        return creditCardApplicationService.validateCreditLimit(requestedLimit, maxLimit);
    }

    /**
     * Calculates the maximum credit limit based on the monthly income.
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
     * This method handles credit and debit card transactions, updates balances,
     * and sets the transaction status (APROBADA or RECHAZADA).
     *
     * @param transaction The transaction to process.
     * @return The processed transaction with updated status and resulting balance.
     * @throws TransactionProcessingException if the transaction cannot be processed due to
     *                                        invalid card, insufficient credit/balance, or other errors.
     */
    @Override
    @Transactional
    public Transaction processPurchase(Transaction transaction) {
        LOGGER.info("Processing purchase transaction: {}", transaction.getId());

        try {
            Card card = cardRepository.findById(transaction.getCardId())
                    .orElseThrow(() -> new InvalidCardException("Card not found"));

            if (card.getStatus() != CardStatus.ACTIVE) {
                throw new InvalidCardException("Card is not active: " + card.getStatus());
            }

            BigDecimal transactionAmount = transaction.getAmount();
            BigDecimal resultingBalance;

            if (card.getCardType() == org.jala.university.domain.enums.CardType.CREDIT) {
                if (card.getAvailableCredit().compareTo(transactionAmount) < 0) {
                    throw new InsufficientCreditException("Insufficient credit for the transaction");
                }
                card.setAvailableCredit(card.getAvailableCredit().subtract(transactionAmount));
                resultingBalance = card.getAvailableCredit();
                cardRepository.update(card);
            } else if (card.getCardType() == org.jala.university.domain.enums.CardType.DEBIT) {
                if (card.getAssociatedAccountId() == null) {
                    throw new InvalidCardException("Debit card has no associated account.");
                }
                AccountDto account = accountService.getAccountById(card.getAssociatedAccountId());
                if (account == null) {
                    throw new InvalidCardException("Associated account not found for debit card.");
                }
                if (account.getBalance().compareTo(transactionAmount) < 0) {
                    throw new InsufficientCreditException("Insufficient balance in associated account.");
                }
                account.setBalance(account.getBalance().subtract(transactionAmount));
                resultingBalance = account.getBalance();
                accountService.updateAccount(account);
            } else {
                throw new InvalidCardException("Unsupported card type for purchase: " + card.getCardType());
            }

            transaction.setStatus(TransactionStatus.APROBADA.name());
            transaction.setResultingBalance(resultingBalance);
            transactionRepository.save(transaction);

            LOGGER.info("Purchase transaction processed successfully: {}", transaction.getId());
            return transaction;

        } catch (InvalidCardException | InsufficientCreditException e) {
            LOGGER.error("Error processing purchase transaction: {}", e.getMessage());
            transaction.setStatus(TransactionStatus.RECHAZADA.name());
            transactionRepository.save(transaction); // Save transaction with RECHAZADA status
            throw new TransactionProcessingException("Error processing purchase: " + e.getMessage(), e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error processing purchase transaction: {}", e.getMessage(), e);
            transaction.setStatus(TransactionStatus.RECHAZADA.name());
            transactionRepository.save(transaction); // Save transaction with RECHAZADA status
            throw new TransactionProcessingException("Error processing purchase: " + e.getMessage(), e);
        }
    }

    /**
     * Retrieves a list of active cards for a specific user.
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
     *
     * @param application The credit card application.
     * @return The newly created card.
     */
    @Override
    @Transactional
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
            card.setPaymentDueDate(LocalDate.now().plusDays(CREDIT_CARD_PAYOFF_DUE_DAYS));
        } else if (card.getCardType() == org.jala.university.domain.enums.CardType.DEBIT) {
            // Set the associated account ID for debit cards
            card.setAssociatedAccountId(application.getAccountId());
        }

        Card savedCard = cardRepository.save(card);

        LOGGER.debug("createCard: Card saved. ID: {}, UserID: {}", savedCard.getId(), savedCard.getUserId());
        LOGGER.debug("createCard: Attempting to send notifications for new card creation: {}", savedCard.getId());
        String adminMessage = String.format(
            "Se ha creado una nueva tarjeta (Número: %s) con estado PENDIENTE_ACTIVACION "
                + "para el usuario %s.",
            savedCard.getCardNumber(), application.getFullName());
        LOGGER.debug("createCard: Calling createNotificationToRole for ADMIN with message: {}", adminMessage);
        notificationService.createNotificationToRole(UserRole.ADMIN, adminMessage, savedCard.getId());
        LOGGER.debug("createCard: Notifications triggered for new card creation: {}", savedCard.getId());

        return savedCard;
    }

    /**
     * Creates an account for the user based on the approved credit card application.
     *
     * @param application The approved credit card application.
     * @return The UUID of the newly created account.
     */
    @Override
    @Transactional
    public UUID createAccountForApplication(CreditCardApplication application) {
        LOGGER.debug("createAccountForApplication: Processing application ID: {}, UserID: {}",
                application.getId(), application.getUserId());

        AccountDto accountDto = new AccountDto();
        accountDto.setUserId(application.getUserId());
        accountDto.setName(application.getFullName() + "'s Account");
        accountDto.setAccountNumber(generateAccountNumber());
        accountDto.setBalance(BigDecimal.valueOf(application.getAccountBalance() != null
            ? application.getAccountBalance() : 0.0));
        accountDto.setCurrency(org.jala.university.domain.entity.Currency.valueOf(
            application.getAccountBalanceCurrency() != null
                ? application.getAccountBalanceCurrency() : "USD"));
        // Dynamically set AccountType based on CardTypeRequested
        if (application.getCardTypeRequested() == org.jala.university.domain.enums.CardType.DEBIT) {
            accountDto.setType(org.jala.university.domain.entity.AccountType.DEBIT_CARD);
        } else {
            accountDto.setType(org.jala.university.domain.entity.AccountType.CREDIT_CARD);
        }
        accountDto.setStatus(org.jala.university.domain.entity.AccountStatus.ACTIVE);

        AccountDto createdAccount = accountService.createAccount(accountDto);
        LOGGER.info("Account created for user {} based on application {}. Account ID: {}",
            application.getUserId(), application.getId(), createdAccount.getId());
        return createdAccount.getId(); // Return the ID of the newly created account
    }

    /**
     * Retrieves all cards in the system.
     *
     * @return A list of all cards.
     */
    @Override
    public List<Card> getAllCards() {
        return cardRepository.findAll();
    }

    /**
     * Retrieves a card by its associated user ID.
     *
     * @param userId The ID of the user.
     * @return An Optional containing the card associated with the user, or empty if not found.
     */
    @Override
    public Optional<Card> findByUserId(UUID userId) {
        return cardRepository.findByUserId(userId);
    }

    /**
     * Updates the status of a card.
     *
     * @param cardId       The ID of the card to update.
     * @param newStatus    The new status for the card.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     * @return The updated Card entity.
     * @throws InvalidCardException if the card with the given ID is not found.
     */
    @Override
    @Transactional
    public Card updateCardStatus(UUID cardId, CardStatus newStatus, UUID actingUserId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new InvalidCardException("Card not found with ID: " + cardId));
        CardStatus oldStatus = card.getStatus();
        card.setStatus(newStatus);
        Card updatedCard = cardRepository.save(card);

        LOGGER.debug("updateCardStatus: Card updated. ID: {}, UserID: {}, New Status: {}",
            updatedCard.getId(), updatedCard.getUserId(), newStatus.name());
        LOGGER.debug("updateCardStatus: Attempting to send notifications for card status update: {}",
            updatedCard.getId());
        if (newStatus == CardStatus.ACTIVE && oldStatus == CardStatus.PENDING_ACTIVATION) {
            String userMessage = String.format("Su tarjeta con número %s ha sido activada.",
                updatedCard.getCardNumber());
            LOGGER.debug("updateCardStatus: Calling createNotificationToUser for user {} "
                + "with message: {}", updatedCard.getUserId(), userMessage);
            notificationService.createNotificationToUser(updatedCard.getUserId(), userMessage,
                updatedCard.getId());
        }

        UserDto actingUser = userService.getUserById(actingUserId);
        String actingUserName = (actingUser != null)
            ? actingUser.getFirstName() + " " + actingUser.getLastName()
            : "Administrador Desconocido";
        String adminMessage = String.format("El %s ha cambiado el estado de la tarjeta "
                + "(Número: %s) a: %s.",
            actingUserName, updatedCard.getCardNumber(), newStatus.name());
        LOGGER.debug("updateCardStatus: Calling createNotificationToRole for ADMIN with message: {}",
            adminMessage);
        notificationService.createNotificationToRole(UserRole.ADMIN, adminMessage, updatedCard.getId());
        LOGGER.debug("updateCardStatus: Notifications triggered for card status update: {}",
            updatedCard.getId());

        return updatedCard;
    }

    /**
     * Blocks a card, changing its status to BLOCKED.
     * A notification will be sent to the cardholder.
     *
     * @param cardId       The ID of the card to block.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     * @return The blocked Card entity.
     * @throws InvalidCardException if the card with the given ID is not found.
     */
    @Override
    @Transactional
    public Card blockCard(UUID cardId, UUID actingUserId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new InvalidCardException("Card not found with ID: " + cardId));

        if (card.getStatus() == CardStatus.BLOCKED) {
            LOGGER.warn("Attempted to block an already blocked card: {}", cardId);
            return card;
        }

        card.setStatus(CardStatus.BLOCKED);
        Card blockedCard = cardRepository.save(card);

        LOGGER.debug("blockCard: Card blocked. ID: {}, UserID: {}",
            blockedCard.getId(), blockedCard.getUserId());
        LOGGER.debug("blockCard: Attempting to send notifications for card blocking: {}",
            blockedCard.getId());
        String userMessage = String.format("Su tarjeta con número %s ha sido bloqueada "
            + "por un administrador.", blockedCard.getCardNumber());
        LOGGER.debug("blockCard: Calling createNotificationToUser for user {} with message: {}",
            blockedCard.getUserId(), userMessage);
        notificationService.createNotificationToUser(blockedCard.getUserId(), userMessage,
            blockedCard.getId());
        LOGGER.info("Card {} blocked and notification sent to user {}", cardId, blockedCard.getUserId());

        UserDto actingUser = userService.getUserById(actingUserId);
        String actingUserName = (actingUser != null)
            ? actingUser.getFirstName() + " " + actingUser.getLastName()
            : "Administrador Desconocido";
        String adminMessage = String.format("El %s ha bloqueado la tarjeta (Número: %s) "
            + "del usuario %s.",
            actingUserName, blockedCard.getCardNumber(),
            actingUser.getFirstName() + " " + actingUser.getLastName());
        LOGGER.debug("blockCard: Calling createNotificationToRole for ADMIN with message: {}",
            adminMessage);
        notificationService.createNotificationToRole(UserRole.ADMIN, adminMessage, blockedCard.getId());
        LOGGER.debug("blockCard: Notifications triggered for card blocking: {}", blockedCard.getId());

        return blockedCard;
    }

    /**
     * Deletes a card from the system.
     * A notification will be sent to the cardholder before deletion.
     *
     * @param cardId       The ID of the card to delete.
     * @param actingUserId The ID of the user performing the action (e.g., Admin).
     * @throws InvalidCardException if the card with the given ID is not found.
     */
    @Override
    @Transactional
    public void deleteCard(UUID cardId, UUID actingUserId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new InvalidCardException("Card not found with ID: " + cardId));

        LOGGER.debug("deleteCard: Card found. ID: {}, UserID: {}", card.getId(), card.getUserId());
        LOGGER.debug("deleteCard: Attempting to send notifications for card deletion: {}", card.getId());
        String userMessage = String.format("Su tarjeta con número %s ha sido eliminada del sistema "
            + "por un administrador.", card.getCardNumber());
        LOGGER.debug("deleteCard: Calling createNotificationToUser for user {} with message: {}",
            card.getUserId(), userMessage);
        notificationService.createNotificationToUser(card.getUserId(), userMessage, card.getId());
        LOGGER.info("Notification sent to user {} about deletion of card {}", card.getUserId(), cardId);

        cardRepository.deleteById(cardId);
        LOGGER.info("Card {} deleted from the system.", cardId);

        UserDto actingUser = userService.getUserById(actingUserId);
        String actingUserName = (actingUser != null)
            ? actingUser.getFirstName() + " " + actingUser.getLastName()
            : "Administrador Desconocido";
        String adminMessage = String.format("El %s ha eliminado la tarjeta (Número: %s) "
            + "del usuario %s.",
            actingUserName, card.getCardNumber(),
            actingUser.getFirstName() + " " + actingUser.getLastName());
        LOGGER.debug("deleteCard: Calling createNotificationToRole for ADMIN with message: {}",
            adminMessage);
        notificationService.createNotificationToRole(UserRole.ADMIN, adminMessage, card.getId());
        LOGGER.debug("deleteCard: Notifications triggered for card deletion: {}", card.getId());
    }

    /**
     * Generates a simple, pseudo-random card number.
     * In a real-world scenario, this would involve a more robust and secure generation process.
     *
     * @return A generated card number string.
     */
    private String generateCardNumber() {
        return "4" + (long) (Math.random() * CARD_NUMBER_RANDOM_MULTIPLIER);
    }

    /**
     * Generates a simple, pseudo-random CVV.
     * In a real-world scenario, this would involve a more robust and secure generation process.
     *
     * @return A generated CVV string.
     */
    private String generateCvv() {
        return String.format("%03d", (int) (Math.random() * CVV_RANDOM_MULTIPLIER));
    }

    /**
     * Generates a simple account number based on a UUID substring.
     * In a real-world scenario, this would involve a more robust and secure generation process.
     *
     * @return A generated account number string.
     */
    private String generateAccountNumber() {
        return "ACC-" + UUID.randomUUID().toString().substring(0, ACCOUNT_NUMBER_UUID_SUBSTRING_LENGTH).toUpperCase();
    }
}
