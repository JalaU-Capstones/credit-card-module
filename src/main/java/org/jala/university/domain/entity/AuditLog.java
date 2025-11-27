package org.jala.university.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder; // Import SuperBuilder

/**
 * Represents a persistent audit log entity.
 */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder // Add SuperBuilder
public final class AuditLog extends BaseEntity { // Extend BaseEntity

    private String userId;
    private String operationType;
    private String requestReference;

    /**
     * Constructs a new AuditLog.
     *
     * @param userId           The identifier of the user.
     * @param operationType    The type of operation.
     * @param requestReference A reference to the related entity or request.
     */
    public AuditLog(String userId, String operationType, String requestReference) {
        this.userId = userId;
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
                "AuditLog{id=%s, userId='%s', createdAt=%s, operationType='%s', requestReference='%s'}",
                getId(), userId, getCreatedAt(), operationType, requestReference);
    }
}
