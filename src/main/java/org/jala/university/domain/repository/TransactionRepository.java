package org.jala.university.domain.repository;

import org.jala.university.domain.entity.Transaction;

import java.util.UUID;

public interface TransactionRepository {
    Transaction findById(UUID id);
}
