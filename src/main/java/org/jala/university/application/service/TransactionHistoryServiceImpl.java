package org.jala.university.application.service;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.application.mapper.TransactionRecordMapper;
import org.jala.university.domain.entity.TransactionRecord;
import org.jala.university.domain.exceptions.InvalidTransactionRecordException;
import org.jala.university.domain.repository.TransactionRecordRepository;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implements the {@link TransactionHistoryService} to provide the use case for
 * retrieving monthly transaction histories.
 */
public class TransactionHistoryServiceImpl implements TransactionHistoryService {

    private static final int MIN_MONTH = 1;
    private static final int MAX_MONTH = 12;

    private final TransactionRecordRepository repository;
    private final TransactionRecordMapper mapper;

    /**
     * Constructs a new TransactionHistoryServiceImpl with its required dependencies.
     *
     * @param repository The repository for accessing transaction data.
     * @param mapper     The mapper for converting entities to DTOs.
     */
    public TransactionHistoryServiceImpl(TransactionRecordRepository repository, TransactionRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Retrieves the transaction history for a specific card within a given month and year.
     * This method validates the input parameters, calculates the date range for the query,
     * fetches the data from the repository, and maps the results to DTOs.
     *
     * @param cardNumber The number of the card to query. Must not be null or empty.
     * @param year       The year of the desired period.
     * @param month      The month of the desired period (must be between 1 and 12).
     * @return A list of {@link TransactionRecordDTO} representing the transactions for that period.
     * @throws InvalidTransactionRecordException if the card number is invalid or the month
     * is out of the 1-12 range.
     */
    @Override
    public List<TransactionRecordDTO> getMonthlyTransactionHistory(String cardNumber, int year, int month) {
        if (cardNumber == null || cardNumber.trim().isEmpty()) {
            throw new InvalidTransactionRecordException("Card number cannot be null or empty.");
        }
        if (month < MIN_MONTH || month > MAX_MONTH) {
            throw new InvalidTransactionRecordException("Month must be between 1 and 12.");
        }

        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startDate = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endDate = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);

        List<TransactionRecord> records = repository.findByCardNumberAndDateBetween(cardNumber, startDate, endDate);

        return records.stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }
}
