package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interfaz Data Access Object para solicitudes de tarjeta de crédito.
 * Proporciona operaciones de persistencia para las solicitudes.
 *
 * <p>Esta interfaz define el contrato para todas las operaciones de acceso a datos
 * relacionadas con solicitudes de tarjeta de crédito. Las implementaciones deben
 * proporcionar lógica específica de base de datos mientras cumplen este contrato.
 *
 * <p>Patrones de uso recomendados:
 * <ul>
 *   <li>Usar {@link CreditCardApplicationDAOImpl} para producción con JPA</li>
 *   <li>Usar {@link org.jala.university.config.InMemoryCreditCardApplicationDAO} para pruebas unitarias</li>
 *   <li>Implementar nuevas versiones para diferentes bases de datos</li>
 * </ul>
 */
public interface CreditCardApplicationDAO {

    /**
     * Saves a credit card application and returns the persisted entity.
     *
     * @param application The application to save
     * @return The saved application with generated ID
     * @throws jakarta.persistence.PersistenceException if there's a database error
     */
    CreditCardApplication save(CreditCardApplication application);

    /**
     * Finds an application by its unique identifier.
     *
     * @param id The UUID of the application
     * @return Optional containing the application if found
     * @throws IllegalArgumentException if id is null
     */
    Optional<CreditCardApplication> findById(UUID id);

    /**
     * Finds all applications for a specific user.
     *
     * @param userId The ID of the user
     * @return List of applications for the user (empty list if none found)
     * @throws IllegalArgumentException if userId is null
     */
    List<CreditCardApplication> findByUserId(UUID userId);

    /**
     * Finds pending applications for a specific user.
     *
     * @param userId The ID of the user
     * @return List of pending applications (empty list if none found)
     * @throws IllegalArgumentException if userId is null
     */
    List<CreditCardApplication> findPendingByUserId(UUID userId);

    /**
     * Finds all applications in the system.
     *
     * @return List of all applications (empty list if none found)
     */
    List<CreditCardApplication> findAll();

    /**
     * Finds applications by a list of statuses.
     *
     * @param statuses A list of {@link EstadoSolicitud} to filter by.
     * @return List of applications matching any of the provided statuses.
     */
    List<CreditCardApplication> findByStatuses(List<EstadoSolicitud> statuses);

    /**
     * Updates an existing application.
     *
     * @param application The application to update
     * @return The updated application
     * @throws jakarta.persistence.EntityNotFoundException if application doesn't exist
     */
    CreditCardApplication update(CreditCardApplication application);

    /**
     * Deletes an application by its ID.
     *
     * @param id The ID of the application to delete
     * @return true if deletion was successful, false otherwise
     * @throws IllegalArgumentException if id is null
     */
    boolean deleteById(UUID id);

    /**
     * Updates the status of an application.
     * Note: This is a convenience method that might be better placed in the service layer.
     * Consider using the update() method instead for more complex scenarios.
     *
     * @param applicationId The ID of the application
     * @param status The new status
     * @return The updated application
     * @throws IllegalArgumentException if applicationId is null or status is invalid
     * @throws jakarta.persistence.EntityNotFoundException if application doesn't exist
     */
    CreditCardApplication updateApplicationStatus(UUID applicationId, EstadoSolicitud status);
}
