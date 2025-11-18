package org.jala.university.application.dto;

/**
 * DTO que representa un recibo de transacción.
 */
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
     * Obtiene el ID de la transacción.
     *
     * @return ID de la transacción
     */
    public Long getId() {
        return id;
    }

    /**
     * Obtiene el nombre del comercio o tienda.
     *
     * @return Nombre del comercio
     */
    public String getComercio() {
        return comercio;
    }

    /**
     * Obtiene el monto de la transacción.
     *
     * @return Monto de la transacción
     */
    public double getMonto() {
        return monto;
    }

    /**
     * Obtiene la fecha y hora de la transacción.
     *
     * @return Fecha de la transacción en formato String
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * Obtiene el estado de la transacción.
     *
     * @return Estado de la transacción (por ejemplo, APROBADA, RECHAZADA)
     */
    public String getEstado() {
        return estado;
    }

    /**
     * Crea un nuevo builder para construir un {@link ReceiptDTO}.
     *
     * @return Instancia del builder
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
         * Establece el ID de la transacción.
         *
         * @param id ID de la transacción
         * @return Esta instancia del builder
         */
        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        /**
         * Establece el comercio de la transacción.
         *
         * @param comercio Nombre del comercio
         * @return Esta instancia del builder
         */
        public Builder comercio(String comercio) {
            this.comercio = comercio;
            return this;
        }

        /**
         * Establece el monto de la transacción.
         *
         * @param monto Monto de la transacción
         * @return Esta instancia del builder
         */
        public Builder monto(double monto) {
            this.monto = monto;
            return this;
        }

        /**
         * Establece la fecha de la transacción.
         *
         * @param fecha Fecha de la transacción
         * @return Esta instancia del builder
         */
        public Builder fecha(String fecha) {
            this.fecha = fecha;
            return this;
        }

        /**
         * Establece el estado de la transacción.
         *
         * @param estado Estado de la transacción
         * @return Esta instancia del builder
         */
        public Builder estado(String estado) {
            this.estado = estado;
            return this;
        }

        /**
         * Construye el {@link ReceiptDTO} a partir de los valores proporcionados.
         *
         * @return Nueva instancia de {@link ReceiptDTO}
         */
        public ReceiptDTO build() {
            return new ReceiptDTO(this);
        }
    }
}
