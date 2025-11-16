package org.jala.university.integration;

import org.jala.university.application.service.CreditCardException;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.application.service.InsufficientCreditException;
import org.jala.university.application.exception.PurchaseProcessingException; // Import the new exception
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
import org.mockito.junit.jupiter.MockitoSettings; // Import for MockitoSettings
import org.mockito.quality.Strictness; // Import for Strictness

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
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
@MockitoSettings(strictness = Strictness.LENIENT) // Added to ignore unnecessary stubbings
class EndToEndPurchaseFlowTest {

    @Mock
    private CreditCardDAO creditCardDAO;
    @Mock
    private TransactionDAO transactionDAO;
    @Mock
    private DataSource dataSource; // Added DataSource mock
    @Mock
    private Connection mockConnection; // Added mock for Connection

    @InjectMocks
    private CreditCardServiceImpl creditCardService;

    private CreditCard testCard;
    private Transaction testTransaction;

    @BeforeEach
    void setUp() throws SQLException { // Added SQLException to method signature
        UUID cardId = UUID.randomUUID();
        testCard = createCard(cardId, "1000.00", "ACTIVA");
        testTransaction = createTransaction(cardId, "100.00");

        // Mock DataSource and Connection behavior for transactional methods
        when(dataSource.getConnection()).thenReturn(mockConnection);
        // Corrected lines: Use doAnswer to handle SQLException for all Connection methods
        doAnswer(invocation -> null).when(mockConnection).setAutoCommit(anyBoolean());
        doAnswer(invocation -> null).when(mockConnection).commit();
        doAnswer(invocation -> null).when(mockConnection).rollback();
        doAnswer(invocation -> null).when(mockConnection).close();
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
        tx.setTimestamp(LocalDate.now().atStartOfDay()); // Added timestamp
        return tx;
    }

    @Nested
    class PurchaseFlowScenarios {

        @Test
        void shouldCompletePurchaseSuccessfully() throws SQLException { // Removed throws SQLException
            // Given
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));
            // No need for findByIdForUpdate if the service modifies the object directly
            doNothing().when(creditCardDAO).update(any(CreditCard.class));
            doNothing().when(transactionDAO).save(any(Transaction.class));

            // When
            creditCardService.processPurchase(testTransaction);

            // Then
            verify(transactionDAO, times(1)).save(any(Transaction.class));
            verify(creditCardDAO, times(1)).update(any(CreditCard.class));
            verify(mockConnection, times(1)).commit();
            verify(mockConnection, never()).rollback();
        }

        @Test
        void shouldFailWhenInsufficientCredit() throws SQLException {
            // Given
            testTransaction.setAmount(new BigDecimal("1001.00")); // More than available credit
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                    .isInstanceOf(PurchaseProcessingException.class) // Changed expected exception
                    .hasCauseInstanceOf(InsufficientCreditException.class) // Verify the cause
                    .hasMessageContaining("Error de validación o negocio durante la compra.");

            // Verify that no database operations were attempted and rollback was not called
            verify(transactionDAO, never()).save(any());
            verify(creditCardDAO, never()).update(any());
            verify(mockConnection, never()).commit();
            verify(mockConnection, never()).rollback(); // No transaction started if validation fails early
        }

        @Test
        void shouldRollbackWhenTransactionInsertFails() throws SQLException {
            // Given
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));
            // Simulate a database failure during transaction save
            // The service catches SQLException and rethrows as RuntimeException, so mock that.
            doThrow(new RuntimeException("Failed to save transaction")).when(transactionDAO).save(any(Transaction.class));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                    .isInstanceOf(PurchaseProcessingException.class)
                    .hasCauseInstanceOf(RuntimeException.class) // Verify the cause
                    .hasMessageContaining("Error al procesar la compra."); // Adjusted message

            // Verify that the credit card update was called, but the overall transaction should be rolled back
            verify(creditCardDAO, times(1)).update(any(CreditCard.class)); // Update happens before save
            verify(transactionDAO, times(1)).save(any(Transaction.class));
            verify(mockConnection, times(1)).rollback();
            verify(mockConnection, never()).commit();
        }

        @Test
        void shouldRollbackWhenCreditUpdateFails() throws SQLException {
            // Given
            when(creditCardDAO.findById(testCard.getId())).thenReturn(Optional.of(testCard));
            // Simulate a failure during the credit card update
            // The service catches SQLException and rethrows as RuntimeException, so mock that.
            doThrow(new RuntimeException("Failed to update credit")).when(creditCardDAO).update(any(CreditCard.class));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                    .isInstanceOf(PurchaseProcessingException.class)
                    .hasCauseInstanceOf(RuntimeException.class) // Verify the cause
                    .hasMessageContaining("Error al procesar la compra."); // Adjusted message

            // Verify that the transaction save was never called, and rollback occurred
            verify(creditCardDAO, times(1)).update(any(CreditCard.class));
            verify(transactionDAO, never()).save(any(Transaction.class));
            verify(mockConnection, times(1)).rollback();
            verify(mockConnection, never()).commit();
        }

        @Test
        void shouldThrowCreditCardExceptionWhenCardNotFound() throws SQLException { // Added throws SQLException
            // Given
            UUID nonExistentCardId = UUID.randomUUID();
            Transaction transactionForNonExistentCard = createTransaction(nonExistentCardId, "100.00");
            when(creditCardDAO.findById(nonExistentCardId)).thenReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(transactionForNonExistentCard))
                    .isInstanceOf(PurchaseProcessingException.class) // Service rethrows as PurchaseProcessingException
                    .hasMessageContaining("Card not found for purchase processing."); // Message from the service
            // No need to check cause here as the message is direct from the service

            verify(transactionDAO, never()).save(any());
            verify(creditCardDAO, never()).update(any());
            verify(mockConnection, never()).commit();
            verify(mockConnection, never()).rollback();
        }
    }
}
