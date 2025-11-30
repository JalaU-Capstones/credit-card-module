package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.Transaction;

import java.util.List;
import java.util.UUID;

public interface TransactionDAO {
    void save(Transaction transaction);
    List<Transaction> findByCardId(UUID cardId);
}
