package org.jala.university.domain.entity;

import java.util.UUID;

/**
 * Represents a user in the system.
 */
public final class User extends BaseEntity { // Extend BaseEntity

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
        super.setId(id); // Set ID using BaseEntity's setter
        this.name = name;
        this.email = email;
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
