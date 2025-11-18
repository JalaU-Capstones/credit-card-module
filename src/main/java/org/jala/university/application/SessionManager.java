package org.jala.university.application;

import org.jala.university.domain.entity.User;
import org.springframework.stereotype.Component;
// import org.springframework.web.context.annotation.SessionScope; // Removed as per instructions

/**
 * Manages the user session.
 */
@Component
// @SessionScope // Commented out as per instructions
public class SessionManager {

    private User currentUser;

    /**
     * Returns the current user.
     * @return The current user.
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Sets the current user.
     * @param user The user to set as current.
     */
    public void setCurrentUser(final User user) {
        this.currentUser = user;
    }

    /**
     * Checks if a user is authenticated.
     * @return true if a user is authenticated, false otherwise.
     */
    public boolean isUserAuthenticated() {
        return currentUser != null;
    }

    /**
     * Logs out the current user.
     */
    public void logout() {
        currentUser = null;
    }
}
