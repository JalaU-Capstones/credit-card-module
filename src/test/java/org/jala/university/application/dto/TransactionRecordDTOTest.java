package org.jala.university.application.dto;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the {@link TransactionRecordDTO} class.
 */
public class TransactionRecordDTOTest {
    @Test
    void createTransactionRecordDto_withValidData_shouldCreateTransactionRecordDtoSuccessfully() {
        // Arrange
        UUID userId = UUID.randomUUID(); // Add a UUID for userId
        String formattedDate = "15/07/2025 10:00";
        String sourceName = "EXITO S.A.";
        String type = "Compra";
        String amount = "100.50";
        String state = "APROBADA";
        String resultingBalance = "900.50";

        // Act
        TransactionRecordDTO dto = new TransactionRecordDTO(
                userId, // Pass userId
                formattedDate,
                sourceName,
                type,
                amount,
                state,
                resultingBalance
        );

        // Assert
        assertNotNull(dto.getUserId()); // Assert userId is not null
        assertEquals(userId, dto.getUserId()); // Assert userId is correctly set
        assertEquals(formattedDate, dto.getFormattedDate());
        assertEquals(sourceName, dto.getSourceName());
        assertEquals(type, dto.getType());
        assertEquals(amount, dto.getAmount());
        assertEquals(state, dto.getState());
        assertEquals(resultingBalance, dto.getResultingBalance());
    }
}
