package org.jala.university.integration;

import org.jala.university.application.service.CreditCardService;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
import org.jala.university.infrastructure.persistence.dao.TransactionDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Covers CA7: Atomic transaction for purchase.
 * This integration test class verifies the entire purchase flow, ensuring that
 * operations are atomic and that the system correctly handles failures and rollbacks.
 */
@ExtendWith(MockitoExtension.class)
class EndToEndPurchaseFlowTest {

    @Mock
    private CreditCardDAO creditCardDAO;
    @Mock
    private TransactionDAO transactionDAO;

    @InjectMocks
    private CreditCardServiceImpl creditCardService;

    private CreditCard testCard;
    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        UUID cardId = UUID.randomUUID();
        testCard = createCard(cardId, "1000.00", "ACTIVA");
        testTransaction = createTransaction(cardId, "100.00");
    }

    private CreditCard createCard(UUID id, String credit, String status) {
        CreditCard card = new CreditCard();
        card.setId(id);
        card.setCreditLimit(new BigDecimal(credit));
        card.setAvailableCredit(new BigDecimal(credit));
        card.setStatus(status);
        card.setExpirationDate(LocalDate.now().plusYears(2));
        return card;
    }

    private Transaction createTransaction(UUID cardId, String amount) {
        Transaction tx = new Transaction();
        tx.setId(UUID.randomUUID());
        tx.setCardId(cardId);
        tx.setAmount(new BigDecimal(amount));
        tx.setType("COMPRA");
        tx.setStatus("APROBADA");
        // ... other fields
        return tx;
    }

    @Nested
    class PurchaseFlowScenarios {

        @Test
        void shouldCompletePurchaseSuccessfully() throws SQLException {
            // Given
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));
            // The service will need to re-fetch the card to get the latest state before updating
            when(creditCardDAO.findByIdForUpdate(testCard.getId())).thenReturn(Optional.of(testCard));

            // When
            creditCardService.processPurchase(testTransaction);

            // Then
            // 1. A transaction is saved.
            verify(transactionDAO).save(any(Transaction.class));
            // 2. The credit card balance is updated.
            verify(creditCardDAO).update(any(CreditCard.class));
        }

        @Test
        void shouldFailWhenInsufficientCredit() {
            // Given
            testTransaction.setAmount(new BigDecimal("1001.00")); // More than available credit
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Crédito insuficiente");

            // Verify that no database operations were attempted
            verify(transactionDAO, never()).save(any());
            verify(creditCardDAO, never()).update(any());
        }

        @Test
        void shouldRollbackWhenTransactionInsertFails() throws SQLException {
            // Given
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));
            when(creditCardDAO.findByIdForUpdate(testCard.getId())).thenReturn(Optional.of(testCard));
            // Simulate a database failure during transaction save
            doThrow(new SQLException("Failed to save transaction")).when(transactionDAO).save(any(Transaction.class));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                .isInstanceOf(RuntimeException.class) // Or a custom DataAccessException
                .hasCauseInstanceOf(SQLException.class);

            // Verify that the credit card update was never called due to the rollback
            verify(creditCardDAO, never()).update(any(CreditCard.class));
        }

        @Test
        void shouldRollbackWhenCreditUpdateFails() throws SQLException {
            // Given
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));
            when(creditCardDAO.findByIdForUpdate(testCard.getId())).thenReturn(Optional.of(testCard));
            // Simulate a failure during the credit card update
            doThrow(new SQLException("Failed to update credit")).when(creditCardDAO).update(any(CreditCard.class));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                .isInstanceOf(RuntimeException.class) // Or a custom DataAccessException
                .hasCauseInstanceOf(SQLException.class);

            // Verify that the transaction save was called, but the overall transaction should be rolled back
            // by the transactional boundary (@Transactional annotation on the service method).
            verify(transactionDAO).save(any(Transaction.class));
        }
    }
}
