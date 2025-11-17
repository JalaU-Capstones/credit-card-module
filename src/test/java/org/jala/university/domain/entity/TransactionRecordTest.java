package org.jala.university.domain.entity;

import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.UUID;

public class TransactionRecordTest {
//Step 3: Refactor
    //Arrange
    private UUID recordId;
    private String cardNumber;
    private LocalDateTime date;
    private Double amount;
    private String sourceName;
    private TransactionType type;
    private TransactionState state;
    private Double resultingBalance;

    @BeforeEach
    void setUp() {
        recordId = UUID.randomUUID();
        cardNumber = "1234567890123456";
        date = LocalDateTime.now();
        amount = 150.50;
        sourceName = "EXITO S.A.";
        type = TransactionType.COMPRA;
        state = TransactionState.APROBADA;
        resultingBalance = 850.50;
    }

    @Test
    void createTransactionRecord_withValidData_shouldCreateTransactionRecordSuccessfully() {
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
