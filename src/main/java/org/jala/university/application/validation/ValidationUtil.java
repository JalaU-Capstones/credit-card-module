package org.jala.university.application.validation;

import java.util.regex.Pattern;

/**
 * Utility class for common validation methods.
 * This class provides static methods to validate various data formats.
 */
public final class ValidationUtil {

    private static final String NAME_REGEX = "[A-Za-zÁÉÍÓÚáéíóúñÑ ]+";
    private static final String IDENTIFICATION_REGEX = "\\d{6,10}"; // example: 6-10 digits
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    private ValidationUtil() {
        // Private constructor to prevent instantiation
    }

    /**
     * Validates if a given string is a valid name.
     *
     * @param name The string to validate.
     * @return {@code true} if the name is valid, {@code false} otherwise.
     */
    public static boolean isValidName(final String name) {
        return name != null && name.matches(NAME_REGEX);
    }

    /**
     * Validates if a given string is a valid identification number.
     *
     * @param id The string to validate.
     * @return {@code true} if the identification is valid, {@code false} otherwise.
     */
    public static boolean isValidIdentification(final String id) {
        return id != null && id.matches(IDENTIFICATION_REGEX);
    }

    /**
     * Validates if a given string is a valid email address.
     *
     * @param email The string to validate.
     * @return {@code true} if the email is valid, {@code false} otherwise.
     */
    public static boolean isValidEmail(final String email) {
        return email != null && Pattern.matches(EMAIL_REGEX, email);
    }

    /**
     * Validates if a given string represents a valid positive income.
     *
     * @param income The string to validate.
     * @return {@code true} if the income is valid (a non-negative double), {@code false} otherwise.
     */
    public static boolean isValidIncome(final String income) {
        try {
            double val = Double.parseDouble(income);
            return val >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
