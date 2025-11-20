package org.jala.university.domain.repository;

import jakarta.persistence.EntityManager;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.TransactionRecord;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * JPA-based implementation of the {@link TransactionRecordRepository}.
 * This class is managed by Spring as a Repository bean.
 */
@Repository
public class TransactionRecordRepositoryImpl
        extends CrudRepository<TransactionRecord, UUID>
        implements TransactionRecordRepository {

    /**
     * Constructs a {@code TransactionRecordRepositoryImpl} with the given {@link EntityManager}.
     *
     * @param entityManager The {@link EntityManager} to be used
     * for database operations, injected by Spring.
     */
    public TransactionRecordRepositoryImpl(EntityManager entityManager) {
        super(TransactionRecord.class, entityManager);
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

        return getEntityManager()
                .createQuery(jpql, TransactionRecord.class)
                .setParameter("cardNumber", cardNumber)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }
}
