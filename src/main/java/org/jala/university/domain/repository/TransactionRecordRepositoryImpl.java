package org.jala.university.domain.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.jala.university.domain.entity.TransactionRecord;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional; // Added import for Optional
import java.util.UUID;

/**
 * JPA-based implementation of the {@link TransactionRecordRepository}.
 * This class is managed by Spring as a Repository bean.
 */
@Repository
public class TransactionRecordRepositoryImpl implements TransactionRecordRepository {

    @PersistenceContext
    private EntityManager entityManager;

    // No-argument constructor for Spring to use with @PersistenceContext
    public TransactionRecordRepositoryImpl() {
    }

    /**
     * Saves a given transaction record entity.
     *
     * @param entity The transaction record to be saved.
     * @return The saved transaction record entity.
     */
    // Assuming TransactionRecordRepository also needs save and findById
    // If not, these methods should be removed from the interface and this implementation.
    @Override
    public TransactionRecord save(TransactionRecord entity) {
        if (entity.getId() == null) {
            entityManager.persist(entity);
            return entity;
        } else {
            return entityManager.merge(entity);
        }
    }

    /**
     * Retrieves a transaction record by its ID.
     *
     * @param id The ID of the transaction record to retrieve.
     * @return An {@link Optional} containing the transaction record if found,
     * or an empty {@link Optional} if not found.
     */
    @Override
    public Optional<TransactionRecord> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(TransactionRecord.class, id));
    }

    /**
     * Deletes a transaction record by its ID.
     *
     * @param id The ID of the transaction record to delete.
     */
    @Override
    public void deleteById(UUID id) {
        TransactionRecord transactionRecord = entityManager.find(TransactionRecord.class, id);
        if (transactionRecord != null) {
            entityManager.remove(transactionRecord);
        }
    }

    /**
     * Deletes a given transaction record entity.
     *
     * @param entity The transaction record to be deleted.
     */
    @Override
    public void delete(TransactionRecord entity) {
        if (entityManager.contains(entity)) {
            entityManager.remove(entity);
        } else {
            // If the entity is detached, find it by ID and then remove
            TransactionRecord transactionRecord = entityManager.find(TransactionRecord.class, entity.getId());
            if (transactionRecord != null) {
                entityManager.remove(transactionRecord);
            }
        }
    }

    /**
     * Finds all {@link TransactionRecord} entities.
     *
     * @return A list of all transaction records.
     */
    @Override
    public List<TransactionRecord> findAll() {
        return entityManager.createQuery("SELECT tr FROM TransactionRecord tr",
                TransactionRecord.class).getResultList();
    }

    /**
     * Finds all transaction records associated with a specific card number that occurred
     * within a given date range. The results are ordered by date in descending order.
     *
     * @param cardNumber The card number to search for.
     * @param startDate  The start of the date range (inclusive).
     * @param endDate    The end of the date range (inclusive).
     * @return A list of matching {@link TransactionRecord}s, ordered by date descending.
     */
    @Override
    public List<TransactionRecord> findByCardNumberAndDateBetween(String cardNumber,
                                                                  LocalDateTime startDate,
                                                                  LocalDateTime endDate) {
        String jpql = "SELECT r FROM TransactionRecord r "
                    + "WHERE r.cardNumber = :cardNumber "
                    +  "AND r.date BETWEEN :startDate AND :endDate "
                    +  "ORDER BY r.date DESC";

        return entityManager
                .createQuery(jpql, TransactionRecord.class)
                .setParameter("cardNumber", cardNumber)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }

    /**
     * Deletes all entities.
     */
    // Removed @Override as commons.Repository does not seem to have deleteAll()
    public void deleteAll() {
        entityManager.createQuery("DELETE FROM TransactionRecord").executeUpdate();
    }
}
