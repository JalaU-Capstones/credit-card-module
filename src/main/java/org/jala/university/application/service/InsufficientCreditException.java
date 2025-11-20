package org.jala.university.application.service;

public class InsufficientCreditException extends Exception {
    public InsufficientCreditException(String message) {
        super(message);
    }
}
