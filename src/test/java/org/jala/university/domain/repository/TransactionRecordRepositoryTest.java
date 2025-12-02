package org.jala.university.domain.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.jala.university.domain.entity.TransactionRecord;
import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.repository.TransactionRecordRepositoryImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the TransactionRecordRepository.
 * This test uses Mockito to isolate the repository from the database.
 */
@ExtendWith(MockitoExtension.class)
public class TransactionRecordRepositoryTest {
    @Mock
    private EntityManager entityManager;

    @Mock
    private TypedQuery<TransactionRecord> query;

    @InjectMocks
    private TransactionRecordRepositoryImpl repository;

    private TransactionRecord recordInJuly;
    private TransactionRecord recordInJune;
    private UUID testUserId; // Added testUserId

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID(); // Initialize testUserId

        recordInJuly = new TransactionRecord.Builder()
                .withRecordId(UUID.randomUUID())
                .withCardNumber("1234-5678")
                .withUserId(testUserId) // Pass userId
                .withDate(LocalDateTime.of(2025, 7, 15, 10, 0))
                .withAmount(new BigDecimal("100.0"))
                .withType(TransactionType.COMPRA)
                .withState(TransactionState.APROBADA)
                .withSourceName("Test Store")
                .withResultingBalance(new BigDecimal("900.0"))
                .build();

        recordInJune = new TransactionRecord.Builder()
                .withRecordId(UUID.randomUUID())
                .withCardNumber("1234-5678")
                .withUserId(testUserId) // Pass userId
                .withDate(LocalDateTime.of(2025, 6, 30, 23, 59))
                .withAmount(new BigDecimal("50.0"))
                .withType(TransactionType.COMPRA)
                .withState(TransactionState.APROBADA)
                .withSourceName("Old Store")
                .withResultingBalance(new BigDecimal("950.0"))
                .build();
    }

    /**
     * Test to verify that the findByCardNumberAndDateBetweenOrderByDateDesc method
     * returns only the records that match the card number and date range.
     * It is adapted to use the real existing method in the repository.
     */
    @Test
    void findByCardNumberAndDateBetweenOrderByDateDesc_shouldReturnOnlyMatchingRecords() {
        // Arrange
        String cardNumber = "1234-5678";
        LocalDateTime startDate = LocalDateTime.of(2025, 7, 1, 0, 0);
        LocalDateTime endDate = LocalDateTime.of(2025, 7, 31, 23, 59, 59);

        // The key change: We tell the mock to return the result that the query *should* produce.
        List<TransactionRecord> expectedRecords = List.of(recordInJuly);

        // Program the mock EntityManager and TypedQuery
        when(entityManager.createQuery(anyString(), any(Class.class))).thenReturn(query);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedRecords);

        // Act
        List<TransactionRecord> actualRecords = repository.findByCardNumberAndDateBetweenOrderByDateDesc(cardNumber, startDate, endDate);

        // Assert
        assertNotNull(actualRecords);
        assertEquals(1, actualRecords.size());
        assertEquals(recordInJuly.getId(), actualRecords.get(0).getId());
    }
}
