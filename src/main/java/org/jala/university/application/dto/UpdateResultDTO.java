package org.jala.university.application.dto;

/**
 * DTO for representing the result of an update operation.
 *
 * @param success True if the operation was successful, false otherwise.
 * @param message A descriptive message about the operation's outcome.
 */
public record UpdateResultDTO(boolean success, String message) {
}
