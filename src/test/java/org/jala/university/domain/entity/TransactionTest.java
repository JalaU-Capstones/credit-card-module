package org.jala.university.domain.entity;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Covers basic entity integrity for Transaction.
 * This test class validates the construction and equality contract of the
 * Transaction entity.
 */
class TransactionTest {

    private Transaction createTransaction(UUID id, BigDecimal amount) {
        Transaction tx = new Transaction();
        tx.setId(id);
        tx.setCardId(UUID.randomUUID());
        tx.setAmount(amount);
        tx.setType("COMPRA");
        tx.setCommercialName("A Store");
        tx.setConcept("A Concept");
        tx.setTimestamp(LocalDateTime.now());
        tx.setStatus("APROBADA");
        return tx;
    }

    @Nested
    class CreationAndState {

        @Test
        void shouldCreateTransactionWithAllRequiredFields() {
            // Given
            UUID id = UUID.randomUUID();
            BigDecimal amount = new BigDecimal("99.99");

            // When
            Transaction tx = createTransaction(id, amount);

            // Then
            assertThat(tx.getId()).isEqualTo(id);
            assertThat(tx.getAmount()).isEqualByComparingTo("99.99");
            assertThat(tx.getType()).isEqualTo("COMPRA");
            assertThat(tx.getStatus()).isEqualTo("APROBADA");
            assertThat(tx.getTimestamp()).isNotNull();
        }
    }

    @Nested
    class EqualityContract {

        @Test
        void shouldHaveCorrectEqualsAndHashCode() {
            // Given
            UUID id1 = UUID.randomUUID();
            Transaction tx1 = createTransaction(id1, new BigDecimal("100.00"));
            Transaction tx2 = createTransaction(id1, new BigDecimal("100.00")); // Same ID
            Transaction tx3 = createTransaction(UUID.randomUUID(), new BigDecimal("100.00")); // Different ID

            // When / Then
            assertThat(tx1).isEqualTo(tx2)
                           .hasSameHashCodeAs(tx2);
            assertThat(tx1).isNotEqualTo(tx3);
            assertThat(tx1.hashCode()).isNotEqualTo(tx3.hashCode());
            assertThat(tx1).isNotEqualTo(null);
            assertThat(tx1).isNotEqualTo(new Object());
        }
    }
}
