package org.jala.university.domain.exceptions;

public class InsufficientCreditException extends Exception {
    public InsufficientCreditException(String message) {
        super(message);
    }
}
