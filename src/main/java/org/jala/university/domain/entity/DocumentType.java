package org.jala.university.domain.entity;

/**
 * Enumerates the different types of documents that can be attached to a credit card application.
 * These types categorize the purpose or content of the document.
 */
public enum DocumentType {
    /**
     * Represents an identification document, such as a national ID card or passport.
     */
    IDENTIFICACION,
    /**
     * Represents a proof of income document, such as a pay stub or bank statement.
     */
    COMPROBANTE_INGRESOS,
    /**
     * Represents a credit report document from a credit bureau.
     */
    REPORTE_CENTRAL_RIESGO
}
