package org.jala.university.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents a persistent audit log entity.
 */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
public final class AuditLog {

    @Id
    private UUID logId;
    private String userId;
    private LocalDateTime operationDate;
    private String operationType;
    private String requestReference;

    /**
     * Constructs a new AuditLog with a generated UUID.
     *
     * @param userId           The identifier of the user.
     * @param operationDate    The timestamp of the operation.
     * @param operationType    The type of operation.
     * @param requestReference A reference to the related entity or request.
     */
    public AuditLog(String userId, LocalDateTime operationDate, String operationType, String requestReference) {
        this.logId = UUID.randomUUID();
        this.userId = userId;
        this.operationDate = operationDate;
        this.operationType = operationType;
        this.requestReference = requestReference;
    }

    /**
     * Returns a string representation of the AuditLog.
     * This method is not intended for subclassing.
     *
     * @return A string representation of the object.
     */
    @Override
    public String toString() {
        return String.format(
                "AuditLog{logId=%s, userId='%s', operationDate=%s, operationType='%s', requestReference='%s'}",
                logId, userId, operationDate, operationType, requestReference);
    }
}
