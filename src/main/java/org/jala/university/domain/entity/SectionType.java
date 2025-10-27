package org.jala.university.domain.entity;

public enum SectionType {
    FORM_DATA("Datos del formulario incompletos."),
    DOCUMENTS("Documentos requeridos no adjuntados."),
    CREDIT_LIMIT("Límite de crédito no seleccionado.");

    private final String defaultMessage;

    SectionType(String defaultMessage) {
        this.defaultMessage = defaultMessage;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
