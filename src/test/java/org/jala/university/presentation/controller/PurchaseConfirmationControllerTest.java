package org.jala.university.presentation.controller;

import org.jala.university.application.service.CreditCardService;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.valueobject.PurchaseSummary;
import org.jala.university.presentation.AlertService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito; // Import Mockito for manual mocking
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when; // Import when

// Removed @ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Keep this for now, might be removed later if manual mocking works
class PurchaseConfirmationControllerTest {

    // Manually instantiate mocks
    private CreditCardService creditCardService = Mockito.mock(CreditCardService.class);
    private AlertService alertService = Mockito.mock(AlertService.class);

    private PurchaseConfirmationController controller;

    private PurchaseSummary summary;
    private Transaction testTransaction;

    @BeforeEach
    void setUp() {
        // Manually instantiate the controller, passing the mocked dependencies
        controller = new PurchaseConfirmationController(creditCardService, alertService);

        summary = createTestSummary();
        testTransaction = createTestTransaction();
        controller.setPurchaseSummary(summary);
        controller.setTransaction(testTransaction); // Set the transaction in the controller
        // Add an assertion to confirm transaction is set immediately after setUp
        assertThat(controller.getTransaction()).isNotNull();
    }

    private PurchaseSummary createTestSummary() {
        return new PurchaseSummary(
            "**** **** **** 1234",
            new BigDecimal("100.50"),
            "Test Store",
            "Test Purchase",
            new BigDecimal("1000.00"),
            new BigDecimal("899.50")
        );
    }

    private Transaction createTestTransaction() {
        Transaction tx = new Transaction();
        tx.setId(UUID.randomUUID());
        tx.setCardId(UUID.randomUUID());
        tx.setType("COMPRA");
        tx.setAmount(new BigDecimal("100.50"));
        tx.setCommercialName("Test Store");
        tx.setConcept("Test Purchase");
        tx.setStatus("PENDING");
        tx.setTimestamp(LocalDateTime.now());
        return tx;
    }

    @Nested
    class DisplayAndAction {

        @Test
        @Disabled("Requires JavaFX UI initialization for FXML components")
        void shouldDisplayCorrectSummaryData() {
            controller.initialize();
        }

        @Test
        void shouldCallServiceToProcessTransactionWhenUserConfirms() {
            // Add an assertion to confirm transaction is set before calling handleConfirmPurchase
            assertThat(controller.getTransaction()).isNotNull();

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            // CORRECTO para métodos que retornan valor:
            when(creditCardService.processPurchase(transactionCaptor.capture())).thenReturn(testTransaction);

            controller.handleConfirmPurchase();

            verify(creditCardService).processPurchase(eq(testTransaction));
            assertThat(transactionCaptor.getValue()).isEqualTo(testTransaction);
            verify(alertService).showSuccess(eq("Compra Aprobada"), eq("La transacción se ha realizado con éxito."));
        }

        @Test
        void shouldReturnToFormWhenUserCancels() {
            controller.handleCancel();
            verify(creditCardService, never()).processPurchase(any(Transaction.class));
            verify(alertService, never()).showError(any(), any());
            verify(alertService, never()).showSuccess(any(), any());
        }
    }

    @Nested
    class TransactionProcessingFeedback {

        @Test
        void shouldShowSuccessAlertWhenTransactionApproved() {
            // Add an assertion to confirm transaction is set before calling handleConfirmPurchase
            assertThat(controller.getTransaction()).isNotNull();

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            // CORRECTO para métodos que retornan valor:
            when(creditCardService.processPurchase(transactionCaptor.capture())).thenReturn(testTransaction);

            controller.handleConfirmPurchase();

            verify(creditCardService).processPurchase(eq(testTransaction));
            assertThat(transactionCaptor.getValue()).isEqualTo(testTransaction);
            verify(alertService).showSuccess(eq("Compra Aprobada"), eq("La transacción se ha realizado con éxito."));
        }

        @Test
        void shouldShowErrorAlertAndNotModifyCreditWhenProcessingFails() {
            // Add an assertion to confirm transaction is set before calling handleConfirmPurchase
            assertThat(controller.getTransaction()).isNotNull();

            ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);
            doThrow(new RuntimeException("Service failure")).when(creditCardService).processPurchase(transactionCaptor.capture());

            controller.handleConfirmPurchase();

            verify(creditCardService).processPurchase(eq(testTransaction));
            assertThat(transactionCaptor.getValue()).isEqualTo(testTransaction);
            verify(alertService).showError(eq("Error en la Compra"), eq("Error al procesar la compra: Service failure"));
        }
    }
}
