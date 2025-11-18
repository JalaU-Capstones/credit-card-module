package org.jala.university.domain.repository;

import org.jala.university.domain.entity.Transaction;

public interface TransactionRepository {
    Transaction findById(Long id);
}
