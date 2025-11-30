package org.jala.university.application.service;

import org.jala.university.domain.enums.OperationType;

import java.time.LocalDateTime;

/**
 * Interfaz de servicio para la auditoría de operaciones.
 * <p>
 * Define las operaciones para registrar eventos importantes del sistema,
 * como la creación de solicitudes, actualizaciones de estado y generación de recibos.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface AuditService {

    /**
     * Registra una entrada de log de auditoría para una operación específica.
     *
     * @param userId El identificador del usuario que realiza la operación.
     * @param operationDate La fecha y hora en que ocurrió la operación.
     * @param operationType El tipo de operación realizada.
     * @param requestReference Una cadena de referencia relacionada con la operación (ej. ID de solicitud).
     */
    void registerLog(String userId, LocalDateTime operationDate, OperationType operationType,
                     String requestReference);

    /**
     * Audita la generación de un recibo.
     *
     * @param receiptId Identificador del recibo generado.
     */
    void auditReceiptGeneration(String receiptId);
}
