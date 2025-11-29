package org.jala.university.domain.repository;

import org.jala.university.domain.entity.CreditCardApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * An in-memory implementation of the {@link SolicitudRepository} interface.
 * This repository stores {@link CreditCardApplication} objects in a {@link List} for demonstration
 * or testing purposes. It does not provide persistent storage.
 */
public final class InMemorySolicitudRepository implements SolicitudRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(InMemorySolicitudRepository.class);

    private final List<CreditCardApplication> solicitudes = new ArrayList<>(); // Changed from Solicitud

    /**
     * Saves a {@link CreditCardApplication} to the in-memory list.
     * This method simulates saving a solicitud, but it will not be persisted across application restarts.
     *
     * @param application The {@link CreditCardApplication} to be saved.
     * @return The saved {@link CreditCardApplication}.
     */
    @Override
    public CreditCardApplication save(final CreditCardApplication application) { // Changed from Solicitud
        // In a real scenario, you might update an existing application or add a new one.
        // For simplicity, this in-memory implementation just adds it.
        solicitudes.add(application);
        return application;
    }

    /**
     * Finds a {@link CreditCardApplication} by its ID.
     *
     * @param id The ID of the application to find.
     * @return An {@link Optional} containing the found application, or empty if not found.
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        return solicitudes.stream()
                .filter(app -> app.getId().equals(id))
                .findFirst();
    }

    /**
     * Finds all {@link CreditCardApplication}s.
     *
     * @return A list of all applications.
     */
    @Override
    public List<CreditCardApplication> findAll() {
        return new ArrayList<>(solicitudes);
    }

    /**
     * Finds all {@link CreditCardApplication}s for a given user ID.
     *
     * @param userId The ID of the user.
     * @return A list of applications for the given user.
     */
    @Override
    public List<CreditCardApplication> findByUserId(UUID userId) {
        return solicitudes.stream()
                .filter(app -> userId.equals(app.getUserId()))
                .collect(Collectors.toList());
    }

    /**
     * Deletes a {@link CreditCardApplication} by its ID.
     *
     * @param id The ID of the application to delete.
     */
    @Override
    public void deleteById(UUID id) {
        solicitudes.removeIf(s -> s.getId().equals(id));
        LOGGER.info("Solicitud with ID {} deleted from in-memory repository.", id);
    }
}
