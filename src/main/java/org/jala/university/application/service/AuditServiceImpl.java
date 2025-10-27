package org.jala.university.application.service;

import org.jala.university.domain.entity.AuditLog;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class AuditServiceImpl implements AuditService {

    // Note: Replace this mock with a real repository implementation.
    private final List<AuditLog> auditDatabase = new ArrayList<>();

    @Override
    public void registerLog(String userId, LocalDateTime operationDate, String operationType, String requestReference) {
        try {
            // In a real-world scenario, this operation might be asynchronous
            // to avoid impacting the main transaction's performance.
            AuditLog log = new AuditLog(userId, operationDate, operationType, requestReference);
            auditDatabase.add(log);
            System.out.println("Audit log registered: " + log);
        } catch (Exception e) {
            // In a real application, log this error to a system log file (e.g., using SLF4J)
            // but do not throw the exception, to avoid rolling back the main transaction.
            System.err.println("Failed to register audit log: " + e.getMessage());
        }
    }
}
