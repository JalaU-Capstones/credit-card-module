package org.jala.university.application.validation;

import org.jala.university.domain.enums.SectionType;

/**
 * DTO for representing a validation error.
 *
 * @param section The section where the error occurred.
 * @param message A descriptive message about the error.
 */
public record ValidationError(SectionType section, String message) {
    public String getMessage() {
        if (message != null && !message.isEmpty()) {
            return message;
        }
        return section.getDefaultMessage();
    }
}
