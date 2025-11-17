package org.jala.university.application.dto;

public final class ReceiptDTO {

    private final Long id;
    private final String comercio;
    private final double monto;
    private final String fecha;
    private final String estado;

    private ReceiptDTO(Builder builder) {
        this.id = builder.id;
        this.comercio = builder.comercio;
        this.monto = builder.monto;
        this.fecha = builder.fecha;
        this.estado = builder.estado;
    }

    /**
     * @return the ID of the transaction
     */
    public Long getId() {
        return id;
    }

    /**
     * @return the name of the commerce/store
     */
    public String getComercio() {
        return comercio;
    }

    /**
     * @return the amount of the transaction
     */
    public double getMonto() {
        return monto;
    }

    /**
     * @return the date and time of the transaction
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * @return the status of the transaction (e.g., APROBADA, RECHAZADA)
     */
    public String getEstado() {
        return estado;
    }

    /**
     * @return a new Builder instance for creating ReceiptDTO
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder para crear instancias de {@link ReceiptDTO}.
     */
    public static final class Builder {

        private Long id;
        private String comercio;
        private double monto;
        private String fecha;
        private String estado;

        /**
         * @param id the transaction ID
         * @return this Builder instance
         */
        public Builder id(Long id) {
            this.id = id; return this;
        }

        /**
         * @param comercio the name of the commerce/store
         * @return this Builder instance
         */
        public Builder comercio(String comercio) {
            this.comercio = comercio; return this;
        }

        /**
         * @param monto the amount of the transaction
         * @return this Builder instance
         */
        public Builder monto(double monto) {
            this.monto = monto; return this;
        }

        /**
         * @param fecha the date and time of the transaction
         * @return this Builder instance
         */
        public Builder fecha(String fecha) {
            this.fecha = fecha; return this;
        }

        /**
         * @param estado the status of the transaction
         * @return this Builder instance
         */
        public Builder estado(String estado) {
            this.estado = estado; return this;
        }

        /**
         * @return a new ReceiptDTO instance built from this Builder
         */
        public ReceiptDTO build() {
            return new ReceiptDTO(this);
        }
    }
}
