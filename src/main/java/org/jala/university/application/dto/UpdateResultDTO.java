package org.jala.university.application.dto;

public final class UpdateResultDTO {
    private final boolean success;
    private final String message;

    public UpdateResultDTO(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}
