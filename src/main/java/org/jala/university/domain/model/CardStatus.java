package org.jala.university.domain.model;

/**
 * Enumeración que representa los estados posibles de una tarjeta.
 * Define los estados que puede tener una tarjeta en el sistema.
 */
public enum CardStatus {
    /**
     * Tarjeta activa y operativa
     */
    ACTIVE,

    /**
     * Tarjeta bloqueada temporalmente
     */
    BLOCKED,

    /**
     * Tarjeta vencida
     */
    EXPIRED,

    /**
     * Tarjeta cancelada permanentemente
     */
    CANCELED
}