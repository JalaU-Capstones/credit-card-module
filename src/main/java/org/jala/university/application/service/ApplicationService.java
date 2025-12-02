package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for managing credit card applications.
 * Provides CRUD operations and business logic for applications.
 */
public interface ApplicationService {

    /**
     * Saves a credit card application. If the application has an ID, it updates
     * the existing application; otherwise, it creates a new one.
     *
     * @param application The application to save
     * @param userId The ID of the user submitting the application
     * @return The saved application
     */
    CreditCardApplication saveApplication(CreditCardApplication application, UUID userId);

    /**
     * Retrieves an application by its unique identifier.
     *
     * @param id The UUID of the application
     * @return An Optional containing the application if found
     */
    Optional<CreditCardApplication> getApplicationById(UUID id);

    /**
     * Retrieves all applications for a specific user.
     *
     * @param userId The ID of the user
     * @return List of applications for the user
     */
    List<CreditCardApplication> getApplicationsByUserId(UUID userId);

    /**
     * Retrieves pending applications for a specific user.
     *
     * @param userId The ID of the user
     * @return List of pending applications
     */
    List<CreditCardApplication> getPendingApplicationsByUserId(UUID userId);

    /**
     * Updates the status of an application.
     *
     * @param applicationId The ID of the application
     * @param status The new status
     * @param actingUserId The ID of the user performing the action (e.g., Credit Officer).
     * @return The updated application
     */
    CreditCardApplication updateApplicationStatus(UUID applicationId, String status, UUID actingUserId);

    /**
     * Deletes an application by its ID.
     *
     * @param applicationId The ID of the application to delete
     * @return true if deletion was successful, false otherwise
     */
    boolean deleteApplication(UUID applicationId);
}
