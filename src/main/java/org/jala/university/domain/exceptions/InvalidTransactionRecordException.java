package org.jala.university.domain.exceptions;

public class InvalidTransactionRecordException extends DomainException {
    public InvalidTransactionRecordException(String message) {
        super(message);
    }
}
