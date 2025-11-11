package org.jala.university.application;

import org.jala.university.domain.entity.Application;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for filtering applications.
 * This class is final to prevent extension.
 */
public final class ApplicationFilterService {

    /**
     * Private constructor to prevent instantiation.
     */
    public ApplicationFilterService() {
    }

    /**
     * Filters a list of applications by status and/or date.
     *
     * @param applications The list of applications to filter.
     * @param status       The status to filter by (can be null).
     * @param date         The date to filter by (can be null).
     * @return The filtered list of applications.
     */
    public List<Application> filterApplications(
            final List<Application> applications,
            final String status,
            final LocalDate date) {
        return applications.stream()
                .filter(app -> status == null || app.getStatus().equalsIgnoreCase(status))
                .filter(app -> date == null || app.getSubmissionDate().equals(date))
                .collect(Collectors.toList());
    }
}
