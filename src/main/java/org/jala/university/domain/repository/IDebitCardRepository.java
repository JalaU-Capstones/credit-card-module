package org.jala.university.domain.repository;

import org.jala.university.domain.model.DebitCard;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Interfaz del repositorio de Tarjetas de Débito.
 * Define las operaciones de persistencia para tarjetas de débito.
 * Parte de la capa de dominio, implementada en infraestructura.
 */
public interface IDebitCardRepository {

    /**
     * Obtiene todas las tarjetas de débito activas de un usuario
     *
     * @param userId Identificador del usuario
     * @return Lista de tarjetas activas del usuario
     */
    List<DebitCard> findActiveCardsByUserId(Long userId);

    /**
     * Obtiene una tarjeta de débito por su ID
     *
     * @param id Identificador de la tarjeta
     * @return Optional con la tarjeta si existe
     */
    Optional<DebitCard> findById(Long id);

    /**
     * Actualiza el saldo disponible de una tarjeta
     *
     * @param cardId Identificador de la tarjeta
     * @param newBalance Nuevo saldo a establecer
     * @return true si la actualización fue exitosa
     */
    boolean updateBalance(Long cardId, BigDecimal newBalance);

    /**
     * Guarda una nueva tarjeta de débito
     *
     * @param card Tarjeta a guardar
     * @return Tarjeta guardada con ID generado
     */
    DebitCard save(DebitCard card);
}
