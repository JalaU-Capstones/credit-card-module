package org.jala.university.domain.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class AuditLogTest {
    @Test
    void createAuditLog_withVaildData_shouldCreateAuditLogSuccesfully(){
        // Arrange
        String userId = "12345";
        String operationType = "solicitud";
        String requestReference = "solicitud123";
        // Act
        AuditLog auditLog = new AuditLog(userId, operationType, requestReference);
        // Assert
        assertEquals(userId, auditLog.getUserId());
        assertEquals(operationType, auditLog.getOperationType());
        assertEquals(requestReference, auditLog.getRequestReference());
    }
    @Test
    void settersAndGetters_withValidData_shouldFunctionCorrectly(){
        // Arrange
        AuditLog auditLog = new AuditLog();
        String userId = "12345";
        String operationType = "solicitud";
        String requestReference = "solicitud123";
        // Act
        auditLog.setUserId(userId);
        auditLog.setOperationType(operationType);
        auditLog.setRequestReference(requestReference);
        // Assert
        assertEquals(userId, auditLog.getUserId());
        assertEquals(operationType, auditLog.getOperationType());
        assertEquals(requestReference, auditLog.getRequestReference());
    }
    @Test
    void toString_shouldReturnStringRepresentation(){
        // Arrange
        AuditLog auditLog = new AuditLog();
        UUID id = UUID.randomUUID();
        String userId = "12345";
        String operationType = "solicitud";
        String requestReference = "solicitud3456";
        auditLog.setId(id);
        auditLog.setUserId(userId);
        auditLog.setOperationType(operationType);
        auditLog.setRequestReference(requestReference);
        // Act
        String result = auditLog.toString();
        // Assert
        assertNotNull(result);
        assertTrue(result.contains(id.toString()));
        assertTrue(result.contains(userId));
        assertTrue(result.contains(operationType));

    }
}
