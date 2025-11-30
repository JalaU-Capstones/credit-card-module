package org.eia.university.infrastructure.repository;

import org.eia.university.domain.model.CardStatus;
import org.eia.university.domain.model.DebitCard;
import org.eia.university.domain.repository.IDebitCardRepository;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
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
        String sql = "SELECT id_tarjeta, numero_tarjeta, id_usuario, saldo_disponible, " +
                "moneda, estado, fecha_vencimiento " +
                "FROM tarjetas_debito " +
                "WHERE id_usuario = ? AND estado = 'ACTIVA'";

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
        String sql = "SELECT id_tarjeta, numero_tarjeta, id_usuario, saldo_disponible, " +
                "moneda, estado, fecha_vencimiento " +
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
        String sql = "UPDATE tarjetas_debito SET saldo_disponible = ? WHERE id_tarjeta = ?";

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
        String sql = "INSERT INTO tarjetas_debito (numero_tarjeta, id_usuario, saldo_disponible, " +
                "moneda, estado, fecha_vencimiento) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, card.getNumber());
            stmt.setLong(2, card.getUserId());
            stmt.setBigDecimal(3, card.getAvailableBalance());
            stmt.setString(4, card.getCurrency());
            stmt.setString(5, card.getStatus().name());
            stmt.setDate(6, Date.valueOf(card.getExpirationDate()));

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        card.setId(generatedKeys.getLong(1));
                        LOGGER.log(Level.INFO, "Tarjeta guardada con ID: {0}", card.getId());
                    }
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al guardar tarjeta", e);
        }

        return card;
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
        String number = rs.getString("numero_tarjeta");
        Long userId = rs.getLong("id_usuario");
        BigDecimal balance = rs.getBigDecimal("saldo_disponible");
        String currency = rs.getString("moneda");
        String statusStr = rs.getString("estado");
        Date expirationDate = rs.getDate("fecha_vencimiento");

        CardStatus status = CardStatus.valueOf(statusStr);
        LocalDate expDate = expirationDate != null ? expirationDate.toLocalDate() : null;

        return new DebitCard(id, number, userId, balance, currency, status, expDate);
    }
}