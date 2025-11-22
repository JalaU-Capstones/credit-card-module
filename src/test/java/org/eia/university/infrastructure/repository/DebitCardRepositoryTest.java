package org.eia.university.infrastructure.repository;

import org.eia.university.domain.model.CardStatus;
import org.eia.university.domain.model.DebitCard;
import org.eia.university.infrastructure.config.DatabaseConfig;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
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

        // Crear tabla de prueba
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(
                    "CREATE TABLE IF NOT EXISTS tarjetas_debito (" +
                            "id_tarjeta BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                            "numero_tarjeta VARCHAR(16) NOT NULL UNIQUE, " +
                            "id_usuario BIGINT NOT NULL, " +
                            "saldo_disponible DECIMAL(15,2) NOT NULL, " +
                            "moneda VARCHAR(10) NOT NULL, " +
                            "estado VARCHAR(20) NOT NULL, " +
                            "fecha_vencimiento DATE NOT NULL)"
            );
        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        // Limpiar datos antes de cada test
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM tarjetas_debito");
        }
    }

    @AfterAll
    void tearDown() throws SQLException {
        // Limpiar y cerrar conexión
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS tarjetas_debito");
        }
        DatabaseConfig.closeConnection(connection);
    }

    @Test
    @DisplayName("CA1: Debe obtener solo tarjetas activas del usuario")
    void shouldFindOnlyActiveCardsByUserId() {
        // Arrange - Crear tarjetas de prueba
        DebitCard activeCard1 = new DebitCard(null, "1234567890123456", 1L,
                new BigDecimal("1000"), "COP", CardStatus.ACTIVA, LocalDate.now().plusYears(5));
        DebitCard activeCard2 = new DebitCard(null, "2345678901234567", 1L,
                new BigDecimal("2000"), "COP", CardStatus.ACTIVA, LocalDate.now().plusYears(5));
        DebitCard blockedCard = new DebitCard(null, "3456789012345678", 1L,
                new BigDecimal("3000"), "COP", CardStatus.BLOQUEADA, LocalDate.now().plusYears(5));

        repository.save(activeCard1);
        repository.save(activeCard2);
        repository.save(blockedCard);

        // Act
        List<DebitCard> activeCards = repository.findActiveCardsByUserId(1L);

        // Assert - CA1: Solo debe retornar las 2 tarjetas activas
        assertEquals(2, activeCards.size());
        assertTrue(activeCards.stream().allMatch(card -> card.getStatus() == CardStatus.ACTIVA));
        assertTrue(activeCards.stream().allMatch(card -> card.getUserId().equals(1L)));
    }

    @Test
    @DisplayName("Debe retornar lista vacía si no hay tarjetas activas")
    void shouldReturnEmptyListWhenNoActiveCards() {
        // Arrange - Crear solo tarjeta bloqueada
        DebitCard blockedCard = new DebitCard(null, "1234567890123456", 1L,
                new BigDecimal("1000"), "COP", CardStatus.BLOQUEADA, LocalDate.now().plusYears(5));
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
        DebitCard card = new DebitCard(null, "1234567890123456", 1L,
                new BigDecimal("1000.50"), "COP", CardStatus.ACTIVA, LocalDate.now().plusYears(5));

        // Act
        DebitCard savedCard = repository.save(card);

        // Assert
        assertNotNull(savedCard.getId());

        Optional<DebitCard> retrieved = repository.findById(savedCard.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(card.getNumber(), retrieved.get().getNumber());
        assertEquals(0, card.getAvailableBalance().compareTo(retrieved.get().getAvailableBalance()));
    }

    @Test
    @DisplayName("CA5: Debe actualizar el saldo correctamente")
    void shouldUpdateBalanceCorrectly() {
        // Arrange
        DebitCard card = new DebitCard(null, "1234567890123456", 1L,
                new BigDecimal("1000.00"), "COP", CardStatus.ACTIVA, LocalDate.now().plusYears(5));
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