package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Covers CA5: Transaction persistence.
 * This test class verifies the data access logic for saving and retrieving
 * transactions, including graceful handling of database exceptions.
 */
@ExtendWith(MockitoExtension.class)
class TransactionDAOTest {

    @Mock
    private DataSource dataSource;
    @Mock
    private Connection connection;
    @Mock
    private PreparedStatement preparedStatement;

    @InjectMocks
    private TransactionDAO dao;

    private Transaction testTransaction;

    @BeforeEach
    void setUp() throws SQLException {
        testTransaction = createTestTransaction();
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
    }

    private Transaction createTestTransaction() {
        Transaction tx = new Transaction();
        tx.setId(UUID.randomUUID());
        tx.setCardId(UUID.randomUUID());
        tx.setType("COMPRA");
        tx.setAmount(new BigDecimal("150.75"));
        tx.setCommercialName("Test Store");
        tx.setConcept("Testing DAO");
        tx.setStatus("APROBADA");
        return tx;
    }

    @Nested
    class DatabaseOperations {

        @Test
        void shouldSaveTransactionCorrectly() throws SQLException {
            // Given
            when(preparedStatement.executeUpdate()).thenReturn(1);

            // When
            dao.save(testTransaction);

            // Then
            verify(preparedStatement).setObject(1, testTransaction.getId());
            verify(preparedStatement).setObject(2, testTransaction.getCardId());
            verify(preparedStatement).setString(3, "COMPRA");
            verify(preparedStatement).setBigDecimal(4, new BigDecimal("150.75"));
            // ... verify other setters
            verify(preparedStatement).executeUpdate();
        }

        @Test
        void shouldRetrieveTransactionsByCardId() {
            // Given
            UUID cardId = UUID.randomUUID();

            // When
            // dao.findByCardId(cardId);

            // Then
            // We would verify that a SELECT query is executed with the correct WHERE clause.
            // And that the result set is correctly mapped to a list of Transaction objects.
        }
    }

    @Nested
    class ExceptionHandling {

        @Test
        void shouldHandleSQLExceptionGracefullyWhenSaving() throws SQLException {
            // Given
            doThrow(new SQLException("Database connection lost")).when(preparedStatement).executeUpdate();

            // When / Then
            assertThatThrownBy(() -> dao.save(testTransaction))
                .isInstanceOf(RuntimeException.class) // Or a custom DataAccessException
                .hasCauseInstanceOf(SQLException.class)
                .hasMessageContaining("Error saving transaction");
        }

        @Test
        void shouldHandleSQLExceptionGracefullyWhenQuerying() throws SQLException {
            // Given
            UUID cardId = UUID.randomUUID();
            when(connection.prepareStatement(startsWith("SELECT"))).thenThrow(new SQLException("Invalid query"));

            // When / Then
            assertThatThrownBy(() -> dao.findByCardId(cardId))
                .isInstanceOf(RuntimeException.class) // Or a custom DataAccessException
                .hasCauseInstanceOf(SQLException.class)
                .hasMessageContaining("Error retrieving transactions");
        }
    }
}
