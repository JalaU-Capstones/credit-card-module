package org.jala.university.application.mapper;

import org.jala.university.application.dto.TransactionRecordDTO;
import org.jala.university.domain.entity.TransactionRecord;
import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the {@link TransactionRecordMapper} class.
 */
public class TransactionRecordMapperTest {
    @Test
    void mapEntityToDTO_shouldConvertAndFormatAllFieldsSuccessfully() {
        // Arrange
        LocalDateTime testDate = LocalDateTime.of(2025, 7, 15, 9, 5);
        UUID testUserId = UUID.randomUUID();

        TransactionRecord entity = new TransactionRecord.Builder()
                .withRecordId(UUID.randomUUID())
                .withCardNumber("1234-5678")
                .withUserId(testUserId)
                .withDate(testDate)
                .withAmount(new BigDecimal("150.75"))
                .withSourceName("Test Store")
                .withType(TransactionType.COMPRA)
                .withState(TransactionState.APROBADA)
                .withResultingBalance(new BigDecimal("849.25"))
                .build();

        TransactionRecordMapper mapper = new TransactionRecordMapper();

        // Act
        TransactionRecordDTO dto = mapper.toDTO(entity);

        // Assert
        assertNotNull(dto);
        assertEquals(testUserId, dto.getUserId());
        assertEquals("15/07/2025 09:05", dto.getFormattedDate());
        assertEquals("Test Store", dto.getSourceName());
        assertEquals("Compra", dto.getType()); // Corrected to expect "Compra"
        assertEquals("$150.75", dto.getAmount());
        assertEquals("Aprobada", dto.getState()); // Corrected to expect "Aprobada"
        assertEquals("$849.25", dto.getResultingBalance());
    }
}
