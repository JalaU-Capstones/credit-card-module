package org.jala.university.domain.exceptions;

/**
 * HU7 - CA9: Excepción de acceso denegado.
 */
public class AccesoDenegadoException extends DomainException {
    public AccesoDenegadoException(String message) {
        super(message);
    }
}
