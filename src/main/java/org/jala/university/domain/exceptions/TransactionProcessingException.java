package org.jala.university.domain.exceptions;

/**
 * Excepción lanzada cuando ocurre un error durante el procesamiento de transacciones.
 * <p>
 * Esta excepción se utiliza para errores en el procesamiento de compras, pagos,
 * transferencias u otras operaciones financieras con tarjetas de crédito.
 * </p>
 */
public class TransactionProcessingException extends RuntimeException {

    /**
     * Construye una nueva excepción sin mensaje de detalle.
     */
    public TransactionProcessingException() {
        super();
    }

    /**
     * Construye una nueva excepción con el mensaje de detalle especificado.
     *
     * @param message el mensaje de detalle
     */
    public TransactionProcessingException(String message) {
        super(message);
    }

    /**
     * Construye una nueva excepción con el mensaje de detalle y causa especificados.
     *
     * @param message el mensaje de detalle
     * @param cause la causa de la excepción
     */
    public TransactionProcessingException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Construye una nueva excepción con la causa especificada.
     *
     * @param cause la causa de la excepción
     */
    public TransactionProcessingException(Throwable cause) {
        super(cause);
    }
}
