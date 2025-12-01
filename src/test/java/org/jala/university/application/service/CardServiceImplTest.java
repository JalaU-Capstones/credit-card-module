package org.jala.university.application.service;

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

class CardServiceImplTest {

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

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new CardServiceImpl(cardRepository, transactionRepository, 
                                      creditCardApplicationService, notificationService, userService); // Updated constructor

        card = new Card();
        transaction = new Transaction();
    }

    @Nested
    @DisplayName("Purchase Processing")
    class PurchaseProcessing {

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
            transaction.setStatus(TransactionStatus.PENDIENTE.name());

            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));
        }

        @Test
        @DisplayName("Should rollback when card update fails")
        void shouldRollbackWhenCreditCardUpdateFails() {
            doThrow(new RuntimeException("DB error"))
                    .when(cardRepository).update(any(Card.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("DB error");
        }

        @Test
        @DisplayName("Should rollback when transaction save fails")
        void shouldRollbackWhenTransactionSaveFails() {
            doThrow(new RuntimeException("DB error"))
                    .when(transactionRepository).save(any(Transaction.class));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("DB error");
        }

        @Test
        @DisplayName("Should process successful purchase")
        void shouldProcessSuccessfulPurchase() {
            when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

            Transaction result = service.processPurchase(transaction);

            assertThat(result).isNotNull();
            verify(cardRepository).update(any(Card.class));
            verify(transactionRepository).save(any(Transaction.class));
        }
    }

    @Nested
    @DisplayName("Credit and Status Validation")
    class CreditAndStatusValidation {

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
            transaction.setTimestamp(LocalDateTime.now());
        }

        @Test
        @DisplayName("Should reject purchase when card is blocked")
        void shouldRejectPurchaseWhenCardIsBlocked() {
            card.setStatus(CardStatus.BLOCKED);
            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Card is not active");
        }

        @Test
        @DisplayName("Should reject purchase with insufficient credit")
        void shouldRejectPurchaseWithInsufficientCredit() {
            card.setAvailableCredit(new BigDecimal("50.00"));
            transaction.setAmount(new BigDecimal("100.00"));

            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Insufficient credit");
        }

        @Test
        @DisplayName("Should reject when card not found")
        void shouldRejectPurchaseWhenCardNotFound() {
            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Card not found");
        }
        
        @Test
        @DisplayName("Should reject purchase with debit card")
        void shouldRejectPurchaseWithDebitCard() {
            card.setCardType(CardType.DEBIT);
            when(cardRepository.findById(any(UUID.class)))
                    .thenReturn(Optional.of(card));

            assertThatThrownBy(() -> service.processPurchase(transaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Only credit cards are allowed");
        }
    }
}
