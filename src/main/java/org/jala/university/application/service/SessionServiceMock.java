package org.jala.university.application.service;

import org.jala.university.domain.entity.User; // Importar la clase User
import java.util.UUID;

/**
 * Mock implementation of the SessionService for development and testing purposes.
 * This class is final because it is not designed for extension.
 */
public final class SessionServiceMock implements SessionService {

    private UUID currentUserId;
    private final UserService userService;

    /**
     * Constructs a new SessionServiceMock.
     * This mock manages session state in-memory and requires a UserService.
     *
     * @param userService The user service dependency.
     */
    public SessionServiceMock(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UUID getCurrentUserId() {
        return currentUserId;
    }

    @Override
    public void setCurrentUserId(UUID userId) {
        this.currentUserId = userId;
    }

    @Override
    public void clearSession() {
        this.currentUserId = null;
    }

    @Override
    public void createSessionFor(User user) {
        // En un mock, simplemente establecemos el ID del usuario.
        // En una implementación real, podríamos almacenar el objeto User completo o más detalles de la sesión.
        this.currentUserId = user.getId();
    }
}
