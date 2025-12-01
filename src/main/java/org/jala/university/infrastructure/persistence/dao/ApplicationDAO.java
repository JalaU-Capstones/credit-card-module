package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Data Access Object interface for credit card applications.
 * Provides persistence operations for applications.
 */
public interface ApplicationDAO {

    /**
     * Saves a credit card application and returns the persisted entity.
     *
     * @param application The application to save
     * @return The saved application with generated ID
     */
    CreditCardApplication save(CreditCardApplication application);

    /**
     * Finds an application by its unique identifier.
     *
     * @param id The UUID of the application
     * @return Optional containing the application if found
     */
    Optional<CreditCardApplication> findById(UUID id);

    /**
     * Finds all applications for a specific user.
     *
     * @param userId The ID of the user
     * @return List of applications for the user
     */
    List<CreditCardApplication> findByUserId(UUID userId);

    /**
     * Finds pending applications for a specific user.
     *
     * @param userId The ID of the user
     * @return List of pending applications
     */
    List<CreditCardApplication> findPendingByUserId(UUID userId);

    /**
     * Deletes an application by its ID.
     *
     * @param id The ID of the application to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean deleteById(UUID id);

    /**
     * Updates an existing application.
     *
     * @param application The application to update
     * @return The updated application
     */
    CreditCardApplication update(CreditCardApplication application);
}
