package org.jala.university.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor; // Añadido para complementar @SuperBuilder
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder; // Import SuperBuilder

/**
 * Entidad que representa un registro de auditoría persistente en el sistema.
 * <p>
 * Almacena información sobre las operaciones realizadas, quién las realizó y una referencia
 * a la entidad o solicitud relacionada para fines de trazabilidad y seguridad.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor // Añadido para complementar @SuperBuilder
@SuperBuilder // Añadido para el patrón Builder
public class AuditLog extends BaseEntity { // Eliminado 'final'

    /**
     * El identificador del usuario que realizó la operación.
     * Puede ser un UUID o un String que represente al usuario.
     */
    @Column(name = "user_id", nullable = false)
    private String userId;

    /**
     * El tipo de operación que se registró (por ejemplo, CREAR_SOLICITUD, EVALUAR_SOLICITUD).
     */
    @Column(name = "operation_type", nullable = false)
    private String operationType;

    /**
     * Una referencia a la entidad o solicitud relacionada con la operación de auditoría.
     * Por ejemplo, el ID de una solicitud de tarjeta de crédito.
     */
    @Column(name = "request_reference", nullable = false)
    private String requestReference;

    // El constructor explícito ha sido eliminado ya que @SuperBuilder y @AllArgsConstructor lo manejan.

    /**
     * Retorna una representación en cadena de caracteres del objeto AuditLog.
     * Incluye el ID de la entidad base, el ID del usuario, la fecha de creación,
     * el tipo de operación y la referencia de la solicitud.
     *
     * @return Una cadena que representa el objeto AuditLog.
     */
    @Override
    public String toString() {
        return String.format(
                "AuditLog{id=%s, userId='%s', createdAt=%s, operationType='%s', requestReference='%s'}",
                getId(), userId, getCreatedAt(), operationType, requestReference);
    }
}
