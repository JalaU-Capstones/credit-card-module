package org.jala.university.application.service;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.application.mapper.TransactionRecordMapper;
import org.jala.university.domain.entity.TransactionRecord;
import org.jala.university.domain.repository.TransactionRecordRepository;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

// Green Step: Minimal, functional code with clear refactoring opportunities.
public final class TransactionHistoryServiceImpl implements TransactionHistoryService {

    private final TransactionRecordRepository repository;
    private final TransactionRecordMapper mapper;

    public TransactionHistoryServiceImpl(TransactionRecordRepository repository, TransactionRecordMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<TransactionRecordDTO> getMonthlyTransactionHistory(String cardNumber, int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDateTime startDate = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime endDate = yearMonth.atEndOfMonth().atTime(LocalTime.MAX);

        List<TransactionRecord> records = repository.findByCardNumberAndDateBetween(cardNumber, startDate, endDate);

        return records.stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }
}
