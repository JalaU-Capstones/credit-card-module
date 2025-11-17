package org.jala.university.application.exception;

public class PurchaseProcessingException extends RuntimeException {
    public PurchaseProcessingException(String message) {
        super(message);
    }

    public PurchaseProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
