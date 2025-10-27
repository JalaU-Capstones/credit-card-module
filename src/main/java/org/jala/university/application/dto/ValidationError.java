package org.jala.university.application.dto;

import org.jala.university.domain.entity.SectionType;

public final class ValidationError {
    private final SectionType section;
    private final String message;

    public ValidationError(SectionType section, String message) {
        this.section = section;
        this.message = message;
    }

    public SectionType getSection() {
        return section;
    }

    public String getMessage() {
        if (message != null && !message.isEmpty()) {
            return message;
        }
        return section.getDefaultMessage();
    }
}
