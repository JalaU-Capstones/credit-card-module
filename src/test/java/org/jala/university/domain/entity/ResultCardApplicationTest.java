package org.jala.university.domain.entity;

import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.StatusResultCardApplication;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit tests for the {@link ResultCardApplication} entity.
 */
public class ResultCardApplicationTest {

    @Test
    void settersAndGetters_withValidData_shouldFunctionCorrectly() {
        // Arrange
        ResultCardApplication result = new ResultCardApplication();
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID applicationId = UUID.randomUUID();
        String nombre = "test";
        String identificacion = "12345678";
        String requestNumber = "REQ-001";
        CardType cardType = CardType.CREDIT;
        StatusResultCardApplication status = StatusResultCardApplication.APROBADA;
        String message = "Su solicitud ha sido aprobada.";
        LocalDateTime createdAt = LocalDateTime.now();

        // Act
        result.setId(id);
        result.setUserId(userId);
        result.setApplicationId(applicationId);
        result.setNombre(nombre);
        result.setIdentificacion(identificacion);
        result.setRequestNumber(requestNumber);
        result.setCardType(cardType);
        result.setStatus(status);
        result.setMessage(message);
        result.setCreatedAt(createdAt);

        // Assert
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals(userId, result.getUserId());
        assertEquals(applicationId, result.getApplicationId());
        assertEquals(nombre, result.getNombre());
        assertEquals(identificacion, result.getIdentificacion());
        assertEquals(requestNumber, result.getRequestNumber());
        assertEquals(cardType, result.getCardType());
        assertEquals(status, result.getStatus());
        assertEquals(message, result.getMessage());
        assertEquals(createdAt, result.getCreatedAt());
    }
}
