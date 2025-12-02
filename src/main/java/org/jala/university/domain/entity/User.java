package org.jala.university.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.jala.university.domain.enums.UserRole;

/**
 * Represents a user entity in the domain layer.
 * This class is designed for extension and is not final.
 */
@Entity
@Data
@SuperBuilder // Changed to SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
@EqualsAndHashCode(callSuper = true) // Add callSuper = true
public class User extends BaseEntity { // Changed to extend BaseEntity

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column
    private String email;

    @Column
    private String phone;

    /**
     * The first name of the user.
     * This method can be overridden by subclasses if customization is required.
     */
    @Column(name = "first_name")
    private String firstName;

    /**
     * The last name of the user.
     * This method can be overridden by subclasses if customization is required.
     */
    @Column(name = "last_name")
    private String lastName;

    /**
     * The role of the user within the system.
     * This method can be overridden by subclasses if customization is required.
     */
    @Enumerated(EnumType.STRING) // Changed to String for better readability in DB
    private UserRole role;

    // Removed redundant createdAt and updatedAt fields as they are inherited from BaseEntity

    /**
     * Returns the username of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The username.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param username The username to set.
     */
    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * Returns the password of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The password.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the password of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param password The password to set.
     */
    public void setPassword(final String password) {
        this.password = password;
    }

    /**
     * Returns the email of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The email.
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param email The email to set.
     */
    public void setEmail(final String email) {
        this.email = email;
    }

    /**
     * Returns the phone number of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The phone number.
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Sets the phone number of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param phone The phone number to set.
     */
    public void setPhone(final String phone) {
        this.phone = phone;
    }

    /**
     * Returns the first name of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The first name.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the first name of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param firstName The first name to set.
     */
    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    /**
     * Returns the last name of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The last name.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the last name of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param lastName The last name to set.
     */
    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    /**
     * Returns the role of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The user role.
     */
    public UserRole getRole() {
        return role;
    }

    /**
     * Sets the role of the user.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param role The user role to set.
     */
    public void setRole(final UserRole role) {
        this.role = role;
    }
}
