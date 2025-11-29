package org.jala.university.application.service;

import org.jala.university.domain.entity.AuditLog;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.repository.AuditRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
/**
 * Implementation of the AuditService.
 * This service handles the business logic related to auditing operations.
 */
@Service
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;

    /**
     * Constructs an {@code AuditServiceImpl} with the given {@link AuditRepository}.
     * Spring will automatically inject the appropriate JpaRepository implementation.
     *
     * @param auditRepository The repository for managing audit logs.
     */
    @Autowired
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
    @Transactional
    public void registerLog(String userId,
                            LocalDateTime operationDate,
                            OperationType operationType,
                            String requestReference) {
        // Solo log para operaciones importantes
        if (operationType == OperationType.CREATE
                || operationType == OperationType.SUBMIT
                || operationType == OperationType.APPROVE
                || operationType == OperationType.REJECT
                || operationType == OperationType.APPLICATION_SUBMITTED) {

            AuditLog audit = AuditLog.builder()
                .operationType(operationType.name()) // Convert OperationType enum to String
                .userId(userId) // Assign userId directly as it's already a String
                .requestReference(requestReference)
                .createdAt(LocalDateTime.now())
                .build();

            auditRepository.save(audit);
        }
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
