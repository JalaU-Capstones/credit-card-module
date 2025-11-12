package org.jala.university.infrastructure.persistence;

import jakarta.persistence.EntityManager;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.domain.repository.ResultCardApplicationRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * JPA-based implementation of the {@link ResultCardApplicationRepository}.
 * This class extends the common {@link CrudRepository} to inherit basic CRUD functionality
 * and provides specific query methods for the ResultCardApplication entity.
 */
@Repository
public class ResultCardApplicationRepositoryImpl
        extends CrudRepository<ResultCardApplication, UUID>
        implements ResultCardApplicationRepository {

    /**
     * Constructs a {@code ResultCardApplicationRepositoryImpl} with the given {@link EntityManager}.
     *
     * @param entityManager The {@link EntityManager} to be used for database operations.
     */
    public ResultCardApplicationRepositoryImpl(EntityManager entityManager) {
        super(ResultCardApplication.class, entityManager);
    }

    /**
     * Finds all {@link ResultCardApplication} records associated with a specific user ID.
     * This is used to populate the in-app notification inbox for a given user.
     *
     * @param userId The unique identifier of the user.
     * @return A list of notification records for the given user ID, or an empty list if none are found.
     */
    @Override
    public List<ResultCardApplication> findByUserId(UUID userId) {
        return getEntityManager()
                .createQuery("SELECT r FROM ResultCardApplication r WHERE r.userId = :userId",
                        ResultCardApplication.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
