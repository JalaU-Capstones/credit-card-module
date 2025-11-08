package org.jala.university.application.dto;

/**
 * DTO for representing the result of a validation operation.
 *
 * @param valid True if the validation was successful, false otherwise.
 * @param errorMessage A descriptive error message if validation failed, null otherwise.
 */
public record ValidationResult(boolean valid, String errorMessage) {
    /**
     * Creates a successful validation result.
     * @return A ValidationResult indicating success.
     */
    public static ValidationResult success() {
        return new ValidationResult(true, null);
    }

    /**
     * Creates a failed validation result with a specific error message.
     * @param errorMessage The message describing the validation failure.
     * @return A ValidationResult indicating failure with the given message.
     */
    public static ValidationResult failure(String errorMessage) {
        return new ValidationResult(false, errorMessage);
    }
}
