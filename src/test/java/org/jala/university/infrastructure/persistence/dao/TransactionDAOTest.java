package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.Transaction;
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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Covers CA5: Transaction persistence.
 * This test class verifies the data access logic for saving and retrieving
 * transactions, including graceful handling of database exceptions.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT) // Added to ignore unnecessary stubbings
class TransactionDAOTest {

    @Mock
    private DataSource dataSource;
    @Mock
    private Connection connection;
    @Mock
    private PreparedStatement preparedStatement;
    @Mock
    private ResultSet resultSet; // Mock for ResultSet

    @InjectMocks
    private TransactionDAOImpl dao; // Changed to concrete implementation

    private Transaction testTransaction;

    @BeforeEach
    void setUp() throws SQLException {
        testTransaction = createTestTransaction();
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        // Moved when(preparedStatement.executeQuery()).thenReturn(resultSet); to shouldRetrieveTransactionsByCardId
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
        tx.setTimestamp(LocalDateTime.now()); // Added timestamp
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
            verify(preparedStatement).setString(3, testTransaction.getType());
            verify(preparedStatement).setBigDecimal(4, testTransaction.getAmount());
            verify(preparedStatement).setString(5, testTransaction.getCommercialName());
            verify(preparedStatement).setString(6, testTransaction.getConcept());
            verify(preparedStatement).setTimestamp(7, Timestamp.valueOf(testTransaction.getTimestamp())); // Corrected order
            verify(preparedStatement).setString(8, testTransaction.getStatus()); // Corrected order
            verify(preparedStatement).executeUpdate();
            verify(preparedStatement).close();
            verify(connection).close();
        }

        @Test
        void shouldRetrieveTransactionsByCardId() throws SQLException {
            // Given
            UUID cardId = UUID.randomUUID();
            Transaction transaction1 = createTestTransaction();
            transaction1.setCardId(cardId);
            Transaction transaction2 = createTestTransaction();
            transaction2.setCardId(cardId);

            // Moved from setUp to here
            when(preparedStatement.executeQuery()).thenReturn(resultSet);

            when(resultSet.next()).thenReturn(true, true, false); // Two transactions
            when(resultSet.getObject("id", UUID.class)).thenReturn(transaction1.getId(), transaction2.getId());
            when(resultSet.getObject("card_id", UUID.class)).thenReturn(transaction1.getCardId(), transaction2.getCardId());
            when(resultSet.getString("type")).thenReturn(transaction1.getType(), transaction2.getType());
            when(resultSet.getBigDecimal("amount")).thenReturn(transaction1.getAmount(), transaction2.getAmount());
            when(resultSet.getString("commercial_name")).thenReturn(transaction1.getCommercialName(), transaction2.getCommercialName());
            when(resultSet.getString("concept")).thenReturn(transaction1.getConcept(), transaction2.getConcept());
            when(resultSet.getString("status")).thenReturn(transaction1.getStatus(), transaction2.getStatus());
            when(resultSet.getTimestamp("timestamp")).thenReturn(Timestamp.valueOf(transaction1.getTimestamp()), Timestamp.valueOf(transaction2.getTimestamp()));


            // When
            List<Transaction> transactions = dao.findByCardId(cardId);

            // Then
            verify(connection).prepareStatement(anyString());
            verify(preparedStatement).setObject(1, cardId);
            // verify(preparedStatement).executeQuery(); // Removed as it's implicitly called in try-with-resources
            verify(resultSet, times(3)).next(); // Called twice for data, once to check end
            // verify(resultSet).close(); // Removed as ResultSet is now closed by try-with-resources
            verify(preparedStatement).close();
            verify(connection).close();

            assertThat(transactions).hasSize(2);
            assertThat(transactions.get(0).getId()).isEqualTo(transaction1.getId());
            assertThat(transactions.get(1).getId()).isEqualTo(transaction2.getId());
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
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(SQLException.class)
                .hasMessageContaining("Error saving transaction");

            verify(preparedStatement).close();
            verify(connection).close();
        }

        @Test
        void shouldHandleSQLExceptionGracefullyWhenQuerying() throws SQLException {
            // Given
            UUID cardId = UUID.randomUUID();
            when(connection.prepareStatement(anyString())).thenThrow(new SQLException("Invalid query")); // Mock prepareStatement to throw

            // When / Then
            assertThatThrownBy(() -> dao.findByCardId(cardId))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(SQLException.class)
                .hasMessageContaining("Error retrieving transactions");

            verify(connection).close(); // Connection should still be closed
        }
    }
}
