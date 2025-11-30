package org.jala.university.infrastructure.repository;

import org.jala.university.domain.model.Transaction;
import org.jala.university.domain.repository.ITransactionRepository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementación del repositorio de Transacciones usando JDBC.
 * Maneja todas las operaciones de persistencia relacionadas con transacciones.
 *
 * Cumple con CA5: Registra transacciones con ID único autogenerado
 */
public class TransactionRepository implements ITransactionRepository {

    private static final Logger LOGGER = Logger.getLogger(TransactionRepository.class.getName());
    private final Connection connection;

    /**
     * Constructor con inyección de conexión
     *
     * @param connection Conexión a la base de datos
     */
    public TransactionRepository(Connection connection) {
        this.connection = connection;
    }

    /**
     * Registra una nueva transacción en la base de datos.
     * Implementa CA5: Genera ID único automáticamente
     *
     * @param transaction Transacción a registrar
     * @return ID generado para la transacción
     */
    @Override
    public Long save(Transaction transaction) {
        String sql = "INSERT INTO transacciones (id_tarjeta, tipo_transaccion, monto, " +
                "comercio, concepto, fecha_hora, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setLong(1, transaction.getCardId());
            stmt.setString(2, transaction.getTransactionType());
            stmt.setBigDecimal(3, transaction.getAmount());
            stmt.setString(4, transaction.getMerchant());
            stmt.setString(5, transaction.getDescription());
            stmt.setTimestamp(6, Timestamp.valueOf(transaction.getDateTime()));
            stmt.setString(7, transaction.getStatus());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        Long generatedId = generatedKeys.getLong(1);
                        LOGGER.log(Level.INFO, "Transacción registrada con ID: {0}", generatedId);
                        return generatedId;
                    }
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al guardar transacción", e);
        }

        return null;
    }

    /**
     * Busca una transacción por su ID
     *
     * @param id Identificador de la transacción
     * @return Optional con la transacción si existe
     */
    @Override
    public Optional<Transaction> findById(Long id) {
        String sql = "SELECT id_transaccion, id_tarjeta, tipo_transaccion, monto, " +
                "comercio, concepto, fecha_hora, estado " +
                "FROM transacciones " +
                "WHERE id_transaccion = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Transaction transaction = mapResultSetToTransaction(rs);
                    LOGGER.log(Level.FINE, "Transacción encontrada: {0}", transaction);
                    return Optional.of(transaction);
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar transacción por ID: " + id, e);
        }

        return Optional.empty();
    }

    /**
     * Obtiene todas las transacciones de una tarjeta
     *
     * @param cardId Identificador de la tarjeta
     * @return Lista de transacciones
     */
    @Override
    public List<Transaction> findByCardId(Long cardId) {
        String sql = "SELECT id_transaccion, id_tarjeta, tipo_transaccion, monto, " +
                "comercio, concepto, fecha_hora, estado " +
                "FROM transacciones " +
                "WHERE id_tarjeta = ? " +
                "ORDER BY fecha_hora DESC";

        List<Transaction> transactions = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, cardId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }

            LOGGER.log(Level.INFO, "Se encontraron {0} transacciones para la tarjeta {1}",
                    new Object[]{transactions.size(), cardId});

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al buscar transacciones de la tarjeta: " + cardId, e);
        }

        return transactions;
    }

    /**
     * Mapea un ResultSet a un objeto Transaction
     *
     * @param rs ResultSet con los datos
     * @return Objeto Transaction mapeado
     * @throws SQLException Si ocurre un error al leer los datos
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id_transaccion");
        Long cardId = rs.getLong("id_tarjeta");
        String type = rs.getString("tipo_transaccion");
        java.math.BigDecimal amount = rs.getBigDecimal("monto");
        String merchant = rs.getString("comercio");
        String description = rs.getString("concepto");
        Timestamp timestamp = rs.getTimestamp("fecha_hora");
        String status = rs.getString("estado");

        LocalDateTime dateTime = timestamp != null ? timestamp.toLocalDateTime() : null;

        return new Transaction(id, cardId, type, amount, merchant, description, dateTime, status);
    }
}