package org.jala.university.application.service;

import java.time.LocalDateTime;

public interface AuditService {
    void registerLog(String userId, LocalDateTime operationDate, String operationType, String requestReference);
}
