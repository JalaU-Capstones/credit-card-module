package org.jala.university.domain.enums;

/**
 * Enum que define los tipos de operaciones que pueden ser auditadas en el sistema.
 * <p>
 * Cada constante representa una acción significativa realizada dentro del módulo
 * de tarjetas de crédito, permitiendo un registro detallado para auditoría.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
public enum OperationType {
    /**
     * Operación de creación de una nueva solicitud de tarjeta de crédito.
     */
    CREAR_SOLICITUD,
    /**
     * Operación de actualización de una solicitud de tarjeta de crédito existente.
     */
    ACTUALIZAR_SOLICITUD,
    /**
     * Operación de evaluación de una solicitud de tarjeta de crédito.
     */
    EVALUAR_SOLICITUD,
    /**
     * Operación de procesamiento de una compra realizada con tarjeta de crédito.
     */
    PROCESAR_COMPRA,
    /**
     * Operación de generación de un recibo para una transacción o evento.
     */
    GENERAR_RECIBO,
    /**
     * Operación de consulta del historial de una tarjeta de crédito o solicitud.
     */
    CONSULTAR_HISTORIAL,

    // Constantes para el formulario
    /**
     * Indica que el formulario de solicitud ha sido inicializado.
     */
    FORM_INITIALIZED,
    /**
     * Indica que el temporizador del formulario ha sido iniciado.
     */
    FORM_TIMER_STARTED,
    /**
     * Indica que el tiempo límite del formulario ha expirado.
     */
    FORM_TIMEOUT,
    /**
     * Indica que el formulario de solicitud ha sido cancelado.
     */
    FORM_CANCELLED,
    /**
     * Indica que la validación del formulario ha sido exitosa.
     */
    FORM_VALIDATION_SUCCESSFUL,

    // Constantes para validaciones
    /**
     * Indica que el ingreso total ha sido recalculado.
     */
    TOTAL_INCOME_RECALCULATED,
    /**
     * Indica un error al parsear un valor a Double.
     */
    DOUBLE_PARSE_ERROR,
    /**
     * Indica que se mostró una alerta de validación.
     */
    VALIDATION_ALERT_DISPLAYED,

    // Constantes para aplicaciones
    /**
     * Indica que el envío de la aplicación falló debido a la validación.
     */
    APP_SUBMISSION_FAILED_VALIDATION,
    /**
     * Indica que el envío de la aplicación falló debido a un bloqueo optimista.
     */
    APP_SUBMISSION_FAILED_OPTIMISTIC_LOCK,

    // Constantes para controles de UI
    /**
     * Indica que se hizo clic en el botón de control de límite de crédito.
     */
    CREDIT_LIMIT_CONTROL_BUTTON_CLICKED,
    /**
     * Indica que se hizo clic en el botón de adjuntar documentos.
     */
    ATTACH_DOCUMENTS_BUTTON_CLICKED,
    /**
     * Indica que el límite de crédito ha sido calculado.
     */
    CREDIT_LIMIT_CALCULATED
}
