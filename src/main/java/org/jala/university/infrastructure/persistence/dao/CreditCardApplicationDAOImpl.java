package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of CreditCardApplicationDAO using JPA EntityManager.
 *
 * <p>This class provides JPA-based data access operations for credit card
 * applications. It handles entity persistence, retrieval, and updates using
 * the EntityManager.
 */
@Repository
@Transactional
public class CreditCardApplicationDAOImpl implements CreditCardApplicationDAO {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Persists a credit card application using JPA EntityManager.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.save()} to maintain the base persistence logic.</li>
     *   <li>Add business validations before persisting.</li>
     *   <li>Implement specific JPA exception handling.</li>
     *   <li>Consider transactions and entity states.</li>
     * </ul>
     *
     * @param application The application to persist.
     * @return The entity managed by JPA.
     * @throws jakarta.persistence.PersistenceException if there's a database error.
     */
    @Override
    public CreditCardApplication save(CreditCardApplication application) {
        if (application.getId() == null) {
            entityManager.persist(application);
            return application;
        } else {
            return entityManager.merge(application);
        }
    }

    /**
     * Finds an application by its unique identifier.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.findById()} to maintain the base search logic.</li>
     *   <li>Add caching logic to improve performance.</li>
     *   <li>Implement security or permission validations.</li>
     * </ul>
     *
     * @param id The UUID of the application.
     * @return An Optional containing the application if found.
     * @throws IllegalArgumentException if id is null.
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        return Optional.ofNullable(entityManager.find(CreditCardApplication.class, id));
    }

    /**
     * Finds all applications associated with a specific user ID.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.findByUserId()} to maintain the base filtering logic.</li>
     *   <li>Add additional filtering criteria.</li>
     *   <li>Implement pagination or sorting logic.</li>
     * </ul>
     *
     * @param userId The ID of the user.
     * @return A list of applications for the user.
     * @throws IllegalArgumentException if userId is null.
     */
    @Override
    public List<CreditCardApplication> findByUserId(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return entityManager.createQuery(
            "SELECT a FROM CreditCardApplication a WHERE a.userId = :userId",
            CreditCardApplication.class)
            .setParameter("userId", userId)
            .getResultList();
    }

    /**
     * Finds pending applications for a specific user.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.findPendingByUserId()} to maintain the base filtering logic.</li>
     *   <li>Adjust the definition of 'pending' based on new business rules.</li>
     *   <li>Integrate with external status tracking systems.</li>
     * </ul>
     *
     * @param userId The ID of the user.
     * @return List of pending applications (empty list if none found).
     * @throws IllegalArgumentException if userId is null.
     */
    @Override
    public List<CreditCardApplication> findPendingByUserId(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        return entityManager.createQuery(
            "SELECT a FROM CreditCardApplication a WHERE a.userId = :userId "
                + "AND (a.status = :pendingStatus OR a.status = :inReviewStatus)",
            CreditCardApplication.class)
            .setParameter("userId", userId)
            .setParameter("pendingStatus", EstadoSolicitud.PENDIENTE)
            .setParameter("inReviewStatus", EstadoSolicitud.EN_REVISION)
            .getResultList();
    }

    /**
     * Finds all applications in the system.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.findAll()} to maintain the base retrieval logic.</li>
     *   <li>Implement pagination or sorting for large datasets.</li>
     *   <li>Add security filters to restrict access to certain applications.</li>
     * </ul>
     *
     * @return List of all applications (empty list if none found).
     */
    @Override
    public List<CreditCardApplication> findAll() {
        return entityManager.createQuery(
            "SELECT a FROM CreditCardApplication a",
            CreditCardApplication.class)
            .getResultList();
    }

    /**
     * Finds applications by a list of statuses.
     *
     * @param statuses A list of {@link EstadoSolicitud} to filter by.
     * @return List of applications matching any of the provided statuses.
     */
    @Override
    public List<CreditCardApplication> findByStatuses(List<EstadoSolicitud> statuses) {
        if (statuses == null || statuses.isEmpty()) {
            return findAll(); // If no statuses provided, return all applications
        }
        return entityManager.createQuery(
            "SELECT a FROM CreditCardApplication a WHERE a.status IN :statuses",
            CreditCardApplication.class)
            .setParameter("statuses", statuses)
            .getResultList();
    }

    /**
     * Updates an existing application.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.update()} to maintain the base update logic.</li>
     *   <li>Add validation for specific fields before updating.</li>
     *   <li>Implement auditing or versioning for application changes.</li>
     * </ul>
     *
     * @param application The application to update.
     * @return The updated application.
     * @throws IllegalArgumentException if application or its ID is null.
     * @throws jakarta.persistence.EntityNotFoundException if application doesn't exist.
     */
    @Override
    public CreditCardApplication update(CreditCardApplication application) {
        if (application == null || application.getId() == null) {
            throw new IllegalArgumentException(
                "Application and its ID cannot be null for update");
        }
        CreditCardApplication existingApplication =
            entityManager.find(CreditCardApplication.class, application.getId());
        if (existingApplication == null) {
            throw new EntityNotFoundException(
                "CreditCardApplication with ID " + application.getId() + " not found.");
        }
        return entityManager.merge(application);
    }

    /**
     * Deletes an application by its ID.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.deleteById()} to maintain the base deletion logic.</li>
     *   <li>Implement soft deletion instead of hard deletion.</li>
     *   <li>Add permission checks before allowing deletion.</li>
     * </ul>
     *
     * @param id The ID of the application to delete.
     * @return true if deletion was successful, false otherwise.
     * @throws IllegalArgumentException if id is null.
     */
    @Override
    public boolean deleteById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        Optional<CreditCardApplication> application = findById(id);
        if (application.isPresent()) {
            entityManager.remove(application.get());
            return true;
        }
        return false;
    }

    /**
     * Updates the status of an application.
     *
     * <p>This class is designed for extension. When extending this method:
     * <ul>
     *   <li>Call {@code super.updateApplicationStatus()} to maintain the base status update logic.</li>
     *   <li>Add business logic to validate status transitions.</li>
     *   <li>Trigger notifications or other side effects based on status changes.</li>
     * </ul>
     *
     * @param applicationId The ID of the application.
     * @param status The new status.
     * @return The updated application.
     * @throws IllegalArgumentException if applicationId is null or status is invalid.
     * @throws jakarta.persistence.EntityNotFoundException if application doesn't exist.
     */
    @Override
    public CreditCardApplication updateApplicationStatus(UUID applicationId, EstadoSolicitud status) {
        if (applicationId == null || status == null) {
            throw new IllegalArgumentException("Application ID and status cannot be null");
        }
        CreditCardApplication application = entityManager.find(CreditCardApplication.class, applicationId);
        if (application == null) {
            throw new EntityNotFoundException(
                "CreditCardApplication with ID " + applicationId + " not found.");
        }
        application.setStatus(status);
        return entityManager.merge(application);
    }
}
