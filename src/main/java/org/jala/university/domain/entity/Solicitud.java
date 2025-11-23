package org.jala.university.domain.entity;

import java.util.UUID;
import lombok.Getter;

/**
 * Represents a credit card application (solicitud) in the domain layer.
 * This class uses the Builder pattern to facilitate its construction.
 */
@Getter
public final class Solicitud {

    private final UUID id;
    private final UUID userId;
    private final String nombre;
    private final String identificacion;
    private final String correo;
    private final double ingresos;
    private final String ocupacion;
    private final String direccion;
    private final String contacto;

    // Private constructor to force the use of the Builder
    private Solicitud(Builder builder) {
        this.id = (builder.id == null) ? UUID.randomUUID() : builder.id;
        this.userId = builder.userId;
        this.nombre = builder.nombre;
        this.identificacion = builder.identificacion;
        this.correo = builder.correo;
        this.ingresos = builder.ingresos;
        this.ocupacion = builder.ocupacion;
        this.direccion = builder.direccion;
        this.contacto = builder.contacto;
    }

    /**
     * Returns a new instance of the Builder.
     * @return A new Builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * The static nested Builder class.
     */
    public static final class Builder {
        private UUID id;
        private UUID userId;
        private String nombre;
        private String identificacion;
        private String correo;
        private double ingresos;
        private String ocupacion;
        private String direccion;
        private String contacto;

        private Builder() {
        }

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder nombre(String nombre) {
            this.nombre = nombre;
            return this;
        }

        public Builder identificacion(String identificacion) {
            this.identificacion = identificacion;
            return this;
        }

        public Builder correo(String correo) {
            this.correo = correo;
            return this;
        }

        public Builder ingresos(double ingresos) {
            this.ingresos = ingresos;
            return this;
        }

        public Builder ocupacion(String ocupacion) {
            this.ocupacion = ocupacion;
            return this;
        }

        public Builder direccion(String direccion) {
            this.direccion = direccion;
            return this;
        }

        public Builder contacto(String contacto) {
            this.contacto = contacto;
            return this;
        }

        /**
         * Builds and returns a new Solicitud instance.
         * @return A new instance of Solicitud.
         */
        public Solicitud build() {
            // Here you can add validation for required fields
            return new Solicitud(this);
        }
    }
}
