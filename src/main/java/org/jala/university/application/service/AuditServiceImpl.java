package org.jala.university.application.service;

import org.jala.university.domain.entity.AuditLog;
import org.jala.university.domain.enums.OperationType; // Import OperationType
import org.jala.university.domain.repository.AuditRepository;
import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.infrastructure.util.LoggerUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementation of the AuditService.
 */
@Service
public final class AuditServiceImpl implements AuditService { // Made final

    private final AuditRepository auditRepository;

    public AuditServiceImpl(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @Override
    public void registerLog(String userId,
                            LocalDateTime operationDate,
                            OperationType operationType,
                            String requestReference) {
        // Use the simplified constructor for AuditLog
        AuditLog auditLog = new AuditLog(userId, operationType.name(), requestReference);
        // The operationDate is now handled by BaseEntity's createdAt
        auditRepository.save(auditLog);
    }

    @Override
    public void auditReceiptGeneration(String transactionId) {
        LoggerUtil.logInfo("Audit log: se generó el recibo para la transacción " + transactionId);
    }

    @Override
    public void recordReceiptGenerated(ReceiptDTO dto) {
        AuditLog log = new AuditLog(
                dto.getId().toString(),
                OperationType.GENERAR_RECIBO.name(),
                "Recibo generado para comercio " + dto.getComercio()
        );
        auditRepository.save(log);
    }
}
