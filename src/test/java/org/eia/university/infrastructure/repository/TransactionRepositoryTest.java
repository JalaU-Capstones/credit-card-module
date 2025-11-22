package org.eia.university.infrastructure.repository;

import org.eia.university.domain.model.Transaction;
import org.eia.university.infrastructure.config.DatabaseConfig;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para TransactionRepository.
 */
@DisplayName("Tests de TransactionRepository")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TransactionRepositoryTest {

    private Connection connection;
    private TransactionRepository repository;

    @BeforeAll
    void setUpDatabase() throws SQLException {
        connection = DatabaseConfig.getConnection();
        repository = new TransactionRepository(connection);

        // Crear tabla de prueba
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS transacciones (" +
                            "id_transaccion BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                            "id_tarjeta BIGINT NOT NULL, " +
                            "tipo_transaccion VARCHAR(50) NOT NULL, " +
                            "monto DECIMAL(15,2) NOT NULL, " +
                            "comercio VARCHAR(100) NOT NULL, " +
                            "concepto VARCHAR(200) NOT NULL, " +
                            "fecha_hora TIMESTAMP NOT NULL, " +
                            "estado VARCHAR(20) NOT NULL)"
            );
        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        // Limpiar datos antes de cada test
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM transacciones");
        }
    }

    @AfterAll
    void tearDown() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS transacciones");
        }
        DatabaseConfig.closeConnection(connection);
    }

    @Test
    @DisplayName("CA5: Debe guardar transacción y generar ID automáticamente")
    void shouldSaveTransactionAndGenerateId() {
        // Arrange
        Transaction transaction = new Transaction(
                null,
                1L,
                "COMPRA",
                new BigDecimal("150.00"),
                "Supermercado XYZ",
                "Compra de mercado",
                LocalDateTime.now(),
                "APROBADA"
        );

        // Act
        Long generatedId = repository.save(transaction);

        // Assert - CA5: Debe generar ID único
        assertNotNull(generatedId);
        assertTrue(generatedId > 0);
    }

    @Test
    @DisplayName("Debe recuperar transacción guardada por ID")
    void shouldRetrieveSavedTransaction() {
        // Arrange
        Transaction transaction = new Transaction(
                null,
                1L,
                "COMPRA",
                new BigDecimal("150.00"),
                "Supermercado XYZ",
                "Compra de mercado",
                LocalDateTime.now(),
                "APROBADA"
        );
        Long savedId = repository.save(transaction);

        // Act
        Optional<Transaction> retrieved = repository.findById(savedId);

        // Assert
        assertTrue(retrieved.isPresent());
        assertEquals("COMPRA", retrieved.get().getTransactionType());
        assertEquals(0, new BigDecimal("150.00").compareTo(retrieved.get().getAmount()));
        assertEquals("APROBADA", retrieved.get().getStatus());
    }

    @Test
    @DisplayName("Debe obtener todas las transacciones de una tarjeta")
    void shouldFindAllTransactionsByCardId() {
        // Arrange - Crear múltiples transacciones
        Transaction tx1 = new Transaction(null, 1L, "COMPRA", new BigDecimal("100"),
                "Comercio A", "Desc A", LocalDateTime.now(), "APROBADA");
        Transaction tx2 = new Transaction(null, 1L, "COMPRA", new BigDecimal("200"),
                "Comercio B", "Desc B", LocalDateTime.now(), "APROBADA");
        Transaction tx3 = new Transaction(null, 2L, "COMPRA", new BigDecimal("300"),
                "Comercio C", "Desc C", LocalDateTime.now(), "APROBADA");

        repository.save(tx1);
        repository.save(tx2);
        repository.save(tx3);

        // Act
        List<Transaction> transactions = repository.findByCardId(1L);

        // Assert
        assertEquals(2, transactions.size());
        assertTrue(transactions.stream().allMatch(tx -> tx.getCardId().equals(1L)));
    }

    @Test
    @DisplayName("Debe retornar lista vacía si no hay transacciones para la tarjeta")
    void shouldReturnEmptyListWhenNoTransactionsForCard() {
        // Act
        List<Transaction> transactions = repository.findByCardId(999L);

        // Assert
        assertTrue(transactions.isEmpty());
    }

    @Test
    @DisplayName("Debe retornar Optional vacío si la transacción no existe")
    void shouldReturnEmptyOptionalWhenTransactionNotFound() {
        // Act
        Optional<Transaction> transaction = repository.findById(999L);

        // Assert
        assertFalse(transaction.isPresent());
    }

    @Test
    @DisplayName("CA5: Debe guardar correctamente todos los campos de la transacción")
    void shouldSaveAllTransactionFieldsCorrectly() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Transaction transaction = new Transaction(
                null,
                1L,
                "COMPRA",
                new BigDecimal("150.50"),
                "Supermercado XYZ",
                "Compra de mercado semanal",
                now,
                "APROBADA"
        );

        // Act
        Long savedId = repository.save(transaction);
        Optional<Transaction> retrieved = repository.findById(savedId);

        // Assert
        assertTrue(retrieved.isPresent());
        Transaction saved = retrieved.get();

        assertEquals(1L, saved.getCardId());
        assertEquals("COMPRA", saved.getTransactionType());
        assertEquals(0, new BigDecimal("150.50").compareTo(saved.getAmount()));
        assertEquals("Supermercado XYZ", saved.getMerchant());
        assertEquals("Compra de mercado semanal", saved.getDescription());
        assertEquals("APROBADA", saved.getStatus());
        assertNotNull(saved.getDateTime());
    }
}