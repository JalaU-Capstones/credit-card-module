package org.jala.university.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para la entidad Transaction.
 */
@DisplayName("Tests de Transaction")
class TransactionTest {

    private Transaction transaction;
    private static final Long CARD_ID = 1L;
    private static final String TRANSACTION_TYPE = "COMPRA";
    private static final BigDecimal AMOUNT = new BigDecimal("150.00");
    private static final String MERCHANT = "Supermercado XYZ";
    private static final String DESCRIPTION = "Compra de mercado semanal";
    private static final LocalDateTime DATE_TIME = LocalDateTime.now();
    private static final String STATUS = "APROBADA";

    @BeforeEach
    void setUp() {
        transaction = new Transaction(
                1L,
                CARD_ID,
                TRANSACTION_TYPE,
                AMOUNT,
                MERCHANT,
                DESCRIPTION,
                DATE_TIME,
                STATUS
        );
    }

    @Test
    @DisplayName("Debe crear una transacción válida")
    void shouldCreateValidTransaction() {
        assertNotNull(transaction);
        assertEquals(1L, transaction.getId());
        assertEquals(CARD_ID, transaction.getCardId());
        assertEquals(TRANSACTION_TYPE, transaction.getTransactionType());
        assertEquals(AMOUNT, transaction.getAmount());
        assertEquals(MERCHANT, transaction.getMerchant());
        assertEquals(DESCRIPTION, transaction.getDescription());
        assertEquals(DATE_TIME, transaction.getDateTime());
        assertEquals(STATUS, transaction.getStatus());
    }

    @Test
    @DisplayName("Debe rechazar monto nulo o negativo")
    void shouldRejectInvalidAmount() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, null, MERCHANT, DESCRIPTION, DATE_TIME, STATUS);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, BigDecimal.ZERO, MERCHANT, DESCRIPTION, DATE_TIME, STATUS);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, new BigDecimal("-10"), MERCHANT, DESCRIPTION, DATE_TIME, STATUS);
        });
    }

    @Test
    @DisplayName("Debe rechazar comercio vacío o que exceda 100 caracteres")
    void shouldRejectInvalidMerchant() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, null, DESCRIPTION, DATE_TIME, STATUS);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, "", DESCRIPTION, DATE_TIME, STATUS);
        });

        String longMerchant = "A".repeat(101);
        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, longMerchant, DESCRIPTION, DATE_TIME, STATUS);
        });
    }

    @Test
    @DisplayName("Debe rechazar descripción vacía o que exceda 200 caracteres")
    void shouldRejectInvalidDescription() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, MERCHANT, null, DATE_TIME, STATUS);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, MERCHANT, "", DATE_TIME, STATUS);
        });

        String longDescription = "A".repeat(201);
        assertThrows(IllegalArgumentException.class, () -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, MERCHANT, longDescription, DATE_TIME, STATUS);
        });
    }

    @Test
    @DisplayName("Debe identificar transacción aprobada correctamente")
    void shouldIdentifyApprovedTransaction() {
        assertTrue(transaction.isApproved());

        transaction.setStatus("RECHAZADA");
        assertFalse(transaction.isApproved());

        transaction.setStatus("PENDIENTE");
        assertFalse(transaction.isApproved());
    }

    @Test
    @DisplayName("Debe aceptar comercio con 100 caracteres exactos")
    void shouldAcceptMerchantWith100Characters() {
        String merchant100 = "A".repeat(100);
        assertDoesNotThrow(() -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, merchant100, DESCRIPTION, DATE_TIME, STATUS);
        });
    }

    @Test
    @DisplayName("Debe aceptar descripción con 200 caracteres exactos")
    void shouldAcceptDescriptionWith200Characters() {
        String description200 = "A".repeat(200);
        assertDoesNotThrow(() -> {
            new Transaction(1L, CARD_ID, TRANSACTION_TYPE, AMOUNT, MERCHANT, description200, DATE_TIME, STATUS);
        });
    }
}