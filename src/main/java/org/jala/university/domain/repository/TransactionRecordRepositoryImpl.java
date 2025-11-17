package org.jala.university.domain.repository;

import jakarta.persistence.EntityManager;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.TransactionRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class TransactionRecordRepositoryImpl
        extends CrudRepository<TransactionRecord, UUID>
        implements TransactionRecordRepository {

    public TransactionRecordRepositoryImpl(EntityManager entityManager) {
        super(TransactionRecord.class, entityManager);
    }

    @Override
    public List<TransactionRecord> findByCardNumberAndDateBetween(String cardNumber,
                                                                  LocalDateTime startDate,
                                                                  LocalDateTime endDate) {

        return getEntityManager()
                .createQuery("SELECT r FROM TransactionRecord r "
                                +  "WHERE r.cardNumber = :cardNumber "
                                +  "AND r.date BETWEEN :startDate AND :endDate",
                        TransactionRecord.class)
                .setParameter("cardNumber", cardNumber)
                .setParameter("startDate", startDate)
                .setParameter("endDate", endDate)
                .getResultList();
    }
}
