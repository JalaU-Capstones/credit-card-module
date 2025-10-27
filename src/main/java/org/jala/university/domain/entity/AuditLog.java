package org.jala.university.domain.entity;

import java.time.LocalDateTime;
import java.util.UUID;

public final class AuditLog {
    private final UUID logId;
    private final String userId;
    private final LocalDateTime operationDate;
    private final String operationType;
    private final String requestReference;

    public AuditLog(String userId, LocalDateTime operationDate, String operationType, String requestReference) {
        this.logId = UUID.randomUUID();
        this.userId = userId;
        this.operationDate = operationDate;
        this.operationType = operationType;
        this.requestReference = requestReference;
    }

    // Getters
    public UUID getLogId() {
        return logId;
    }

    public String getUserId() {
        return userId;
    }

    public LocalDateTime getOperationDate() {
        return operationDate;
    }

    public String getOperationType() {
        return operationType;
    }

    public String getRequestReference() {
        return requestReference;
    }

    @Override
    public String toString() {
        return String.format(
                "AuditLog{logId=%s, userId='%s', operationDate=%s, "
                        + "operationType='%s', requestReference='%s'}",
                logId, userId, operationDate, operationType, requestReference);
    }
}
