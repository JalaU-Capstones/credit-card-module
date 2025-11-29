package org.jala.university.domain.entity;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Unit tests for the {@link User} entity.
 */
public class UserTest {

    @Test
    void createUser_withValidData_shouldCreateUserSuccessfully() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String name = "TestUser";
        String email = "test@example.com";

        // Act
        User user = new User(userId, name, email);

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertEquals(name, user.getName());
        assertEquals(email, user.getEmail());
    }

    @Test
    void createUser_withNullFields_shouldStoreNulls() {
        // Arrange
        UUID userId = UUID.randomUUID();

        // Act
        User user = new User(userId, null, null);

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
    }

    @Test
    void createUser_withEmptyFields_shouldStoreEmptyValues() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String emptyName = "";
        String emptyEmail = "";

        // Act
        User user = new User(userId, emptyName, emptyEmail);

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertEquals(emptyName, user.getName());
        assertEquals(emptyEmail, user.getEmail());
    }
}
