package org.jala.university.application;

import org.jala.university.domain.entity.User;

/**
 * Manages the user session using a Singleton pattern.
 * This class is final to prevent extension.
 */
public final class SessionManager {

    private static SessionManager instance;
    private User currentUser;

    private SessionManager() {
        // Private constructor to prevent instantiation
    }

    /**
     * Returns the single instance of SessionManager.
     *
     * @return The SessionManager instance.
     */
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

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
