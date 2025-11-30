package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Interface for the Application Service, defining the business logic
 * for managing credit card applications.
 */
public interface ApplicationService {

    /**
     * Retrieves all credit card applications for a given user ID.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link CreditCardApplication} objects.
     */
    List<CreditCardApplication> getApplicationsByUserId(UUID userId);

    /**
     * Retrieves a single credit card application for a given user ID.
     * This method assumes a user has at most one active application at a time.
     *
     * @param userId The unique identifier of the user.
     * @return A single {@link CreditCardApplication} object, or null if not found.
     */
    CreditCardApplication getApplicationByUserId(UUID userId);

    /**
     * Retrieves all pending credit card applications for a given user ID.
     * A pending application is one that has been submitted but not yet approved or rejected.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link CreditCardApplication} objects with PENDIENTE or ENVIADA status.
     */
    List<CreditCardApplication> getPendingApplicationsByUserId(UUID userId);

    /**
     * Saves a new credit card application or updates an existing one.
     *
     * @param application The {@link CreditCardApplication} object to save.
     * @return The saved {@link CreditCardApplication} object, potentially with updated ID or status.
     */
    CreditCardApplication saveApplication(CreditCardApplication application);

    /**
     * Retrieves a credit card application by its unique identifier.
     *
     * @param id The unique identifier of the application.
     * @return An {@link Optional} containing the {@link CreditCardApplication} if found,
     *         or an empty {@link Optional} otherwise.
     */
    Optional<CreditCardApplication> getApplicationById(UUID id);
}
