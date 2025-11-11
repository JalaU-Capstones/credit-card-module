package org.jala.university.qa;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.jala.university.application.ApplicationService;
import org.jala.university.domain.entity.Application;
import org.jala.university.domain.entity.User;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/**
 * Functional tests for application status feature.
 * This class is final to prevent extension.
 */
public final class ApplicationStatusTest {

    @Mock
    private ApplicationService applicationService;

    private User testUser;

    /**
     * Sets up the test environment before each test.
     */
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser = new User(UUID.randomUUID(), "Test User", "test@example.com");
    }

    /**
     * Tests retrieving applications for a user.
     * @throws SQLException if a database access error occurs.
     */
    @Test
    void testGetApplicationsForUser() throws SQLException {
        final Application app = new Application(UUID.randomUUID(), LocalDate.now(), "Gold", "Approved", "");
        when(applicationService.getApplicationsByUserId(testUser.getId())).thenReturn(Collections.singletonList(app));

        final List<Application> applications = applicationService.getApplicationsByUserId(testUser.getId());
        assertEquals(1, applications.size());
        assertEquals("Gold", applications.get(0).getCardType());
    }

    /**
     * Tests the case where no applications are found for a user.
     * @throws SQLException if a database access error occurs.
     */
    @Test
    void testNoApplicationsFound() throws SQLException {
        when(applicationService.getApplicationsByUserId(testUser.getId())).thenReturn(Collections.emptyList());

        final List<Application> applications = applicationService.getApplicationsByUserId(testUser.getId());
        assertEquals(0, applications.size());
    }
}
