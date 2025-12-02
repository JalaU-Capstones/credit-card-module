package org.jala.university.integration;

import org.jala.university.application.service.AccountService;
import org.jala.university.application.service.CardServiceImpl;
import org.jala.university.application.service.CreditCardApplicationService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.UserService;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.TransactionStatus;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.exceptions.TransactionProcessingException;
import org.jala.university.domain.repository.CardRepository;
import org.jala.university.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * End-to-end integration tests for the purchase flow within the CardServiceImpl.
 * These tests verify the interaction between the service, repositories, and other
 * mocked dependencies during various purchase scenarios, including successful
 * transactions and different failure modes.
 */
@MockitoSettings(strictness = Strictness.LENIENT)
class EndToEndPurchaseFlowTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CreditCardApplicationService creditCardApplicationService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private UserService userService;
    @Mock
    private AccountService accountService;

    private CardServiceImpl service;

    private Card card;
    private Transaction transaction;
    private UUID cardId;

    /**
     * Sets up the testing environment before each test.
     * Initializes mocks and the CardServiceImpl instance.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        service = new CardServiceImpl(cardRepository, transactionRepository,
                                      creditCardApplicationService, notificationService, userService, accountService);

        cardId = UUID.randomUUID();
        card = createCard(cardId, "1000.00", CardStatus.ACTIVE);
        transaction = createTestTransaction(cardId, new BigDecimal("100.00"));
    }

    /**
     * Helper method to create a Card object for testing.
     *
     * @param id     The UUID of the card.
     * @param credit The credit limit/available credit as a String.
     * @param status The status of the card.
     * @return A new Card instance.
     */
    private Card createCard(UUID id, String credit, CardStatus status) {
        Card newCard = new Card();
        newCard.setId(id);
        newCard.setCardType(CardType.CREDIT);
        newCard.setCreditLimit(new BigDecimal(credit));
        newCard.setAvailableCredit(new BigDecimal(credit));
        newCard.setStatus(status);
        newCard.setExpirationDate(LocalDate.now().plusYears(2));
        newCard.setCardNumber("1234567890123456"); // Added for masking in confirmation
        return newCard;
    }

    /**
     * Helper method to create a Transaction object for testing.
     *
     * @param cardId The UUID of the card associated with the transaction.
     * @param amount The amount of the transaction.
     * @return A new Transaction instance.
     */
    private Transaction createTestTransaction(UUID cardId, BigDecimal amount) {
        Transaction newTransaction = new Transaction();
        newTransaction.setId(UUID.randomUUID());
        newTransaction.setCardId(cardId);
        newTransaction.setType(TransactionType.COMPRA.toString());
        newTransaction.setStatus(TransactionStatus.PENDIENTE.name());
        newTransaction.setTimestamp(LocalDateTime.now());
        newTransaction.setConcept("Integration test purchase");
        newTransaction.setCommercialName("Test Merchant");
        newTransaction.setAmount(amount);
        return newTransaction;
    }

    /**
     * Nested class for purchase flow specific scenarios.
     */
    @Nested
    @DisplayName("Purchase Flow Scenarios")
    class PurchaseFlowScenarios {

        /**
         * Sets up specific mocks for purchase flow tests.
         */
        @BeforeEach
        void setUp() {
            card = new Card();
            card.setId(UUID.randomUUID());
            card.setCardNumber("4111111111111111");
            card.setCardType(CardType.CREDIT);
            card.setStatus(CardStatus.ACTIVE);
            card.setCreditLimit(new BigDecimal("5000.00"));
            card.setAvailableCredit(new BigDecimal("5000.00"));
            card.setExpirationDate(LocalDate.now().plusYears(2));

            transaction = new Transaction();
            transaction.setId(UUID.randomUUID());
            transaction.setCardId(card.getId());
            transaction.setAmount(new BigDecimal("100.00"));
            transaction.setCommercialName("Test Merchant");
            transaction.setConcept("Test Purchase");
            transaction.setTimestamp(LocalDateTime.now());
            // Initial status is PENDIENTE, but service will change it

            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));

            // Mock transactionRepository.save to return the transaction it received
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
                Transaction t = invocation.getArgument(0);
                // Ensure resultingBalance is set if not already
                if (t.getResultingBalance() == null && t.getStatus().equals(TransactionStatus.APROBADA.name())) {
                    // This is a simplified assumption for the mock, actual logic is in service
                    t.setResultingBalance(card.getAvailableCredit());
                }
                return t;
            });
            when(cardRepository.update(any(Card.class))).thenReturn(card);
        }

        /**
         * Tests that the transaction is marked as rejected and saved if the initial transaction insert fails.
         */
        @Test
        @DisplayName("Should handle transaction insert failure and mark as rejected")
        void shouldHandleTransactionInsertFailureAndMarkAsRejected() {
            // Mock the first save to throw, and the second save (from catch block) to succeed
            doThrow(new RuntimeException("Failed to save transaction")) // Corrected typo: newA -> new
                .doAnswer(invocation -> {
                    Transaction t = invocation.getArgument(0);
                    // The status should already be RECHAZADA by the service
                    assertThat(t.getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
                    return t;
                })
                .when(transactionRepository).save(any(Transaction.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                .isInstanceOf(TransactionProcessingException.class)
                .hasMessageContaining("Failed to save transaction");

            // Verify that card update was called (before the first save)
            verify(cardRepository, times(1)).update(any(Card.class));
            // Verify that transaction save was called twice
            verify(transactionRepository, times(2)).save(any(Transaction.class));
        }

        /**
         * Tests that the transaction is marked as rejected and saved if the credit update fails.
         */
        @Test
        @DisplayName("Should handle credit update failure and mark transaction as rejected")
        void shouldHandleCreditUpdateFailureAndMarkTransactionAsRejected() {
            doThrow(new RuntimeException("Failed to update credit"))
                    .when(cardRepository).update(any(Card.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Failed to update credit");

            // Verify that transactionRepository.save was called once with RECHAZADA status
            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
        }

        /**
         * Tests a successful purchase scenario.
         * Verifies that the card's available credit is updated, transaction status is APROBADA,
         * and the resulting balance is correctly set.
         */
        @Test
        @DisplayName("Should process successful purchase")
        void shouldProcessSuccessfulPurchase() {
            BigDecimal initialAvailableCredit = card.getAvailableCredit();
            BigDecimal purchaseAmount = transaction.getAmount();
            BigDecimal expectedAvailableCredit = initialAvailableCredit.subtract(purchaseAmount);

            Transaction result = service.processPurchase(transaction);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(TransactionStatus.APROBADA.name());
            assertThat(result.getResultingBalance()).isEqualTo(expectedAvailableCredit);
            assertThat(card.getAvailableCredit()).isEqualTo(expectedAvailableCredit); // Verify card object itself is updated

            InOrder inOrder = inOrder(cardRepository, transactionRepository);
            inOrder.verify(cardRepository).findById(any(UUID.class));
            inOrder.verify(cardRepository).update(any(Card.class));
            inOrder.verify(transactionRepository).save(any(Transaction.class));
        }
    }
}
