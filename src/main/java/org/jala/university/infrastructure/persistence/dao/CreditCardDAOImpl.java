package org.jala.university.infrastructure.persistence.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.sql.DataSource;
import org.jala.university.domain.entity.CreditCard;
import org.springframework.stereotype.Repository;

/**
 * Implementation of {@link CreditCardDAO} using JDBC.
 */
@Repository
public class CreditCardDAOImpl implements CreditCardDAO {
    private static final int PARAM_INDEX_ONE = 1;
    private static final int PARAM_INDEX_TWO = 2;
    private static final int PARAM_INDEX_THREE = 3;

    private final DataSource dataSource;

    public CreditCardDAOImpl(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Retrieves a credit card by its ID.
     * <p>
     * If this method is overridden, subclasses must ensure that data retrieval
     * is done safely, preserving transactional integrity, proper exception handling,
     * and correct usage of the underlying data source.
     *
     * @param id The UUID of the credit card to retrieve.
     * @return An Optional containing the CreditCard if found, or empty otherwise.
     */
    @Override
    public Optional<CreditCard> findById(final UUID id) {
        return findByIdWithQuery("SELECT * FROM credit_cards WHERE id = ?", id);
    }

    /**
     * Retrieves a credit card by its ID for update, typically involving a pessimistic lock.
     * <p>
     * If this method is overridden, subclasses must ensure that data retrieval
     * is done safely, preserving transactional integrity, proper exception handling,
     * and correct usage of the underlying data source, especially for locking mechanisms.
     *
     * @param id The UUID of the credit card to retrieve for update.
     * @return An Optional containing the CreditCard if found, or empty otherwise.
     */
    @Override
    public Optional<CreditCard> findByIdForUpdate(final UUID id) {
        return findByIdWithQuery("SELECT * FROM credit_cards WHERE id = ? FOR UPDATE", id);
    }

    private Optional<CreditCard> findByIdWithQuery(final String sql, final UUID id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setObject(PARAM_INDEX_ONE, id);
            final ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                final CreditCard card = new CreditCard();
                card.setId(rs.getObject("id", UUID.class));
                card.setCardNumber(rs.getString("card_number"));
                card.setCreditLimit(rs.getBigDecimal("credit_limit"));
                card.setAvailableCredit(rs.getBigDecimal("available_credit"));
                card.setStatus(rs.getString("status"));
                card.setExpirationDate(rs.getDate("expiration_date").toLocalDate());
                return Optional.of(card);
            }
        } catch (final SQLException e) {
            throw new RuntimeException("Error finding card by id", e);
        }
        return Optional.empty();
    }

    /**
     * Retrieves a list of credit cards associated with a specific user ID.
     * <p>
     * If this method is overridden, subclasses must ensure that data retrieval
     * is done safely, preserving transactional integrity, proper exception handling,
     * and correct usage of the underlying data source.
     *
     * @param userId The UUID of the user.
     * @return A list of CreditCard objects associated with the user.
     */
    @Override
    public List<CreditCard> findByUserId(final UUID userId) {
        final String sql = "SELECT * FROM credit_cards WHERE user_id = ?";
        final List<CreditCard> cards = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setObject(PARAM_INDEX_ONE, userId);
            final ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                final CreditCard card = new CreditCard();
                card.setId(rs.getObject("id", UUID.class));
                card.setCardNumber(rs.getString("card_number"));
                card.setCreditLimit(rs.getBigDecimal("credit_limit"));
                card.setAvailableCredit(rs.getBigDecimal("available_credit"));
                card.setStatus(rs.getString("status"));
                card.setExpirationDate(rs.getDate("expiration_date").toLocalDate());
                cards.add(card);
            }
        } catch (final SQLException e) {
            throw new RuntimeException("Error finding cards by user id", e);
        }
        return cards;
    }

    /**
     * Updates an existing credit card's information.
     * <p>
     * If this method is overridden, subclasses must ensure that data modification
     * is done safely, preserving transactional integrity, proper exception handling,
     * and correct usage of the underlying data source.
     *
     * @param card The CreditCard object with updated information.
     */
    @Override
    public void update(final CreditCard card) {
        final String sql = "UPDATE credit_cards SET available_credit = ?, status = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(PARAM_INDEX_ONE, card.getAvailableCredit());
            pstmt.setString(PARAM_INDEX_TWO, card.getStatus());
            pstmt.setObject(PARAM_INDEX_THREE, card.getId());
            pstmt.executeUpdate();
        } catch (final SQLException e) {
            throw new RuntimeException("Error updating card", e);
        }
    }
}
