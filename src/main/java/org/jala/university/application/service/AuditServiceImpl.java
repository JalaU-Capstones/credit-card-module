package org.jala.university.application.service;

import org.jala.university.domain.entity.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of the {@link AuditService} interface.
 * This service is responsible for registering audit logs.
 * Currently uses an in-memory list for demonstration purposes.
 */
public final class AuditServiceImpl implements AuditService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditServiceImpl.class);

    // Note: Replace this mock with a real repository implementation.
    private final List<AuditLog> auditDatabase = new ArrayList<>();

    /**
     * Registers an audit log entry for a specific operation.
     * The log is added to an in-memory list. In a production environment,
     * this would typically involve persisting the log via a repository.
     *
     * @param userId The identifier of the user performing the operation.
     * @param operationDate The date and time when the operation occurred.
     * @param operationType A description of the type of operation performed.
     * @param requestReference A reference or identifier related to the request or entity being audited.
     */
    @Override
    public void registerLog(String userId, LocalDateTime operationDate, String operationType, String requestReference) {
        try {
            // In a real-world scenario, this operation might be asynchronous
            // to avoid impacting the main transaction's performance.
            AuditLog log = new AuditLog(userId, operationDate, operationType, requestReference);
            auditDatabase.add(log);
            LOGGER.info("Audit log registered: {}", log);
        } catch (Exception e) {
            // Log the error using SLF4J, but do not re-throw to avoid affecting the main transaction.
            LOGGER.error("Failed to register audit log for user {} and operation {}: {}",
                    userId, operationType, e.getMessage(), e);
        }
    }
}
