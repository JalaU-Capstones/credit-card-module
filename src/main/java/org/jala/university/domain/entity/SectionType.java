package org.jala.university.domain.entity;

/**
 * Enumerates the different sections of a credit card application form.
 * Each section type is associated with a default message that can be used
 * for validation feedback when a section is incomplete or invalid.
 */
public enum SectionType {
    /**
     * Represents the basic form data section of the application.
     * Default message: "Datos del formulario incompletos."
     */
    FORM_DATA("Datos del formulario incompletos."),
    /**
     * Represents the documents attachment section of the application.
     * Default message: "Documentos requeridos no adjuntados."
     */
    DOCUMENTS("Documentos requeridos no adjuntados."),
    /**
     * Represents the credit limit selection/calculation section of the application.
     * Default message: "Límite de crédito no seleccionado."
     */
    CREDIT_LIMIT("Límite de crédito no seleccionado.");

    private final String defaultMessage;

    /**
     * Constructs a {@code SectionType} with a default message.
     *
     * @param defaultMessage The default message associated with this section type.
     */
    SectionType(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    /**
     * Retrieves the default message for this section type.
     *
     * @return The default message string.
     */
    public String getDefaultMessage() {
        return defaultMessage;
    }
}
