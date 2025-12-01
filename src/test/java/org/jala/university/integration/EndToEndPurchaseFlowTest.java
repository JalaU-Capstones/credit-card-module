package org.jala.university.integration;

import org.jala.university.application.service.CardServiceImpl;
import org.jala.university.application.service.CreditCardApplicationService;
import org.jala.university.application.service.NotificationService; // Added import
import org.jala.university.application.service.UserService; // Added import
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.TransactionStatus;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.repository.CardRepository;
import org.jala.university.domain.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;
import org.mockito.Mock; // Added import
import org.mockito.MockitoAnnotations; // Added import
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

@MockitoSettings(strictness = Strictness.LENIENT)
class EndToEndPurchaseFlowTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private CreditCardApplicationService creditCardApplicationService;
    @Mock
    private NotificationService notificationService; // Added mock
    @Mock
    private UserService userService; // Added mock

    private CardServiceImpl service;

    private Card card;
    private Transaction transaction;
    private UUID cardId;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize mocks

        // No longer need to mock these manually if using @Mock and MockitoAnnotations.openMocks(this)
        // cardRepository = mock(CardRepository.class);
        // transactionRepository = mock(TransactionRepository.class);
        // creditCardApplicationService = mock(CreditCardApplicationService.class);

        service = new CardServiceImpl(cardRepository, transactionRepository, 
                                      creditCardApplicationService, notificationService, userService); // Updated constructor

        cardId = UUID.randomUUID();
        card = createCard(cardId, "1000.00", CardStatus.ACTIVE);
        transaction = createTestTransaction(cardId, new BigDecimal("100.00"));
    }

    private Card createCard(UUID id, String credit, CardStatus status) {
        Card card = new Card();
        card.setId(id);
        card.setCardType(CardType.CREDIT);
        card.setCreditLimit(new BigDecimal(credit));
        card.setAvailableCredit(new BigDecimal(credit));
        card.setStatus(status);
        card.setExpirationDate(LocalDate.now().plusYears(2));
        return card;
    }

    private Transaction createTestTransaction(UUID cardId, BigDecimal amount) {
        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setCardId(cardId);
        transaction.setType(TransactionType.COMPRA.toString());
        transaction.setStatus(TransactionStatus.PENDIENTE.name());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setConcept("Integration test purchase");
        transaction.setAmount(amount); // Set amount here
        return transaction;
    }

    @Nested
    @DisplayName("Purchase Flow Scenarios")
    class PurchaseFlowScenarios {

        @BeforeEach
        void setUp() {
            // Mocks are already initialized by the outer @BeforeEach and MockitoAnnotations.openMocks(this)
            // No need to re-initialize them here.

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
            transaction.setStatus(TransactionStatus.PENDIENTE.name());

            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));

            when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
            when(cardRepository.update(any(Card.class))).thenReturn(card);
        }

        @Test
        @DisplayName("Should rollback when transaction insert fails")
        void shouldRollbackWhenTransactionInsertFails() {
            doThrow(new RuntimeException("Failed to save transaction"))
                    .when(transactionRepository).save(any(Transaction.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Failed to save transaction");

            verify(cardRepository, times(1)).update(any(Card.class));
        }

        @Test
        @DisplayName("Should rollback when credit update fails")
        void shouldRollbackWhenCreditUpdateFails() {
            doThrow(new RuntimeException("Failed to update credit"))
                    .when(cardRepository).update(any(Card.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Failed to update credit");

            verify(transactionRepository, never()).save(any(Transaction.class));
        }

        @Test
        @DisplayName("Should process purchase successfully")
        void shouldProcessSuccessfulPurchase() {
            Transaction result = service.processPurchase(transaction);

            assertThat(result).isNotNull();
            assertThat(result.getStatus()).isEqualTo(TransactionStatus.PENDIENTE.name());
            assertThat(result.getId()).isNotNull();

            InOrder inOrder = inOrder(cardRepository, transactionRepository);
            inOrder.verify(cardRepository).findById(any(UUID.class));
            inOrder.verify(cardRepository).update(any(Card.class));
            inOrder.verify(transactionRepository).save(any(Transaction.class));
        }
    }
}
