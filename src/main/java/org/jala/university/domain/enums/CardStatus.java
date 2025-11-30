package org.jala.university.domain.enums;

/**
 * Representa los posibles estados de una tarjeta de crédito en el sistema.
 */
public enum CardStatus {
    /**
     * Tarjeta activa y disponible para uso.
     */
    ACTIVE,
    /**
     * Tarjeta inactiva temporalmente.
     */
    INACTIVE,
    /**
     * Tarjeta bloqueada por seguridad o incumplimiento.
     */
    BLOCKED,
    /**
     * Tarjeta cancelada permanentemente.
     */
    CANCELLED,
    /**
     * Tarjeta expirada por fecha de vencimiento.
     */
    EXPIRED,
    /**
     * Tarjeta en proceso de aprobación.
     */
    PENDING_APPROVAL,
    /**
     * Tarjeta rechazada durante el proceso de solicitud.
     */
    REJECTED
}
