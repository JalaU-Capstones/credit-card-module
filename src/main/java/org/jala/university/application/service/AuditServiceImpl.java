package org.jala.university.application.service;

import org.jala.university.application.SessionManager;
import org.jala.university.domain.entity.AuditLog;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.repository.AuditRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Implementación del servicio de auditoría.
 * <p>
 * Este servicio maneja la lógica de negocio relacionada con el registro de operaciones
 * para fines de auditoría, asegurando la trazabilidad de las acciones importantes
 * dentro del sistema.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Service
public class AuditServiceImpl implements AuditService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuditServiceImpl.class);

    private final AuditRepository auditRepository;
    private final SessionManager sessionManager;

    /**
     * Constructor para AuditServiceImpl que inyecta las dependencias necesarias.
     *
     * @param auditRepository El repositorio para gestionar los registros de auditoría.
     * @param sessionManager  El gestor de sesión para obtener información del usuario.
     */
    @Autowired
    public AuditServiceImpl(AuditRepository auditRepository, SessionManager sessionManager) {
        this.auditRepository = auditRepository;
        this.sessionManager = sessionManager;
    }

    /**
     * Registra una entrada de log de auditoría para una operación específica.
     * La marca de tiempo de creación para el AuditLog se gestiona automáticamente por BaseEntity.
     *
     * @param userId           El identificador del usuario que realiza la operación.
     * @param operationDate    La fecha y hora en que ocurrió la operación.
     * @param operationType    El tipo de operación realizada.
     * @param requestReference Una cadena de referencia relacionada con la operación (ej. ID de solicitud).
     */
    @Override
    @Transactional
    public void registerLog(String userId,
                            LocalDateTime operationDate,
                            OperationType operationType,
                            String requestReference) {
        AuditLog audit = AuditLog.builder()
                .operationType(operationType.name())
                .userId(userId)
                .requestReference(requestReference)
                .createdAt(operationDate)
                .build();

        auditRepository.save(audit);
        LOGGER.info("Audit log registrado: Usuario={}, TipoOperacion={}, Referencia={}",
                userId, operationType.name(), requestReference);
    }

    /**
     * Audita la generación de un recibo.
     * Crea y guarda una entrada de log de auditoría para el recibo generado.
     *
     * @param receiptId Identificador del recibo generado.
     */
    @Override
    @Transactional
    public void auditReceiptGeneration(String receiptId) {
        AuditLog log = AuditLog.builder()
                .operationType(OperationType.GENERAR_RECIBO.name())
                .userId(getCurrentUserId())
                .requestReference(receiptId)
                .createdAt(LocalDateTime.now())
                .build();

        auditRepository.save(log);
        LOGGER.info("Auditoría registrada para recibo: {}", receiptId);
    }

    /**
     * Obtiene el ID del usuario actualmente autenticado.
     * <p>
     * Utiliza el SessionManager para recuperar el usuario real del sistema.
     * Si no hay sesión activa, retorna "SYSTEM" para operaciones automáticas.
     * </p>
     *
     * @return ID del usuario actual o "SYSTEM" si no hay sesión
     */
    private String getCurrentUserId() {
        UUID currentUserId = sessionManager.getCurrentUserId();

        if (currentUserId != null) {
            return currentUserId.toString();
        }

        return "SYSTEM";
    }
}
