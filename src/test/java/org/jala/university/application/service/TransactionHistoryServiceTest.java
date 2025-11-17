package org.jala.university.application.service;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.application.mapper.TransactionRecordMapper;
import org.jala.university.domain.entity.TransactionRecord;
import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.repository.TransactionRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@link TransactionHistoryServiceImpl} class.
 * These tests verify the service's orchestration logic, ensuring it interacts
 * correctly with its dependencies (repository and mapper).
 */
@ExtendWith(MockitoExtension.class)
public class TransactionHistoryServiceTest {
//Step 1: RED
    @Mock
    private TransactionRecordRepository repository;

    @Mock
    private TransactionRecordMapper mapper;

    // This will fail to compile because TransactionHistoryServiceImpl does not exist yet.
    // This is our "Red" state.
    @InjectMocks
    private TransactionHistoryServiceImpl service;

    @Test
    void getMonthlyTransactionHistory_whenCalled_shouldOrchestrateRepositoryAndMapperCallsCorrectly() {
        // Arrange
        String cardNumber = "1234-5678";
        int year = 2025;
        int month = 7;

        // 1. Create mock data with consistent date
        TransactionRecord mockEntity = new TransactionRecord.Builder()
                .withRecordId(UUID.randomUUID())
                .withCardNumber(cardNumber)
                .withDate(LocalDateTime.of(year, month, 15, 10, 30)) // Corrected: Consistent date
                .withAmount(100.0)
                .withType(TransactionType.COMPRA)
                .withState(TransactionState.APROBADA)
                .withSourceName("Test Store")
                .withResultingBalance(900.0)
                .build();
        List<TransactionRecord> entitiesFromRepo = List.of(mockEntity);

        TransactionRecordDTO mockDto = new TransactionRecordDTO(null, null, null, null, null, null);

        // 2. Program the mocks' behavior
        when(repository.findByCardNumberAndDateBetween(anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(entitiesFromRepo);
        when(mapper.toDTO(any(TransactionRecord.class)))
                .thenReturn(mockDto);

        // Act
        List<TransactionRecordDTO> actualDtos = service.getMonthlyTransactionHistory(cardNumber, year, month);

        // Assert - Step 1: Verify the final output (the "what")
        assertNotNull(actualDtos);
        assertEquals(1, actualDtos.size());
        assertEquals(mockDto, actualDtos.get(0));

        // Assert - Step 2: Verify the interactions (the "how")
        LocalDateTime expectedStartDate = YearMonth.of(year, month).atDay(1).atStartOfDay();
        LocalDateTime expectedEndDate = YearMonth.of(year, month).atEndOfMonth().withNano(0);

        // Verify the repository was called once with the correct, calculated dates
        verify(repository, times(1)).findByCardNumberAndDateBetween(cardNumber, expectedStartDate, expectedEndDate);

        // Verify the mapper was called once for the entity returned by the repository
        verify(mapper, times(1)).toDTO(mockEntity);
    }
}
