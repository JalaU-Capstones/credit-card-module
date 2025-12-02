package org.jala.university.application.service;

import org.jala.university.application.dto.AccountDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.TransactionStatus;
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
 * Unit tests for the {@link CardServiceImpl} class.
 * These tests cover various scenarios for card operations, including purchase processing,
 * credit and status validation, and error handling.
 */
class CardServiceImplTest {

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

    /**
     * Sets up the testing environment before each test.
     * Initializes mocks and the {@link CardServiceImpl} instance.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new CardServiceImpl(cardRepository, transactionRepository,
                                      creditCardApplicationService, notificationService, userService, accountService);

        card = new Card();
        transaction = new Transaction();
    }

    /**
     * Nested class for testing purchase processing scenarios.
     */
    @Nested
    @DisplayName("Purchase Processing")
    class PurchaseProcessing {

        /**
         * Sets up specific mocks and test data for purchase processing tests.
         */
        @BeforeEach
        void setUp() {
            card = new Card();
            card.setId(UUID.randomUUID());
            card.setCardNumber("4111111111111111");
            card.setCardType(CardType.CREDIT);
            card.setStatus(CardStatus.ACTIVE);
            card.setCreditLimit(new BigDecimal("10000.00"));
            card.setAvailableCredit(new BigDecimal("10000.00"));
            card.setExpirationDate(LocalDate.now().plusYears(3));

            transaction = new Transaction();
            transaction.setId(UUID.randomUUID());
            transaction.setCardId(card.getId());
            transaction.setAmount(new BigDecimal("500.00"));
            transaction.setCommercialName("Test Store");
            transaction.setConcept("Test payment");
            transaction.setTimestamp(LocalDateTime.now());
            transaction.setStatus(TransactionStatus.PENDIENTE.name()); // Initial status

            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));
            // Default mock for save, can be overridden in specific tests
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
            when(cardRepository.update(any(Card.class))).thenReturn(card);
        }

        /**
         * Tests that if updating the card fails, the transaction is marked as rejected and saved.
         */
        @Test
        @DisplayName("Should handle card update failure and mark transaction as rejected")
        void shouldHandleCardUpdateFailureAndMarkTransactionAsRejected() {
            doThrow(new RuntimeException("DB error"))
                    .when(cardRepository).update(any(Card.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("DB error");

            // Verify that transactionRepository.save was called once with RECHAZADA status
            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
            assertThat(transactionCaptor.getValue().getResultingBalance()).isNull(); // No resulting balance on failure
        }

        /**
         * Tests that if saving the transaction initially fails, it's retried with RECHAZADA status.
         */
        @Test
        @DisplayName("Should handle transaction save failure and mark transaction as rejected")
        void shouldHandleTransactionSaveFailureAndMarkTransactionAsRejected() {
            // Mock the first save to throw, and the second save (from catch block) to succeed
            doThrow(new RuntimeException("Failed to save transaction")) // First call throws
                .doAnswer(invocation -> { // Second call (for rejected transaction)
                    Transaction t = invocation.getArgument(0);
                    assertThat(t.getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
                    return t;
                })
                .when(transactionRepository).save(any(Transaction.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Failed to save transaction");

            // Verify that transaction save was called twice
            verify(transactionRepository, times(2)).save(any(Transaction.class));
            // Verify card update was called before the first save attempt
            verify(cardRepository, times(1)).update(any(Card.class));
        }

        /**
         * Tests a successful purchase scenario for a credit card.
         * Verifies that available credit is updated, transaction status is APROBADA,
         * and resulting balance is correctly set.
         */
        @Test
        @DisplayName("Should process successful credit card purchase")
        void shouldProcessSuccessfulCreditCardPurchase() {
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

        /**
         * Tests a successful purchase scenario for a debit card.
         * Verifies that account balance is updated, transaction status is APROBADA,
         * and resulting balance is correctly set.
         */
        @Test
        @DisplayName("Should process successful debit card purchase")
        void shouldProcessSuccessfulDebitCardPurchase() {
            card.setCardType(CardType.DEBIT);
            UUID accountId = UUID.randomUUID();
            card.setAssociatedAccountId(accountId);
            AccountDto account = new AccountDto();
            account.setId(accountId);
            account.setBalance(new BigDecimal("2000.00"));
            when(accountService.getAccountById(accountId)).thenReturn(account);

            BigDecimal initialAccountBalance = account.getBalance();
            BigDecimal purchaseAmount = transaction.getAmount();
            BigDecimal expectedAccountBalance = initialAccountBalance.subtract(purchaseAmount);

            Transaction result = service.processPurchase(transaction);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(TransactionStatus.APROBADA.name());
            assertThat(result.getResultingBalance()).isEqualTo(expectedAccountBalance);
            assertThat(account.getBalance()).isEqualTo(expectedAccountBalance); // Verify account object itself is updated

            InOrder inOrder = inOrder(cardRepository, accountService, transactionRepository);
            inOrder.verify(cardRepository).findById(any(UUID.class));
            inOrder.verify(accountService).getAccountById(accountId);
            inOrder.verify(accountService).updateAccount(any(AccountDto.class));
            inOrder.verify(transactionRepository).save(any(Transaction.class));
        }
    }

    /**
     * Nested class for testing credit and status validation scenarios.
     */
    @Nested
    @DisplayName("Credit and Status Validation")
    class CreditAndStatusValidation {

        /**
         * Sets up specific mocks and test data for validation tests.
         */
        @BeforeEach
        void setUp() {
            card = new Card();
            card.setId(UUID.randomUUID());
            card.setCardNumber("4111111111111111");
            card.setCardType(CardType.CREDIT);
            card.setStatus(CardStatus.ACTIVE);
            card.setCreditLimit(new BigDecimal("3000.00"));
            card.setAvailableCredit(new BigDecimal("3000.00"));
            card.setExpirationDate(LocalDate.now().plusYears(2));

            transaction = new Transaction();
            transaction.setId(UUID.randomUUID());
            transaction.setCardId(card.getId());
            transaction.setAmount(new BigDecimal("100.00"));
            transaction.setCommercialName("Merchant");
            transaction.setConcept("Test concept");
            transaction.setTimestamp(LocalDateTime.now());

            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));
            when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        }

        /**
         * Tests that a purchase is rejected when the card is blocked.
         * Verifies that a {@link TransactionProcessingException} is thrown and the transaction is saved as RECHAZADA.
         */
        @Test
        @DisplayName("Should reject purchase when card is blocked")
        void shouldRejectPurchaseWhenCardIsBlocked() {
            card.setStatus(CardStatus.BLOCKED);

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Card is not active");

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
        }

        /**
         * Tests that a purchase is rejected due to insufficient credit.
         * Verifies that a {@link TransactionProcessingException} is thrown and the transaction is saved as RECHAZADA.
         */
        @Test
        @DisplayName("Should reject purchase with insufficient credit")
        void shouldRejectPurchaseWithInsufficientCredit() {
            card.setAvailableCredit(new BigDecimal("50.00"));
            transaction.setAmount(new BigDecimal("100.00"));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Insufficient credit");

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
        }

        /**
         * Tests that a purchase is rejected when the card is not found.
         * Verifies that a {@link TransactionProcessingException} is thrown and the transaction is saved as RECHAZADA.
         */
        @Test
        @DisplayName("Should reject purchase when card not found")
        void shouldRejectPurchaseWhenCardNotFound() {
            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Card not found");

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
        }

        /**
         * Tests that a purchase is rejected for a debit card without an associated account.
         * Verifies that a {@link TransactionProcessingException} is thrown and the transaction is saved as RECHAZADA.
         */
        @Test
        @DisplayName("Should reject purchase with debit card without associated account")
        void shouldRejectPurchaseWithDebitCardWithoutAssociatedAccount() {
            card.setCardType(CardType.DEBIT);
            card.setAssociatedAccountId(null); // Ensure no associated account
            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Debit card has no associated account.");

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
        }

        /**
         * Tests that a purchase is rejected for a debit card when the associated account is not found.
         * Verifies that a {@link TransactionProcessingException} is thrown and the transaction is saved as RECHAZADA.
         */
        @Test
        @DisplayName("Should reject purchase with debit card when associated account not found")
        void shouldRejectPurchaseWithDebitCardWhenAccountNotFound() {
            card.setCardType(CardType.DEBIT);
            UUID accountId = UUID.randomUUID();
            card.setAssociatedAccountId(accountId);
            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));
            when(accountService.getAccountById(accountId)).thenReturn(null); // Account not found

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Associated account not found for debit card.");

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
        }

        /**
         * Tests that a purchase is rejected for a debit card due to insufficient balance in the associated account.
         * Verifies that a {@link TransactionProcessingException} is thrown and the transaction is saved as RECHAZADA.
         */
        @Test
        @DisplayName("Should reject purchase with debit card with insufficient account balance")
        void shouldRejectPurchaseWithDebitCardWithInsufficientAccountBalance() {
            card.setCardType(CardType.DEBIT);
            UUID accountId = UUID.randomUUID();
            card.setAssociatedAccountId(accountId);
            AccountDto account = new AccountDto();
            account.setId(accountId);
            account.setBalance(new BigDecimal("50.00")); // Insufficient balance
            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));
            when(accountService.getAccountById(accountId)).thenReturn(account);

            transaction.setAmount(new BigDecimal("100.00"));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Insufficient balance in associated account.");

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            verify(transactionRepository, times(1)).save(transactionCaptor.capture());
            assertThat(transactionCaptor.getValue().getStatus()).isEqualTo(TransactionStatus.RECHAZADA.name());
        }
    }
}
