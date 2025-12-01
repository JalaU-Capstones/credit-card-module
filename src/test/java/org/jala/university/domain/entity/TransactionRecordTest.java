package org.jala.university.domain.entity;

import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal; // Import BigDecimal
import java.time.LocalDateTime;
import java.util.UUID;

public class TransactionRecordTest {
//Step 3: Refactor
    //Arrange
    private UUID recordId;
    private String cardNumber;
    private LocalDateTime date;
    private BigDecimal amount; // Changed to BigDecimal
    private String sourceName;
    private TransactionType type;
    private TransactionState state;
    private BigDecimal resultingBalance; // Changed to BigDecimal

    @BeforeEach
    void setUp() {
        recordId = UUID.randomUUID();
        cardNumber = "1234567890123456";
        date = LocalDateTime.now();
        amount = new BigDecimal("150.50"); // Corrected to BigDecimal
        sourceName = "EXITO S.A.";
        type = TransactionType.COMPRA;
        state = TransactionState.APROBADA;
        resultingBalance = new BigDecimal("850.50"); // Corrected to BigDecimal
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
