package org.jala.university.presentation.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public final class CurrentUser {
    private UUID userId;

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public void clearUser() {
        this.userId = null;
    }

    public boolean isLoggedIn() {
        return userId != null;
    }
}
