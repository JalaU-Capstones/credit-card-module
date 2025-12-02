package org.jala.university.domain.exceptions;

/**
 * Excepción lanzada cuando se detecta una tarjeta inválida para una operación.
 * <p>
 * Esta excepción se utiliza cuando una tarjeta no existe, está inactiva,
 * bloqueada, expirada o no es válida para la operación solicitada.
 * </p>
 */
public class InvalidCardException extends RuntimeException {

    /**
     * Construye una nueva excepción sin mensaje de detalle.
     */
    public InvalidCardException() {
        super();
    }

    /**
     * Construye una nueva excepción con el mensaje de detalle especificado.
     *
     * @param message el mensaje de detalle
     */
    public InvalidCardException(String message) {
        super(message);
    }

    /**
     * Construye una nueva excepción con el mensaje de detalle y causa especificados.
     *
     * @param message el mensaje de detalle
     * @param cause la causa de la excepción
     */
    public InvalidCardException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Construye una nueva excepción con la causa especificada.
     *
     * @param cause la causa de la excepción
     */
    public InvalidCardException(Throwable cause) {
        super(cause);
    }
}
