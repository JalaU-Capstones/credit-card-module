package org.jala.university.application.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for the {@link TransactionRecordDTO} class.
 */
public class TransactionRecordDTOTest {
// Step 1: RED
    @Test
    void createTransactionRecordDto_withValidData_shouldCreateTransactionRecordDtoSuccessfully() {
        // Arrange
        String formattedDate = "15/07/2025 10:00";
        String sourceName = "EXITO S.A.";
        String type = "Compra";
        String amount = "100.50";
        String state = "APROBADA";
        String resultingBalance = "900.50";

        // Act
        TransactionRecordDTO dto = new TransactionRecordDTO(
                formattedDate,
                sourceName,
                type,
                amount,
                state,
                resultingBalance
        );

        // Assert
        assertEquals(formattedDate, dto.getFormattedDate());
        assertEquals(sourceName, dto.getSourceName());
        assertEquals(type, dto.getType());
        assertEquals(amount, dto.getAmount());
        assertEquals(state, dto.getState());
        assertEquals(resultingBalance, dto.getResultingBalance());
    }
}
