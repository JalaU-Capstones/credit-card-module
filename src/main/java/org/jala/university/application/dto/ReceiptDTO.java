package org.jala.university.application.dto;

public final class ReceiptDTO {

    private final String numeroTransaccion;
    private final String tipo;
    private final double monto;
    private final String fechaHora;
    private final String comercio;
    private final String tarjeta;
    private final String estado;
    private final String nombreTitular;
    private final String hash;

    private ReceiptDTO(Builder builder) {
        this.numeroTransaccion = builder.numeroTransaccion;
        this.tipo = builder.tipo;
        this.monto = builder.monto;
        this.fechaHora = builder.fechaHora;
        this.comercio = builder.comercio;
        this.tarjeta = builder.tarjeta;
        this.estado = builder.estado;
        this.nombreTitular = builder.nombreTitular;
        this.hash = builder.hash;
    }

    public static final class Builder {

        private String numeroTransaccion;
        private String tipo;
        private double monto;
        private String fechaHora;
        private String comercio;
        private String tarjeta;
        private String estado;
        private String nombreTitular;
        private String hash;

        public Builder numeroTransaccion(String value) {
            this.numeroTransaccion = value;
            return this;
        }

        public Builder tipo(String value) {
            this.tipo = value;
            return this;
        }

        public Builder monto(double value) {
            this.monto = value;
            return this;
        }

        public Builder fechaHora(String value) {
            this.fechaHora = value;
            return this;
        }

        public Builder comercio(String value) {
            this.comercio = value;
            return this;
        }

        public Builder tarjeta(String value) {
            this.tarjeta = value;
            return this;
        }

        public Builder estado(String value) {
            this.estado = value;
            return this;
        }

        public Builder nombreTitular(String value) {
            this.nombreTitular = value;
            return this;
        }

        public Builder hash(String value) {
            this.hash = value;
            return this;
        }

        public ReceiptDTO build() {
            return new ReceiptDTO(this);
        }
    }

    public String getNumeroTransaccion() {
        return numeroTransaccion;
    }
    public String getTipo() {
        return tipo;
    }
    public double getMonto() {
        return monto;
    }
    public String getFechaHora() {
        return fechaHora;
    }
    public String getComercio() {
        return comercio;
    }
    public String getTarjeta() {
        return tarjeta;
    }
    public String getEstado() {
        return estado;
    }
    public String getNombreTitular() {
        return nombreTitular;
    }
    public String getHash() {
        return hash;
    }
}
