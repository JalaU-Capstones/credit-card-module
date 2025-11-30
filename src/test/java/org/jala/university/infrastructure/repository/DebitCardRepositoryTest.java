package org.jala.university.infrastructure.repository;

import org.jala.university.domain.model.CardStatus;
import org.jala.university.domain.model.DebitCard;
import org.jala.university.infrastructure.config.DatabaseConfig;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests de integración para DebitCardRepository.
 * Requiere una base de datos de prueba configurada.
 *
 * NOTA: Estos son tests de integración, no unitarios.
 * Requieren una BD real o H2 en memoria para funcionar.
 */
@DisplayName("Tests de DebitCardRepository")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DebitCardRepositoryTest {

    private Connection connection;
    private DebitCardRepository repository;

    @BeforeAll
    void setUpDatabase() throws SQLException {
        // Obtener conexión
        connection = DatabaseConfig.getConnection();
        repository = new DebitCardRepository(connection);

        // Crear tabla de prueba (debe coincidir con init_db.sql)
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS transacciones"); // Eliminar primero la tabla hija si existe
            stmt.execute("DROP TABLE IF EXISTS tarjetas_debito"); // Luego la tabla padre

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
            // Crear tabla de transacciones para que la FK no falle en tearDown
            stmt.execute(
                    "CREATE TABLE transacciones (" +
                            "id_transaccion BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                            "id_tarjeta BIGINT NOT NULL, " +
                            "tipo_transaccion VARCHAR(50) NOT NULL, " +
                            "monto DECIMAL(15,2) NOT NULL, " +
                            "comercio VARCHAR(255) NOT NULL, " +
                            "concepto VARCHAR(500), " +
                            "fecha_hora DATETIME NOT NULL, " +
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
    @DisplayName("CA1: Debe obtener solo tarjetas activas del usuario")
    void shouldFindOnlyActiveCardsByUserId() {
        // Arrange - Crear tarjetas de prueba
        // Usando el constructor completo para asegurar que todos los campos se manejen
        DebitCard activeCard1 = new DebitCard(null, "1111222233334444", "**** **** **** 4444", "Juan Perez", "123", 1L,
                new BigDecimal("1000"), "COP", CardStatus.ACTIVE, LocalDate.now().plusYears(5), LocalDateTime.now(), LocalDateTime.now());
        DebitCard activeCard2 = new DebitCard(null, "2222333344445555", "**** **** **** 5555", "Juan Perez", "456", 1L,
                new BigDecimal("2000"), "COP", CardStatus.ACTIVE, LocalDate.now().plusYears(5), LocalDateTime.now(), LocalDateTime.now());
        DebitCard blockedCard = new DebitCard(null, "3333444455556666", "**** **** **** 6666", "Juan Perez", "789", 1L,
                new BigDecimal("3000"), "COP", CardStatus.BLOCKED, LocalDate.now().plusYears(5), LocalDateTime.now(), LocalDateTime.now());

        repository.save(activeCard1);
        repository.save(activeCard2);
        repository.save(blockedCard);

        // Act
        List<DebitCard> activeCards = repository.findActiveCardsByUserId(1L);

        // Assert - CA1: Solo debe retornar las 2 tarjetas activas
        assertEquals(2, activeCards.size());
        assertTrue(activeCards.stream().allMatch(card -> card.getStatus() == CardStatus.ACTIVE));
        assertTrue(activeCards.stream().allMatch(card -> card.getUserId().equals(1L)));
    }

    @Test
    @DisplayName("Debe retornar lista vacía si no hay tarjetas activas")
    void shouldReturnEmptyListWhenNoActiveCards() {
        // Arrange - Crear solo tarjeta bloqueada
        DebitCard blockedCard = new DebitCard(null, "1111222233334444", "**** **** **** 4444", "Juan Perez", "123", 1L,
                new BigDecimal("1000"), "COP", CardStatus.BLOCKED, LocalDate.now().plusYears(5), LocalDateTime.now(), LocalDateTime.now());
        repository.save(blockedCard);

        // Act
        List<DebitCard> activeCards = repository.findActiveCardsByUserId(1L);

        // Assert
        assertTrue(activeCards.isEmpty());
    }

    @Test
    @DisplayName("Debe guardar y recuperar una tarjeta correctamente")
    void shouldSaveAndRetrieveCard() {
        // Arrange
        DebitCard card = new DebitCard(null, "1111222233334444", "**** **** **** 4444", "Juan Perez", "123", 1L,
                new BigDecimal("1000.50"), "COP", CardStatus.ACTIVE, LocalDate.now().plusYears(5), LocalDateTime.now(), LocalDateTime.now());

        // Act
        DebitCard savedCard = repository.save(card); // savedCard ahora viene de la BD

        // Assert
        assertNotNull(savedCard.getId());

        Optional<DebitCard> retrieved = repository.findById(savedCard.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(card.getNumber(), retrieved.get().getNumber());
        assertEquals(card.getMaskedNumber(), retrieved.get().getMaskedNumber());
        assertEquals(card.getCardHolderName(), retrieved.get().getCardHolderName());
        assertEquals(card.getCvv(), retrieved.get().getCvv());
        assertEquals(0, card.getAvailableBalance().compareTo(retrieved.get().getAvailableBalance()));
        assertEquals(card.getStatus(), retrieved.get().getStatus());
        assertEquals(card.getExpirationDate(), retrieved.get().getExpirationDate());
        
        // Solo verificar que no son nulos y que updatedAt es igual o posterior a createdAt
        assertNotNull(retrieved.get().getCreatedAt());
        assertNotNull(retrieved.get().getUpdatedAt());
        assertTrue(retrieved.get().getUpdatedAt().isEqual(retrieved.get().getCreatedAt()) || retrieved.get().getUpdatedAt().isAfter(retrieved.get().getCreatedAt()));
    }

    @Test
    @DisplayName("CA5: Debe actualizar el saldo correctamente")
    void shouldUpdateBalanceCorrectly() {
        // Arrange
        DebitCard card = new DebitCard(null, "1111222233334444", "**** **** **** 4444", "Juan Perez", "123", 1L,
                new BigDecimal("1000.00"), "COP", CardStatus.ACTIVE, LocalDate.now().plusYears(5), LocalDateTime.now(), LocalDateTime.now());
        DebitCard savedCard = repository.save(card);

        // Act
        BigDecimal newBalance = new BigDecimal("750.00");
        boolean updated = repository.updateBalance(savedCard.getId(), newBalance);

        // Assert
        assertTrue(updated);

        Optional<DebitCard> retrieved = repository.findById(savedCard.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(0, newBalance.compareTo(retrieved.get().getAvailableBalance()));
    }

    @Test
    @DisplayName("Debe retornar false al intentar actualizar tarjeta inexistente")
    void shouldReturnFalseWhenUpdatingNonExistentCard() {
        // Act
        boolean updated = repository.updateBalance(999L, new BigDecimal("100"));

        // Assert
        assertFalse(updated);
    }

    @Test
    @DisplayName("Debe retornar Optional vacío si la tarjeta no existe")
    void shouldReturnEmptyOptionalWhenCardNotFound() {
        // Act
        Optional<DebitCard> card = repository.findById(999L);

        // Assert
        assertFalse(card.isPresent());
    }
}