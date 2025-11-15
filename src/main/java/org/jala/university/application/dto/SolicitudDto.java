package org.jala.university.application.dto;

import java.time.LocalDateTime;
import java.util.List;

public final class SolicitudDto {

    private String id;
    private String clienteId;
    private String nombreCliente;
    private String estado;
    private List<AttachedDocumentDto> documentos;
    private double limiteCredito;
    private double limiteCreditoMaximo;
    private LocalDateTime fechaEnvio;
    private EvaluacionDto evaluacion;

    // Fields from DatosPersonalesDto
    private String nombres;
    private String apellidos;
    private String dni;
    private String telefono;
    private String email;
    private String direccion;

    // Fields from InformacionFinancieraDto
    private double ingresoMensual;
    private double egresoMensual;
    private double otrosIngresos;
    private boolean tieneDeudasActuales;
    private double montoDeudasActuales;
    private double capacidadPago;

    // Fields from InformacionLaboralDto
    private String empresa;
    private String cargo;
    private int antiguedadMeses;
    private String tipoContrato;
    private String telefonoEmpresa;

    public SolicitudDto() { }

    // Getters and Setters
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

    public List<AttachedDocumentDto> getDocumentos() {
        return documentos;
    }

    public void setDocumentos(List<AttachedDocumentDto> documentos) {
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

    // Getters and Setters for DatosPersonalesDto fields
    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    // Getters and Setters for InformacionFinancieraDto fields
    public double getIngresoMensual() {
        return ingresoMensual;
    }

    public void setIngresoMensual(double ingresoMensual) {
        this.ingresoMensual = ingresoMensual;
    }

    public double getEgresoMensual() {
        return egresoMensual;
    }

    public void setEgresoMensual(double egresoMensual) {
        this.egresoMensual = egresoMensual;
    }

    public double getOtrosIngresos() {
        return otrosIngresos;
    }

    public void setOtrosIngresos(double otrosIngresos) {
        this.otrosIngresos = otrosIngresos;
    }

    public boolean isTieneDeudasActuales() {
        return tieneDeudasActuales;
    }

    public void setTieneDeudasActuales(boolean tieneDeudasActuales) {
        this.tieneDeudasActuales = tieneDeudasActuales;
    }

    public double getMontoDeudasActuales() {
        return montoDeudasActuales;
    }

    public void setMontoDeudasActuales(double montoDeudasActuales) {
        this.montoDeudasActuales = montoDeudasActuales;
    }

    public double getCapacidadPago() {
        return capacidadPago;
    }

    public void setCapacidadPago(double capacidadPago) {
        this.capacidadPago = capacidadPago;
    }

    // Getters and Setters for InformacionLaboralDto fields
    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public int getAntiguedadMeses() {
        return antiguedadMeses;
    }

    public void setAntiguedadMeses(int antiguedadMeses) {
        this.antiguedadMeses = antiguedadMeses;
    }

    public String getTipoContrato() {
        return tipoContrato;
    }

    public void setTipoContrato(String tipoContrato) {
        this.tipoContrato = tipoContrato;
    }

    public String getTelefonoEmpresa() {
        return telefonoEmpresa;
    }

    public void setTelefonoEmpresa(String telefonoEmpresa) {
        this.telefonoEmpresa = telefonoEmpresa;
    }
}
