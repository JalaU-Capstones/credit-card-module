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
        User user = User.builder()
                .id(userId)
                .firstName(name) // Use firstName instead of name
                .email(email)
                .build();

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertEquals(name, user.getFirstName()); // Use getFirstName
        assertEquals(email, user.getEmail());
    }

    @Test
    void createUser_withNullFields_shouldStoreNulls() {
        // Arrange
        UUID userId = UUID.randomUUID();

        // Act
        User user = User.builder()
                .id(userId)
                .firstName(null) // Use firstName
                .email(null)
                .build();

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertNull(user.getFirstName()); // Use getFirstName
        assertNull(user.getEmail());
    }

    @Test
    void createUser_withEmptyFields_shouldStoreEmptyValues() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String emptyName = "";
        String emptyEmail = "";

        // Act
        User user = User.builder()
                .id(userId)
                .firstName(emptyName) // Use firstName
                .email(emptyEmail)
                .build();

        // Assert
        assertNotNull(user);
        assertEquals(userId, user.getId());
        assertEquals(emptyName, user.getFirstName()); // Use getFirstName
        assertEquals(emptyEmail, user.getEmail());
    }
}
