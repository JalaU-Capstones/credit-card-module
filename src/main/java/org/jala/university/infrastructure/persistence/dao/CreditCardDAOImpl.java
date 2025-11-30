package org.jala.university.infrastructure.persistence.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import javax.sql.DataSource;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.enums.CardStatus;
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

    @PersistenceContext
    private EntityManager entityManager;

    public CreditCardDAOImpl(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * Retrieves a credit card by its ID.
     * <p>
     * This method fetches a credit card record from the database using its unique identifier.
     * Subclasses can override this method to provide custom ID retrieval logic,
     * such as caching or fetching from a different data store.
     * </p>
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
     * This method is used to retrieve a credit card record with a lock, preventing other
     * transactions from modifying it until the current transaction is committed or rolled back.
     * Subclasses can override this method to provide custom locking mechanisms or
     * to fetch data from alternative sources.
     * </p>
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
     * This method fetches all credit card records linked to a given user.
     * Subclasses can override this method to implement custom filtering, sorting,
     * or to fetch data from alternative sources.
     * </p>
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
     * This method modifies the details of an existing credit card record in the database.
     * Subclasses can override this method to add custom logic before or after updating,
     * such as validation or auditing.
     * </p>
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

    /**
     * Finds all active credit cards for a specific user ID.
     * <p>
     * This method queries for credit cards that are both associated with the given user
     * and have an 'ACTIVE' status. Subclasses can override this method to define
     * different criteria for "active" cards or to fetch data from alternative sources.
     * </p>
     *
     * @param userId The UUID of the user whose active cards are to be retrieved.
     * @return A list of active CreditCard objects for the specified user.
     */
    @Override
    public List<CreditCard> findActiveByUserId(UUID userId) {
        return entityManager.createQuery(
                "SELECT c FROM CreditCard c WHERE c.userId = :userId AND c.status = :status",
                CreditCard.class
        )
        .setParameter("userId", userId)
        .setParameter("status", CardStatus.ACTIVE)
        .getResultList();
    }
}
