package org.jala.university.domain.repository;

import java.util.UUID;
import org.jala.university.domain.entity.Transaction;

public interface TransactionRepository {
    Transaction save(Transaction transaction);
    Transaction findById(UUID id);
}
