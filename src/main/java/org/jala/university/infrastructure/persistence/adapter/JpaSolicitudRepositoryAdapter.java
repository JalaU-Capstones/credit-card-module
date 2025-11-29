package org.jala.university.infrastructure.persistence.adapter;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Spring Data JPA Repository for CreditCardApplication entities.
 * This interface extends JpaRepository to provide basic CRUD operations
 * and custom query methods for CreditCardApplication.
 */
@Repository
public interface JpaSolicitudRepositoryAdapter extends JpaRepository<CreditCardApplication, UUID> {

    /**
     * Finds a list of credit card applications by the user ID.
     * This method is automatically implemented by Spring Data JPA.
     *
     * @param userId The UUID of the user.
     * @return A list of CreditCardApplication entities associated with the given user ID.
     */
    List<CreditCardApplication> findByUserId(UUID userId);

    /**
     * Finds a list of credit card applications by the user ID and status.
     * This method is crucial for filtering pending applications.
     *
     * @param userId The UUID of the user.
     * @param status The status of the applications to find (e.g., PENDIENTE, ENVIADA).
     * @return A list of CreditCardApplication entities matching the user ID and status.
     */
    List<CreditCardApplication> findByUserIdAndStatus(UUID userId, EstadoSolicitud status);
}
