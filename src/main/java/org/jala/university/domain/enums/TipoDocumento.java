package org.jala.university.domain.enums;

/**
 * HU7 - CA3: Tipos de documentos requeridos.
 */
public enum TipoDocumento {
    IDENTIFICACION("Identificación", true),
    COMPROBANTE_INGRESOS("Comprobante de Ingresos", true),
    REPORTE_RIESGO("Reporte de Centrales de Riesgo", false),
    OTROS("Otros", false);

    private final String descripcion;
    private final boolean obligatorio;

    TipoDocumento(String descripcion, boolean obligatorio) {
        this.descripcion = descripcion;
        this.obligatorio = obligatorio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isObligatorio() {
        return obligatorio;
    }
}
