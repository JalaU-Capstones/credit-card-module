package org.jala.university.domain.repository;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistence.adapter.JpaSolicitudRepositoryAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Implementation of the {@link SolicitudRepository} domain interface,
 * adapting it to use Spring Data JPA through {@link JpaSolicitudRepositoryAdapter}.
 * This class acts as an adapter between the domain and infrastructure layers.
 */
@Repository
public class SolicitudRepositoryImpl implements SolicitudRepository {

    private final JpaSolicitudRepositoryAdapter jpaSolicitudRepositoryAdapter;

    /**
     * Constructs a new SolicitudRepositoryImpl with the necessary JPA adapter.
     *
     * @param jpaSolicitudRepositoryAdapter The Spring Data JPA repository for CreditCardApplication.
     */
    @Autowired
    public SolicitudRepositoryImpl(final JpaSolicitudRepositoryAdapter jpaSolicitudRepositoryAdapter) {
        this.jpaSolicitudRepositoryAdapter = jpaSolicitudRepositoryAdapter;
    }

    /**
     * Finds a credit card application by its unique identifier.
     *
     * @param id The UUID of the application.
     * @return An {@link Optional} containing the CreditCardApplication if found, or empty otherwise.
     */
    @Override
    public Optional<CreditCardApplication> findById(final UUID id) {
        return jpaSolicitudRepositoryAdapter.findById(id);
    }

    /**
     * Retrieves all credit card applications.
     *
     * @return A list of all CreditCardApplication entities.
     */
    @Override
    public List<CreditCardApplication> findAll() {
        return jpaSolicitudRepositoryAdapter.findAll();
    }

    /**
     * Finds a list of credit card applications by the user ID.
     *
     * @param userId The UUID of the user.
     * @return A list of CreditCardApplication entities associated with the given user ID.
     */
    @Override
    public List<CreditCardApplication> findByUserId(final UUID userId) {
        return jpaSolicitudRepositoryAdapter.findByUserId(userId);
    }

    /**
     * Saves a new credit card application or updates an existing one.
     *
     * @param application The CreditCardApplication entity to save.
     * @return The saved CreditCardApplication entity.
     */
    @Override
    public CreditCardApplication save(final CreditCardApplication application) {
        return jpaSolicitudRepositoryAdapter.save(application);
    }

    /**
     * Deletes a credit card application by its unique identifier.
     *
     * @param id The UUID of the application to delete.
     */
    @Override
    public void deleteById(final UUID id) {
        jpaSolicitudRepositoryAdapter.deleteById(id);
    }
}
