package org.jala.university.application.service;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.application.mapper.TransactionRecordMapper;
import org.jala.university.domain.entity.TransactionRecord;
import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.exceptions.InvalidTransactionRecordException;
import org.jala.university.domain.repository.TransactionRecordRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal; // Import BigDecimal
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the {@link TransactionHistoryServiceImpl} class.
 */
@ExtendWith(MockitoExtension.class)
public class TransactionHistoryServiceTest {
// Step 3: REFACTOR  add  test
    @Mock
    private TransactionRecordRepository repository;

    @Mock
    private TransactionRecordMapper mapper;

    @InjectMocks
    private TransactionHistoryServiceImpl service;

    @Test
    void getMonthlyTransactionHistory_whenCalled_shouldOrchestrateRepositoryAndMapperCallsCorrectly() {
        // Arrange
        String cardNumber = "1234-5678";
        int year = 2025;
        int month = 7;

        TransactionRecord mockEntity = new TransactionRecord.Builder()
                .withRecordId(UUID.randomUUID())
                .withCardNumber(cardNumber)
                .withDate(LocalDateTime.of(year, month, 15, 10, 30))
                .withAmount(new BigDecimal("100.0")) // Corrected to BigDecimal
                .withType(TransactionType.COMPRA)
                .withState(TransactionState.APROBADA)
                .withSourceName("Test Store")
                .withResultingBalance(new BigDecimal("900.0")) // Corrected to BigDecimal
                .build();
        List<TransactionRecord> entitiesFromRepo = List.of(mockEntity);
        TransactionRecordDTO mockDto = new TransactionRecordDTO(null, null, null, null, null, null);

        // USAR el método real que SÍ existe:
        when(repository.findByCardNumberAndDateBetweenOrderByDateDesc(anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(entitiesFromRepo);
        when(mapper.toDTO(any(TransactionRecord.class)))
                .thenReturn(mockDto);

        // Act
        List<TransactionRecordDTO> actualDtos = service.getMonthlyTransactionHistory(cardNumber, year, month);

        // Assert
        assertNotNull(actualDtos);
        assertEquals(1, actualDtos.size());
        assertEquals(mockDto, actualDtos.get(0));

        LocalDateTime expectedStartDate = YearMonth.of(year, month).atDay(1).atStartOfDay();
        LocalDateTime expectedEndDate = YearMonth.of(year, month).atEndOfMonth().atTime(LocalTime.MAX);

        verify(repository, times(1)).findByCardNumberAndDateBetweenOrderByDateDesc(cardNumber, expectedStartDate, expectedEndDate);
        verify(mapper, times(1)).toDTO(mockEntity);
    }

    @Test
    void getMonthlyHistory_withInvalidMonth_shouldThrowInvalidHistoryRequestException() {
        // Arrange
        String cardNumber = "1234-5678";
        int year = 2025;
        int invalidMonth = 13;

        // Act & Assert
        assertThrows(InvalidTransactionRecordException.class, () -> {
            service.getMonthlyTransactionHistory(cardNumber, year, invalidMonth);
        });
    }

    @Test
    void getMonthlyHistory_withNullCardNumber_shouldThrowInvalidHistoryRequestException() {
        // Arrange
        int year = 2025;
        int month = 7;

        // Act & Assert
        assertThrows(InvalidTransactionRecordException.class, () -> {
            service.getMonthlyTransactionHistory(null, year, month);
        });
    }


    @Test
    void getMonthlyHistory_withEmptyCardNumber_shouldThrowInvalidHistoryRequestException() {
        // Arrange
        int year = 2025;
        int month = 7;

        // Act & Assert
        assertThrows(InvalidTransactionRecordException.class, () -> {
            service.getMonthlyTransactionHistory("  ", year, month);
        });
    }
}
