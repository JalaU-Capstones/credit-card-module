package org.jala.university.application.service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.jala.university.domain.entity.AuditLog;
import org.jala.university.domain.entity.OperationType;
import org.jala.university.infrastructure.persistence.AuditRepository;
import org.jala.university.infrastructure.persistence.AuditRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Singleton implementation of the {@link AuditService}.
 * This service handles the registration of audit logs and prevents duplicate entries.
 */
public final class AuditServiceImpl implements AuditService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditServiceImpl.class);
    private static final int DUPLICATE_THRESHOLD_SECONDS = 5;

    private static AuditServiceImpl instance;
    private final AuditRepository auditRepository;

    /**
     * Private constructor to enforce the Singleton pattern.
     */
    private AuditServiceImpl() {
        this.auditRepository = new AuditRepositoryImpl();
    }

    /**
     * Returns the singleton instance of the {@code AuditServiceImpl}.
     *
     * @return The singleton instance.
     */
    public static synchronized AuditServiceImpl getInstance() {
        if (instance == null) {
            instance = new AuditServiceImpl();
        }
        return instance;
    }

    /**
     * Registers a new audit log, preventing duplicates within a short time frame.
     *
     * @param userId           The ID of the user performing the action.
     * @param operationDate    The timestamp of the operation.
     * @param operationType    The type of operation.
     * @param requestReference A reference to the related entity or request.
     */
    @Override
    public void registerLog(final String userId, final LocalDateTime operationDate,
                            final OperationType operationType, final String requestReference) {
        if (isDuplicate(userId, operationType, requestReference)) {
            LOGGER.warn("Duplicate audit log suppressed for user: {}, operation: {}, reference: {}",
                    userId, operationType.name(), requestReference);
            return;
        }

        try {
            final AuditLog auditLog = new AuditLog(userId, operationDate, operationType.name(), requestReference);
            auditRepository.save(auditLog);
        } catch (final Exception e) {
            LOGGER.error("Failed to register audit log", e);
        }
    }

    /**
     * Checks if a similar audit log has been registered recently.
     *
     * @param userId           The user ID.
     * @param operationType    The operation type.
     * @param requestReference The request reference.
     * @return {@code true} if a duplicate is found, {@code false} otherwise.
     */
    private boolean isDuplicate(final String userId, final OperationType operationType, final String requestReference) {
        final LocalDateTime threshold = LocalDateTime.now().minus(DUPLICATE_THRESHOLD_SECONDS, ChronoUnit.SECONDS);
        return auditRepository.findRecent(userId, operationType.name(), requestReference, threshold).isPresent();
    }
}
