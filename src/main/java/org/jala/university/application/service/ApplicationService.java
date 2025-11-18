package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistence.dao.ApplicationDAO;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing and filtering credit card applications.
 */
@Service
public class ApplicationService {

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
    public List<CreditCardApplication> getApplicationsByUserId(final UUID userId) throws SQLException {
        return applicationDAO.getApplicationsByUserId(userId);
    }

    /**
     * Filters a list of applications by status and/or date.
     *
     * @param applications The list of applications to filter.
     * @param status       The status to filter by (can be null or empty).
     * @param date         The date to filter by (can be null).
     * @return The filtered list of applications.
     */
    public List<CreditCardApplication> filterApplications(
            final List<CreditCardApplication> applications,
            final String status,
            final LocalDate date) {
        return applications.stream()
                .filter(app -> status == null || status.isEmpty() || app.getStatus().equalsIgnoreCase(status))
                .filter(app -> date == null || app.getCreatedAt().toLocalDate().equals(date))
                .collect(Collectors.toList());
    }
}
