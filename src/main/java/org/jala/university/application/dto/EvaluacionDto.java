package org.jala.university.application.dto;

import java.time.LocalDateTime;

public final class EvaluacionDto {
    private String oficialId;
    private LocalDateTime fechaEvaluacion;
    private String resultado;
    private String comentarios;

    public EvaluacionDto() { }

    // Getters y Setters
    public String getOficialId() {
        return oficialId;
    }

    public void setOficialId(String oficialId) {
        this.oficialId = oficialId;
    }

    public LocalDateTime getFechaEvaluacion() {
        return fechaEvaluacion;
    }

    public void setFechaEvaluacion(LocalDateTime fechaEvaluacion) {
        this.fechaEvaluacion = fechaEvaluacion;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }
}
