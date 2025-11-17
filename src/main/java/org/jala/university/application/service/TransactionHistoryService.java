package org.jala.university.application.service;

import org.jala.university.application.dto.TransactionRecordDTO;

import java.util.List;

/**
 * Application service interface for handling transaction history queries.
 * Defines the use case for retrieving a user's monthly transaction history.
 */
public interface TransactionHistoryService {

    /**
     * Retrieves the transaction history for a specific card within a given month and year.
     *
     * @param cardNumber The number of the card to query.
     * @param year The year of the desired period.
     * @param month The month of the desired period (1-12).
     * @return A list of {@link TransactionRecordDTO} representing the transactions for that period.
     */
    List<TransactionRecordDTO> getMonthlyTransactionHistory(String cardNumber, int year, int month);
}
