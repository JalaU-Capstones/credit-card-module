package org.jala.university.infrastructure.repository;

import org.jala.university.domain.model.CardStatus;
import org.jala.university.domain.model.DebitCard;
import org.jala.university.domain.repository.IDebitCardRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación del repositorio de Tarjetas de Débito usando JDBC.
 * Maneja todas las operaciones de persistencia relacionadas con tarjetas de débito.
 *
 * Cumple con CA1: Obtiene solo tarjetas ACTIVAS
 * Cumple con CA5: Actualiza el saldo de la tarjeta
 */
public class DebitCardRepository implements IDebitCardRepository {

    private static final Logger LOGGER = Logger.getLogger(DebitCardRepository.class.getName());
    private final Connection connection;

    /**
     * Constructor con inyección de conexión
     *
     * @param connection Conexión a la base de datos
     */
    public DebitCardRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Obtiene todas las tarjetas de débito activas de un usuario.
     * Implementa CA1: Solo tarjetas con estado "ACTIVA"
     *
     * @param userId Identificador del usuario
     * @return Lista de tarjetas activas
     */
    @Override
    public List<DebitCard> findActiveCardsByUserId(Long userId) {
        // Corregidos los nombres de las columnas para que coincidan con init_db.sql
        String sql = "SELECT id_tarjeta, card_number, masked_number, card_holder_name, user_id, available_balance, " +
                "currency, status, expiration_date, cvv, created_at, updated_at " +
                "FROM tarjetas_debito " +
                "WHERE user_id = ? AND status = 'ACTIVE'"; // Corregido nombre de columna y valor de estado

        List<DebitCard> cards = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    cards.add(mapResultSetToDebitCard(rs));
                }
            }

            LOGGER.log(Level.INFO, "Se encontraron {0} tarjetas activas para el usuario {1}",
                    new Object[]{cards.size(), userId});

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar tarjetas activas", e);
        }

        return cards;
    }

    /**
     * Busca una tarjeta de débito por su ID
     *
     * @param id Identificador de la tarjeta
     * @return Optional con la tarjeta si existe
     */
    @Override
    public Optional<DebitCard> findById(Long id) {
        // Corregidos los nombres de las columnas para que coincidan con init_db.sql
        String sql = "SELECT id_tarjeta, card_number, masked_number, card_holder_name, user_id, available_balance, " +
                "currency, status, expiration_date, cvv, created_at, updated_at " +
                "FROM tarjetas_debito " +
                "WHERE id_tarjeta = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    DebitCard card = mapResultSetToDebitCard(rs);
                    LOGGER.log(Level.FINE, "Tarjeta encontrada: {0}", card);
                    return Optional.of(card);
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar tarjeta por ID: " + id, e);
        }

        LOGGER.log(Level.WARNING, "Tarjeta no encontrada con ID: {0}", id);
        return Optional.empty();
    }

    /**
     * Actualiza el saldo disponible de una tarjeta.
     * Implementa CA5: Actualización del saldo
     *
     * @param cardId Identificador de la tarjeta
     * @param newBalance Nuevo saldo a establecer
     * @return true si la actualización fue exitosa
     */
    @Override
    public boolean updateBalance(Long cardId, BigDecimal newBalance) {
        // Corregido el nombre de la columna para que coincida con init_db.sql
        String sql = "UPDATE tarjetas_debito SET available_balance = ? WHERE id_tarjeta = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setBigDecimal(1, newBalance);
            stmt.setLong(2, cardId);

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                LOGGER.log(Level.INFO, "Saldo actualizado para tarjeta {0}. Nuevo saldo: {1}",
                        new Object[]{cardId, newBalance});
                return true;
            } else {
                LOGGER.log(Level.WARNING, "No se actualizó ningún registro para la tarjeta: {0}", cardId);
                return false;
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al actualizar saldo de la tarjeta: " + cardId, e);
            return false;
        }
    }

    /**
     * Guarda una nueva tarjeta de débito en la base de datos
     *
     * @param card Tarjeta a guardar
     * @return Tarjeta guardada con ID generado
     */
    @Override
    public DebitCard save(DebitCard card) {
        // Simplificado el INSERT para que la BD maneje created_at y updated_at con NOW()
        String sql = "INSERT INTO tarjetas_debito (user_id, card_number, masked_number, card_holder_name, expiration_date, cvv, available_balance, currency, status, created_at, updated_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, card.getUserId());
            stmt.setString(2, card.getNumber());
            stmt.setString(3, card.getMaskedNumber());
            stmt.setString(4, card.getCardHolderName());
            stmt.setDate(5, Date.valueOf(card.getExpirationDate()));
            stmt.setString(6, card.getCvv());
            stmt.setBigDecimal(7, card.getAvailableBalance());
            stmt.setString(8, card.getCurrency());
            stmt.setString(9, card.getStatus().name());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        Long generatedId = generatedKeys.getLong(1);
                        LOGGER.log(Level.INFO, "Tarjeta guardada con ID: {0}", generatedId);
                        // Recuperar la tarjeta completa de la BD para obtener los timestamps exactos
                        return findById(generatedId).orElse(card);
                    }
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al guardar tarjeta", e);
        }

        return card; // En caso de error o si no se generó ID, devolver la tarjeta original
    }

    /**
     * Mapea un ResultSet a un objeto DebitCard
     *
     * @param rs ResultSet con los datos
     * @return Objeto DebitCard mapeado
     * @throws SQLException Si ocurre un error al leer los datos
     */
    private DebitCard mapResultSetToDebitCard(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id_tarjeta");
        String number = rs.getString("card_number");
        String maskedNumber = rs.getString("masked_number");
        String cardHolderName = rs.getString("card_holder_name");
        String cvv = rs.getString("cvv");
        Long userId = rs.getLong("user_id");
        BigDecimal balance = rs.getBigDecimal("available_balance");
        String currency = rs.getString("currency");
        String statusStr = rs.getString("status");
        Date expirationDate = rs.getDate("expiration_date");
        Timestamp createdAtTimestamp = rs.getTimestamp("created_at");
        Timestamp updatedAtTimestamp = rs.getTimestamp("updated_at");

        CardStatus status = CardStatus.valueOf(statusStr);
        LocalDate expDate = expirationDate != null ? expirationDate.toLocalDate() : null;
        LocalDateTime createdAt = createdAtTimestamp != null ? createdAtTimestamp.toLocalDateTime() : null;
        LocalDateTime updatedAt = updatedAtTimestamp != null ? updatedAtTimestamp.toLocalDateTime() : null;

        return new DebitCard(id, number, maskedNumber, cardHolderName, cvv,
                userId, balance, currency, status, expDate, createdAt, updatedAt);
    }
}