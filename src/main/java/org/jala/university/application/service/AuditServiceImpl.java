package org.jala.university.application.service;

import org.jala.university.domain.entity.AuditLog;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.repository.AuditRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of the AuditService.
 * This service handles the business logic related to auditing operations.
 */
@Service
public final class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;

    /**
     * Constructs an {@code AuditServiceImpl} with the given {@link AuditRepository}.
     * Spring will automatically inject the appropriate JpaRepository implementation.
     *
     * @param auditRepository The repository for managing audit logs.
     */
    public AuditServiceImpl(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    /**
     * Registers an audit log entry for a specific operation.
     * The creation timestamp for the AuditLog is automatically managed by the BaseEntity.
     *
     * @param userId The identifier of the user performing the operation.
     * @param operationDate The date and time when the operation occurred (managed by BaseEntity).
     * @param operationType The type of operation performed.
     * @param requestReference A reference string related to the operation.
     */
    @Override
    public void registerLog(String userId,
                            LocalDateTime operationDate,
                            OperationType operationType,
                            String requestReference) {
        // Create a new AuditLog instance. The constructor sets userId, operationType, and requestReference.
        // The 'createdAt' field (operationDate) is automatically populated by the BaseEntity's @PrePersist method.
        AuditLog auditLog = new AuditLog(userId, operationType.name(), requestReference);
        auditRepository.save(auditLog);
    }
}
