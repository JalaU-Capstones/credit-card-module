package org.jala.university.domain.exceptions;

/**
 * HU7 - CA5: Excepción cuando límite excede el máximo.
 */
public class LimiteCreditoExcedidoException extends DomainException {
    public LimiteCreditoExcedidoException(String message) {
        super(message);
    }
}
