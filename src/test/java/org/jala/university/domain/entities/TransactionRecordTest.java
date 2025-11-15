package org.jala.university.domain.entities;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TransactionRecordTest {
    // Step 1 (Red): Write unit test
    @Test
    void createTransactionRecord_withValidData_shouldCreateTransactionRecordSuccessfully() {
        //Arrange
        UUID recordId = UUID.randomUUID();
        String cardNumber = "1234567890123456";
        LocalDateTime date = LocalDateTime.now();
        Double amount = 150.50;
        String sourceName = "EXITO S.A.";
        TransactionType type = TransactionType.COMPRA;
        TransactionState state = TransactionState.APROBADA;
        Double resultingBalance = 850.50;

        //Act
        TransactionRecordEntity record = new TransactionRecordEntity(
                recordId,
                cardNumber,
                date,
                amount,
                sourceName,
                type,
                state,
                resultingBalance
        );
        //Assert
        assertEquals(recordId, record.getRecordId());
        assertEquals(cardNumber, record.getCardNumber());
        assertEquals(date, record.getDate());
        assertEquals(amount, record.getAmount());
        assertEquals(sourceName, record.getSourceName());
        assertEquals(type, record.getType());
        assertEquals(state, record.getState());
        assertEquals(resultingBalance, record.getResultingBalance());
    }
}
