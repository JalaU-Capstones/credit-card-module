package org.eia.university.domain.model;

/**
 * Enumeración que representa los estados posibles de una tarjeta.
 * Define los estados que puede tener una tarjeta en el sistema.
 */
public enum CardStatus {
    /**
     * Tarjeta activa y operativa
     */
    ACTIVA,

    /**
     * Tarjeta bloqueada temporalmente
     */
    BLOQUEADA,

    /**
     * Tarjeta vencida
     */
    VENCIDA,

    /**
     * Tarjeta cancelada permanentemente
     */
    CANCELADA
}