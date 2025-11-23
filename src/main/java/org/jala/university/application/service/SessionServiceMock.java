package org.jala.university.application.service;

import java.util.UUID;

public final class SessionServiceMock implements SessionService {
    private UUID currentUserId;

    public SessionServiceMock(UserService userService) {
        // El userService ya no es necesario aquí, pero se mantiene por si se necesita en el futuro.
    }

    @Override
    public void setCurrentUserId(UUID userId) {
        this.currentUserId = userId;
    }

    @Override
    public UUID getCurrentUserId() {
        return this.currentUserId;
    }

    @Override
    public void clearSession() {
        this.currentUserId = null;
    }
}
