package org.jala.university.application;

import org.jala.university.domain.entity.Application;
import org.jala.university.infrastructure.persistence.ApplicationDAO;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing credit card applications.
 * This class is final to prevent extension.
 */
public final class ApplicationService {

    private final ApplicationDAO applicationDAO;

    /**
     * Constructs a new ApplicationService.
     *
     * @param applicationDAO The ApplicationDAO to use.
     */
    public ApplicationService(final ApplicationDAO applicationDAO) {
        this.applicationDAO = applicationDAO;
    }

    /**
     * Gets all applications for a specific user.
     *
     * @param userId The user's ID.
     * @return A list of applications.
     * @throws SQLException If there is a database error.
     */
    public List<Application> getApplicationsByUserId(final UUID userId) throws SQLException {
        return applicationDAO.getApplicationsByUserId(userId);
    }
}
