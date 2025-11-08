package org.jala.university.infrastructure.persistence;

import org.jala.university.domain.entity.AuditLog;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AuditRepository {
    void save(AuditLog auditLog);

    Optional<AuditLog> findRecent(String userId, String operationType, String requestReference, LocalDateTime after);
}
