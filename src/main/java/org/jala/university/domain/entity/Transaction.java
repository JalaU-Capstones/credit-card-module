package org.jala.university.domain.entity;

import org.jala.university.domain.enums.TransactionStatus;

public final class Transaction {

    private Long id;
    private String tipo;
    private double monto;
    private String comercio;
    private String fechaHora;
    private TransactionStatus estado;
    private String ultimos4;
    private UserAccount usuario;

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getMonto() {
        return monto;
    }
    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getComercio() {
        return comercio;
    }
    public void setComercio(String comercio) {
        this.comercio = comercio;
    }

    public String getFechaHora() {
        return fechaHora;
    }
    public void setFechaHora(String fechaHora) {
        this.fechaHora = fechaHora;
    }

    public TransactionStatus getEstado() {
        return estado;
    }
    public void setEstado(TransactionStatus estado) {
        this.estado = estado;
    }

    public String getUltimos4() {
        return ultimos4;
    }
    public void setUltimos4(String ultimos4) {
        this.ultimos4 = ultimos4;
    }

    public UserAccount getUsuario() {
        return usuario;
    }
    public void setUsuario(UserAccount usuario) {
        this.usuario = usuario;
    }

    public boolean esAprobada() {
        return estado == TransactionStatus.APROBADA;
    }
}
