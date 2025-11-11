package org.jala.university.application.dto;

public final class EvaluacionRequestDto {

    private String solicitudId;
    private String oficialId;
    private double limiteCredito;
    private String comentarios;

    public EvaluacionRequestDto() { }

    public EvaluacionRequestDto(String solicitudId, String oficialId) {
        this.solicitudId = solicitudId;
        this.oficialId = oficialId;
    }

    // Getters y Setters
    public String getSolicitudId() {
        return solicitudId;
    }

    public void setSolicitudId(String solicitudId) {
        this.solicitudId = solicitudId;
    }

    public String getOficialId() {
        return oficialId;
    }

    public void setOficialId(String oficialId) {
        this.oficialId = oficialId;
    }

    public double getLimiteCredito() {
        return limiteCredito;
    }

    public void setLimiteCredito(double limiteCredito) {
        this.limiteCredito = limiteCredito;
    }

    public String getComentarios() {
        return comentarios;
    }

    public void setComentarios(String comentarios) {
        this.comentarios = comentarios;
    }
}
