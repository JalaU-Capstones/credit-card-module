package org.jala.university.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class SolicitudDto {

    private String id;
    private String clienteId;
    private String nombreCliente;
    private String estado;
    private DatosPersonalesDto datosPersonales;
    private InformacionLaboralDto informacionLaboral;
    private InformacionFinancieraDto informacionFinanciera;
    private List<DocumentoDto> documentos;
    private double limiteCredito;
    private double limiteCreditoMaximo;
    private LocalDateTime fechaEnvio;
    private EvaluacionDto evaluacion;

    public SolicitudDto() { }

    // Getters y Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClienteId() {
        return clienteId;
    }

    public void setClienteId(String clienteId) {
        this.clienteId = clienteId;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public DatosPersonalesDto getDatosPersonales() {
        return datosPersonales;
    }

    public void setDatosPersonales(DatosPersonalesDto datosPersonales) {
        this.datosPersonales = datosPersonales;
    }

    public InformacionLaboralDto getInformacionLaboral() {
        return informacionLaboral;
    }

    public void setInformacionLaboral(InformacionLaboralDto informacionLaboral) {
        this.informacionLaboral = informacionLaboral;
    }

    public InformacionFinancieraDto getInformacionFinanciera() {
        return informacionFinanciera;
    }

    public void setInformacionFinanciera(InformacionFinancieraDto informacionFinanciera) {
        this.informacionFinanciera = informacionFinanciera;
    }



    public List<DocumentoDto> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<DocumentoDto> documentos) {
        this.documentos = documentos;
    }

    public double getLimiteCredito() {
        return limiteCredito;
    }

    public void setLimiteCredito(double limiteCredito) {
        this.limiteCredito = limiteCredito;
    }

    public double getLimiteCreditoMaximo() {
        return limiteCreditoMaximo;
    }

    public void setLimiteCreditoMaximo(double limiteCreditoMaximo) {
        this.limiteCreditoMaximo = limiteCreditoMaximo;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public EvaluacionDto getEvaluacion() {
        return evaluacion;
    }

    public void setEvaluacion(EvaluacionDto evaluacion) {
        this.evaluacion = evaluacion;
    }
}
