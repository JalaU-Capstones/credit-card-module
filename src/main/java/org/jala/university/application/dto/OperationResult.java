package org.jala.university.application.dto;

/**
 * DTO for representing the result of an operation.
 *
 * @param success True if the operation was successful, false otherwise.
 * @param message A descriptive message about the operation's outcome.
 */
public record OperationResult(boolean success, String message) {
    /**
     * Creates a successful operation result.
     * @return An OperationResult indicating success.
     */
    public static OperationResult success(String message) {
        return new OperationResult(true, message);
    }

    /**
     * Creates a failed operation result with a specific error message.
     * @param message The message describing the failure.
     * @return An OperationResult indicating failure with the given message.
     */
    public static OperationResult failure(String message) {
        return new OperationResult(false, message);
    }
}
