package org.jala.university.application.dto;

public final class InformacionFinancieraDto {
    private double ingresoMensual;
    private double egresoMensual;
    private double otrosIngresos;
    private boolean tieneDeudasActuales;
    private double montoDeudasActuales;
    private double capacidadPago;

    public InformacionFinancieraDto() { }

    // Getters y Setters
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
}
