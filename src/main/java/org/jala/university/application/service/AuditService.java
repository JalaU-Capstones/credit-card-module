package org.jala.university.application.service;

import java.time.LocalDateTime;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.application.dto.ReceiptDTO;

/**
 * Defines the contract for auditing operations within the application.
 * Implementations of this interface are responsible for registering audit logs.
 */
public interface AuditService {

    /**
     * Registers an audit log entry for a specific operation.
     *
     * @param userId The identifier of the user performing the operation.
     * @param operationDate The date and time when the operation occurred.
     * @param operationType The type of operation performed.
     * @param requestReference A reference or identifier related to the request or entity being audited
     *                         (e.g., Solicitud ID, Credit Card ID).
     */
    void registerLog(String userId, LocalDateTime operationDate, OperationType operationType, String requestReference);
    void auditReceiptGeneration(String transactionId);
    void recordReceiptGenerated(ReceiptDTO dto);
}
