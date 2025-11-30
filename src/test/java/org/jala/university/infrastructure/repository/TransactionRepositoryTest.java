package org.jala.university.infrastructure.repository;

import org.jala.university.domain.model.Transaction;
import org.jala.university.infrastructure.config.DatabaseConfig;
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

        // Crear tablas de prueba (deben coincidir con init_db.sql)
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS transacciones"); // Eliminar tabla hija primero
            stmt.execute("DROP TABLE IF EXISTS tarjetas_debito"); // Luego tabla padre

            stmt.execute(
                    "CREATE TABLE tarjetas_debito (" +
                            "id_tarjeta BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                            "user_id BIGINT NOT NULL, " +
                            "card_number VARCHAR(16) NOT NULL UNIQUE, " +
                            "masked_number VARCHAR(19) NOT NULL, " +
                            "card_holder_name VARCHAR(255) NOT NULL, " +
                            "expiration_date DATE NOT NULL, " +
                            "cvv VARCHAR(4) NOT NULL, " +
                            "available_balance DECIMAL(15,2) NOT NULL, " +
                            "currency VARCHAR(3) NOT NULL DEFAULT 'COP', " +
                            "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', " +
                            "created_at DATETIME NOT NULL, " +
                            "updated_at DATETIME NOT NULL)"
            );

            stmt.execute(
                    "CREATE TABLE transacciones (" +
                            "id_transaccion BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                            "id_tarjeta BIGINT NOT NULL, " +
                            "tipo_transaccion VARCHAR(50) NOT NULL, " +
                            "monto DECIMAL(15,2) NOT NULL, " +
                            "comercio VARCHAR(255) NOT NULL, " + // Corregido a VARCHAR(255)
                            "concepto VARCHAR(500), " + // Corregido a VARCHAR(500)
                            "fecha_hora DATETIME NOT NULL, " + // Corregido a DATETIME
                            "estado VARCHAR(50) NOT NULL, " +
                            "FOREIGN KEY (id_tarjeta) REFERENCES tarjetas_debito(id_tarjeta))"
            );
        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        // Limpiar datos antes de cada test
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM transacciones"); // Limpiar tabla hija primero
            stmt.execute("DELETE FROM tarjetas_debito"); // Luego tabla padre

            // Insertar una tarjeta de débito para satisfacer la FK
            stmt.execute(
                    "INSERT INTO tarjetas_debito (id_tarjeta, user_id, card_number, masked_number, card_holder_name, expiration_date, cvv, available_balance, currency, status, created_at, updated_at) VALUES " +
                            "(1, 1, '1111222233334444', '**** **** **** 4444', 'Test User', '2028-12-31', '123', 1000.00, 'COP', 'ACTIVE', NOW(), NOW())"
            );
        }
    }

    @AfterAll
    void tearDown() throws SQLException {
        // Limpiar y cerrar conexión
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS transacciones"); // Eliminar tabla hija primero
            stmt.execute("DROP TABLE IF EXISTS tarjetas_debito"); // Luego tabla padre
        }
        DatabaseConfig.closeConnection(connection);
    }

    @Test
    @DisplayName("CA5: Debe guardar transacción y generar ID automáticamente")
    void shouldSaveTransactionAndGenerateId() {
        // Arrange
        Transaction transaction = new Transaction(
                null,
                1L, // Usar el ID de la tarjeta de prueba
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
                1L, // Usar el ID de la tarjeta de prueba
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
        // No guardar tx3 directamente, ya que fallaría por FK.
        // Si se quiere probar con cardId=2, se debe insertar una tarjeta con id=2 primero.

        repository.save(tx1);
        repository.save(tx2);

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
        LocalDateTime now = LocalDateTime.now(); // Momento en que se crea el objeto Transaction en el test
        Transaction transaction = new Transaction(
                null,
                1L, // Usar el ID de la tarjeta de prueba
                "COMPRA",
                new BigDecimal("150.50"),
                "Supermercado XYZ",
                "Compra de mercado semanal",
                now, // Este valor no se usa en el INSERT del repositorio, se usa NOW() de la BD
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
        
        // Verificar que la fecha/hora no es nula y está cerca del momento de la prueba
        assertNotNull(saved.getDateTime());
        // Opcional: Verificar que está dentro de un rango de tiempo razonable (ej. 5 segundos)
        // assertTrue(saved.getDateTime().isAfter(now.minusSeconds(5)) && saved.getDateTime().isBefore(now.plusSeconds(5)));
    }
}