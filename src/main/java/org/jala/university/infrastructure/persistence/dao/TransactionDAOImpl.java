package org.jala.university.infrastructure.persistence.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.jala.university.domain.entity.Transaction;
import org.springframework.stereotype.Repository;

/**
 * Implementation of {@link TransactionDAO} using JDBC.
 */
@Repository
public class TransactionDAOImpl implements TransactionDAO {
    private static final int PARAM_INDEX_ONE = 1;
    private static final int PARAM_INDEX_TWO = 2;
    private static final int PARAM_INDEX_THREE = 3;
    private static final int PARAM_INDEX_FOUR = 4;
    private static final int PARAM_INDEX_FIVE = 5;
    private static final int PARAM_INDEX_SIX = 6;
    private static final int PARAM_INDEX_SEVEN = 7;
    private static final int PARAM_INDEX_EIGHT = 8;

    private final DataSource dataSource;

    public TransactionDAOImpl(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Saves a new transaction to the database.
     * <p>
     * If this method is overridden, subclasses must ensure that data persistence
     * is done safely, preserving transactional integrity, proper exception handling,
     * and correct usage of the underlying data source.
     *
     * @param transaction The Transaction object to save.
     */
    @Override
    public void save(final Transaction transaction) {
        final String sql = "INSERT INTO transactions (id, card_id, type, amount, commercial_name, "
                + "concept, timestamp, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(PARAM_INDEX_ONE, transaction.getId());
            pstmt.setObject(PARAM_INDEX_TWO, transaction.getCardId());
            pstmt.setString(PARAM_INDEX_THREE, transaction.getType());
            pstmt.setBigDecimal(PARAM_INDEX_FOUR, transaction.getAmount());
            pstmt.setString(PARAM_INDEX_FIVE, transaction.getCommercialName());
            pstmt.setString(PARAM_INDEX_SIX, transaction.getConcept());
            pstmt.setTimestamp(PARAM_INDEX_SEVEN, Timestamp.valueOf(transaction.getTimestamp()));
            pstmt.setString(PARAM_INDEX_EIGHT, transaction.getStatus());

            pstmt.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException("Error saving transaction", e);
        }
    }

    /**
     * Retrieves a list of transactions associated with a specific card ID.
     * <p>
     * If this method is overridden, subclasses must ensure that data retrieval
     * is done safely, preserving transactional integrity, proper exception handling,
     * and correct usage of the underlying data source.
     *
     * @param cardId The UUID of the credit card.
     * @return A list of Transaction objects associated with the card.
     */
    @Override
    public List<Transaction> findByCardId(final UUID cardId) {
        final String sql = "SELECT * FROM transactions WHERE card_id = ?";
        final List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(PARAM_INDEX_ONE, cardId); // Parameter must be set before executing query

            try (ResultSet rs = pstmt.executeQuery()) { // ResultSet now in its own try-with-resources
                while (rs.next()) {
                    final Transaction tx = new Transaction();
                    tx.setId(rs.getObject("id", UUID.class));
                    tx.setCardId(rs.getObject("card_id", UUID.class));
                    tx.setType(rs.getString("type"));
                    tx.setAmount(rs.getBigDecimal("amount"));
                    tx.setCommercialName(rs.getString("commercial_name"));
                    tx.setConcept(rs.getString("concept"));
                    tx.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
                    tx.setStatus(rs.getString("status"));
                    transactions.add(tx);
                }
            }
        } catch (final SQLException e) {
            throw new RuntimeException("Error retrieving transactions", e);
        }
        return transactions;
    }
}
