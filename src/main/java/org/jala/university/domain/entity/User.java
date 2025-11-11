package org.jala.university.domain.entity;

import java.util.UUID;

/**
 * Represents a user in the system.
 * This class is final to prevent extension.
 */
public final class User {

    private final UUID id;
    private final String name;
    private final String email;

    /**
     * Constructs a new User.
     *
     * @param id    The ID of the user.
     * @param name  The name of the user.
     * @param email The email of the user.
     */
    public User(final UUID id, final String name, final String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    /**
     * Returns the ID of the user.
     * @return The user ID.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the name of the user.
     * @return The user's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the email of the user.
     * @return The user's email.
     */
    public String getEmail() {
        return email;
    }
}
