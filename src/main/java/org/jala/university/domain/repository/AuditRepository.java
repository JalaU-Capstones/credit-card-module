package org.jala.university.domain.repository;

import org.jala.university.domain.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for {@link AuditLog} entities.
 * Extends JpaRepository to provide standard CRUD operations and
 * Spring Data JPA's query derivation capabilities.
 */
public interface AuditRepository extends JpaRepository<AuditLog, UUID> {

    /**
     * Finds the first {@link AuditLog} entry matching the given criteria,
     * ordered by creation date in descending order.
     * This method leverages Spring Data JPA's query derivation from the method name,
     * using the 'createdAt' field from the BaseEntity.
     *
     * @param userId The ID of the user associated with the audit log.
     * @param operationType The type of operation performed.
     * @param requestReference A reference string for the request.
     * @param after A timestamp to filter logs that occurred after this time.
     * @return An {@link Optional} containing the most recent matching {@link AuditLog},
     *         or {@link Optional#empty()} if no such log is found.
     */
    Optional<AuditLog>
    findFirstByUserIdAndOperationTypeAndRequestReferenceAndCreatedAtAfterOrderByCreatedAtDesc(
            String userId, String operationType, String requestReference, LocalDateTime after);
}
