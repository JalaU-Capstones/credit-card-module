package org.jala.university.domain.repository;

import org.jala.university.domain.model.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz del repositorio de Transacciones.
 * Define las operaciones de persistencia para transacciones.
 */
public interface ITransactionRepository {

    /**
     * Registra una nueva transacción en la base de datos
     *
     * @param transaction Transacción a registrar
     * @return ID generado para la transacción
     */
    Long save(Transaction transaction);

    /**
     * Obtiene una transacción por su ID
     *
     * @param id Identificador de la transacción
     * @return Optional con la transacción si existe
     */
    Optional<Transaction> findById(Long id);

    /**
     * Obtiene todas las transacciones de una tarjeta
     *
     * @param cardId Identificador de la tarjeta
     * @return Lista de transacciones
     */
    List<Transaction> findByCardId(Long cardId);
}