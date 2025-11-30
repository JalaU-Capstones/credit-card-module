package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interfaz de Data Access Object (DAO) para la entidad {@link CreditCardApplication}.
 * <p>
 * Define las operaciones de persistencia básicas para las solicitudes de tarjetas de crédito,
 * como buscar por ID, guardar, actualizar, buscar por ID de usuario y actualizar el estado.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public interface CreditCardApplicationDAO {

    /**
     * Busca una solicitud de tarjeta de crédito por su identificador único.
     *
     * @param id El UUID de la solicitud a buscar.
     * @return Un {@link Optional} que contiene la {@link CreditCardApplication} si se encuentra,
     *         o un {@link Optional#empty()} si no existe.
     */
    Optional<CreditCardApplication> findById(UUID id);

    /**
     * Guarda una solicitud de tarjeta de crédito en la base de datos.
     * Si la solicitud ya existe, la actualiza; de lo contrario, la persiste como nueva.
     *
     * @param application La {@link CreditCardApplication} a guardar.
     * @return La {@link CreditCardApplication} guardada, que puede incluir un ID generado.
     */
    CreditCardApplication save(CreditCardApplication application);

    /**
     * Actualiza una solicitud de tarjeta de crédito existente en la base de datos.
     *
     * @param application La {@link CreditCardApplication} a actualizar.
     */
    void update(CreditCardApplication application);

    /**
     * Busca todas las solicitudes de tarjeta de crédito en la base de datos.
     *
     * @return Una {@link List} de todas las {@link CreditCardApplication}.
     */
    List<CreditCardApplication> findAll();

    /**
     * Busca todas las solicitudes de tarjeta de crédito asociadas a un ID de usuario específico.
     *
     * @param userId El UUID del usuario cuyas solicitudes se desean recuperar.
     * @return Una {@link List} de {@link CreditCardApplication} asociadas al usuario.
     *         Retorna una lista vacía si no se encuentran solicitudes.
     */
    List<CreditCardApplication> findByUserId(UUID userId);

    /**
     * Actualiza el estado de una solicitud de tarjeta de crédito específica.
     *
     * @param applicationId El UUID de la solicitud cuyo estado se va a actualizar.
     * @param status El nuevo estado de la solicitud como String.
     */
    void updateApplicationStatus(UUID applicationId, String status);
}
