package org.jala.university.application.dto;

public final class InformacionLaboralDto {
    private String empresa;
    private String cargo;
    private int antiguedadMeses;
    private String tipoContrato;
    private String telefonoEmpresa;

    public InformacionLaboralDto() { }

    // Getters y Setters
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
