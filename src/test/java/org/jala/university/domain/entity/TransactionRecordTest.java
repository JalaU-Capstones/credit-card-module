package org.jala.university.domain.entity;

import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.UUID;
public class TransactionRecordTest {
    // Step 2 (Green): Update test to use the builder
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
        TransactionRecord record = new TransactionRecord.Builder()
                .withRecordId(recordId)
                .withCardNumber(cardNumber)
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
        assertEquals(date, record.getDate());
        assertEquals(amount, record.getAmount());
        assertEquals(sourceName, record.getSourceName());
        assertEquals(type, record.getType());
        assertEquals(state, record.getState());
        assertEquals(resultingBalance, record.getResultingBalance());
    }
}
