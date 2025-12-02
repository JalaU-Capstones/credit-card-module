package org.jala.university.domain.entity;

import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull; // Import assertNull

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Unit tests for the {@link TransactionRecord} class.
 */
public class TransactionRecordTest {
    private UUID recordId;
    private String cardNumber;
    private UUID userId;
    private LocalDateTime date;
    private BigDecimal amount;
    private String sourceName;
    private TransactionType type;
    private TransactionState state;
    private BigDecimal resultingBalance;

    @BeforeEach
    void setUp() {
        recordId = UUID.randomUUID();
        cardNumber = "1234567890123456";
        userId = UUID.randomUUID();
        date = LocalDateTime.now();
        amount = new BigDecimal("150.50");
        sourceName = "EXITO S.A.";
        type = TransactionType.COMPRA;
        state = TransactionState.APROBADA;
        resultingBalance = new BigDecimal("850.50");
    }

    @Test
    void createTransactionRecord_withValidData_shouldCreateTransactionRecordSuccessfully() {
        //Act
        TransactionRecord record = new TransactionRecord.Builder()
                .withRecordId(recordId)
                .withCardNumber(cardNumber)
                .withUserId(userId)
                .withDate(date)
                .withAmount(amount)
                .withSourceName(sourceName)
                .withType(type)
                .withState(state)
                .withResultingBalance(resultingBalance)
                .build();

        //Assert
        assertEquals(recordId, record.getId());
        assertEquals(cardNumber, record.getCardNumber());
        assertEquals(userId, record.getUserId());
        assertEquals(date, record.getDate());
        assertEquals(amount, record.getAmount());
        assertEquals(sourceName, record.getSourceName());
        assertEquals(type, record.getType());
        assertEquals(state, record.getState());
        assertEquals(resultingBalance, record.getResultingBalance());
        // Removed assertions for createdAt and updatedAt as they are set by JPA lifecycle callbacks
        assertNull(record.getCreatedAt(), "createdAt should be null before persistence");
        assertNull(record.getUpdatedAt(), "updatedAt should be null before persistence");
    }
}
