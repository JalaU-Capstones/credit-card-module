package org.jala.university.infrastructure.persistence;

import org.jala.university.domain.entity.Application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Data Access Object for handling application data.
 * This class is final to prevent extension.
 */
public final class ApplicationDAO {

    private final Connection connection;

    /**
     * Constructs a new ApplicationDAO.
     *
     * @param connection The database connection.
     */
    public ApplicationDAO(final Connection connection) {
        this.connection = connection;
    }

    /**
     * Retrieves a list of applications for a given user.
     *
     * @param userId The ID of the user.
     * @return A list of applications.
     * @throws SQLException if a database access error occurs.
     */
    public List<Application> getApplicationsByUserId(final UUID userId) throws SQLException {
        final List<Application> applications = new ArrayList<>();
        final String query = "SELECT id, submission_date, card_type, status, comments "
                + "FROM applications WHERE user_id = ?";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setObject(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    final Application application = new Application(
                            (UUID) resultSet.getObject("id"),
                            resultSet.getDate("submission_date").toLocalDate(),
                            resultSet.getString("card_type"),
                            resultSet.getString("status"),
                            resultSet.getString("comments"));
                    applications.add(application);
                }
            }
        }
        return applications;
    }
}
