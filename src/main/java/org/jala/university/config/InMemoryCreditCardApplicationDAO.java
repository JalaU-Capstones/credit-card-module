package org.jala.university.config;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;

import java.util.*;
import java.util.stream.Collectors;

public class InMemoryCreditCardApplicationDAO implements CreditCardApplicationDAO {

    private final Map<UUID, CreditCardApplication> applications = new HashMap<>();

    /**
     * Finds applications by user ID.
     * Subclasses can override this method to add custom filtering.
     * @param userId The user ID.
     * @return A list of applications.
     */
    @Override
    public List<CreditCardApplication> findByUserId(UUID userId) {
        return applications.values().stream()
                .filter(app -> app.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    /**
     * Finds all sent applications.
     * Subclasses can override this method to change the filtering logic.
     * @return A list of sent applications.
     */
    public List<CreditCardApplication> findAllSentApplications() {
        return applications.values().stream()
                .filter(app -> app.getStatus() == EstadoSolicitud.ENVIADA)
                .collect(Collectors.toList());
    }

    /**
     * Updates the status of an application.
     * Subclasses can override this method to add custom logic before or after the update.
     * @param requestId The ID of the request to update.
     * @param status The new status as a String.
     */
    @Override
    public void updateApplicationStatus(UUID requestId, String status) {
        CreditCardApplication application = applications.get(requestId);
        if (application != null) {
            application.setStatus(EstadoSolicitud.valueOf(status));
        } else {
            System.out.println("Application not found with id: " + requestId);
        }
    }

    /**
     * Finds an application by its ID.
     * Subclasses can override this method to change the lookup logic.
     * @param id The application ID.
     * @return An optional containing the application if found.
     */
    @Override
    public Optional<CreditCardApplication> findById(UUID id) {
        return Optional.ofNullable(applications.get(id));
    }

    /**
     * Updates an application.
     * Subclasses can override this method to add custom logic before or after the update.
     * @param application The application to update.
     */
    @Override
    public void update(CreditCardApplication application) {
        applications.put(application.getId(), application);
    }

    /**
     * Finds all credit card applications.
     * Subclasses can override this method to add custom filtering or sorting.
     * @return A list of all credit card applications.
     */
    @Override
    public List<CreditCardApplication> findAll() {
        return new ArrayList<>(applications.values());
    }

    /**
     * Saves a credit card application.
     * If the application does not have an ID, a new one is generated.
     * @param application The application to save.
     * @return The saved application.
     */
    @Override
    public CreditCardApplication save(CreditCardApplication application) {
        if (application.getId() == null) {
            UUID newId = UUID.randomUUID();
            application.setId(newId);
            applications.put(newId, application);
        } else {
            applications.put(application.getId(), application);
        }
        return application;
    }
}
