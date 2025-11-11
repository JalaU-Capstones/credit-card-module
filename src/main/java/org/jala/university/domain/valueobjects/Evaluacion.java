package org.jala.university.domain.valueobjects;

import org.jala.university.domain.enums.EstadoSolicitud;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * HU7 - CA7: Value Object para evaluación de solicitud.
 */
public final class Evaluacion {

    private final OficialId oficialId;
    private final LocalDateTime fechaEvaluacion;
    private final EstadoSolicitud resultado;
    private final String comentarios;

    public Evaluacion(OficialId oficialId, LocalDateTime fechaEvaluacion,
                      EstadoSolicitud resultado, String comentarios) {
        this.oficialId = Objects.requireNonNull(oficialId, "Oficial ID requerido");
        this.fechaEvaluacion = Objects.requireNonNull(fechaEvaluacion, "Fecha requerida");
        this.resultado = Objects.requireNonNull(resultado, "Resultado requerido");
        this.comentarios = comentarios;
    }

    public OficialId getOficialId() {
        return oficialId;
    }

    public LocalDateTime getFechaEvaluacion() {
        return fechaEvaluacion;
    }

    public EstadoSolicitud getResultado() {
        return resultado;
    }

    public String getComentarios() {
        return comentarios;
    }
}
