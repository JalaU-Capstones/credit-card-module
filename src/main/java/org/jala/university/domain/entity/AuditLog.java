package org.jala.university.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents an immutable audit log entry in the domain.
 * This record captures details about an operation performed within the system.
 *
 * @param logId A unique identifier for this audit log entry.
 * @param userId The identifier of the user who performed the operation.
 * @param operationDate The timestamp when the operation occurred.
 * @param operationType A description of the type of operation (e.g., "CREATE_USER", "UPDATE_PRODUCT").
 * @param requestReference A reference to the entity or request involved in the operation (e.g., user ID, product ID).
 */
public record AuditLog(
        UUID logId,
        String userId,
        LocalDateTime operationDate,
        String operationType,
        String requestReference
) {
    /**
     * Constructs an {@code AuditLog} with a newly generated unique ID.
     *
     * @param userId The identifier of the user who performed the operation.
     * @param operationDate The timestamp when the operation occurred.
     * @param operationType A description of the type of operation.
     * @param requestReference A reference to the entity or request involved.
     */
    public AuditLog(String userId, LocalDateTime operationDate, String operationType, String requestReference) {
        this(UUID.randomUUID(), userId, operationDate, operationType, requestReference);
    }

    @Override
    public String toString() {
        return String.format(
                "AuditLog{logId=%s, userId='%s', operationDate=%s, "
                        + "operationType='%s', requestReference='%s'}",
                logId, userId, operationDate, operationType, requestReference);
    }
}
