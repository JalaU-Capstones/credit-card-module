package org.jala.university.domain.repository;

import org.jala.university.commons.domain.repository.Repository;
import org.jala.university.domain.entity.TransactionRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for accessing and managing {@link TransactionRecord} entities.
 * Extends the common Repository interface to provide standard CRUD operations.
 */

public interface TransactionRecordRepository extends Repository<TransactionRecord, UUID> {

    /**
     * Finds all transaction records associated with a specific card number that occurred
     * within a given date range.
     *
     * @param cardNumber The card number to search for.
     * @param startDate  The start of the date range (inclusive).
     * @param endDate    The end of the date range (inclusive).
     * @return A list of matching {@link TransactionRecord}s, ordered by date descending.
     */
    List<TransactionRecord> findByCardNumberAndDateBetween(String cardNumber,
                                                           LocalDateTime startDate,
                                                           LocalDateTime endDate);
}
