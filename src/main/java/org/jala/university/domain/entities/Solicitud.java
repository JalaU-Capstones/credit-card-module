package org.jala.university.domain.entities;

import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.exceptions.LimiteCreditoExcedidoException;
import org.jala.university.domain.exceptions.SolicitudInvalidaException;
import org.jala.university.domain.valueobjects.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * HU7 - CA1, CA2: Entidad principal de solicitud de tarjeta de crédito.
 * Representa el agregado raíz del dominio de evaluación de solicitudes.
 */
public final class Solicitud {

    private final SolicitudId id;
    private final ClienteId clienteId;
    private final DatosPersonales datosPersonales;
    private final InformacionLaboral informacionLaboral;
    private final InformacionFinanciera informacionFinanciera;
    private final List<Documento> documentos;
    private EstadoSolicitud estado;
    private Money limiteCredito;
    private final Money limiteCreditoMaximo;
    private final LocalDateTime fechaEnvio;
    private Evaluacion evaluacion;

    private static final double CAPACIDAD_PAGO_FACTOR = 0.30;
    private static final int MESES_EN_ANIO = 12;

    private Solicitud(Builder builder) {
        this.id = Objects.requireNonNull(builder.id, "ID no puede ser nulo");
        this.clienteId = Objects.requireNonNull(builder.clienteId, "ClienteId no puede ser nulo");
        this.datosPersonales = Objects.requireNonNull(builder.datosPersonales, "Datos personales requeridos");
        this.informacionLaboral = Objects.requireNonNull(
                builder.informacionLaboral, "Información laboral requerida");
        this.informacionFinanciera = Objects.requireNonNull(
                builder.informacionFinanciera, "Información financiera requerida");
        this.documentos = new ArrayList<>(builder.documentos);
        this.estado = builder.estado;
        this.limiteCreditoMaximo = calcularLimiteCreditoMaximo();
        this.fechaEnvio = builder.fechaEnvio;
    }

    /**
     * HU7 - CA4, CA5: Aprobar solicitud con validación de límite.
     * @param limiteCredito El límite de crédito a aprobar.
     * @param oficialId El ID del oficial que aprueba.
     */
    public void aprobar(Money limiteCredito, OficialId oficialId) {
        validarEstadoParaEvaluacion();
        validarLimiteCredito(limiteCredito);

        this.estado = EstadoSolicitud.APROBADA;
        this.limiteCredito = limiteCredito;
        this.evaluacion = new Evaluacion(
                oficialId,
                LocalDateTime.now(),
                EstadoSolicitud.APROBADA,
                null
        );
    }

    /**
     * HU7 - CA4, CA6: Rechazar solicitud con comentarios.
     * @param comentarios Los comentarios de rechazo.
     * @param oficialId El ID del oficial que rechaza.
     */
    public void rechazar(String comentarios, OficialId oficialId) {
        validarEstadoParaEvaluacion();

        if (comentarios == null || comentarios.trim().isEmpty()) {
            throw new SolicitudInvalidaException("Los comentarios de rechazo son obligatorios");
        }

        this.estado = EstadoSolicitud.RECHAZADA;
        this.evaluacion = new Evaluacion(
                oficialId,
                LocalDateTime.now(),
                EstadoSolicitud.RECHAZADA,
                comentarios
        );
    }

    private void validarLimiteCredito(Money limiteCredito) {
        if (limiteCredito.compareTo(limiteCreditoMaximo) > 0) {
            throw new LimiteCreditoExcedidoException(
                    String.format("El límite de crédito %s excede el máximo permitido %s",
                            limiteCredito, limiteCreditoMaximo)
            );
        }
    }

    private void validarEstadoParaEvaluacion() {
        if (estado != EstadoSolicitud.EN_REVISION) {
            throw new SolicitudInvalidaException(
                    "Solo se pueden evaluar solicitudes en estado 'En Revisión'"
            );
        }
    }

    /**
     * HU7 - CA5: Calcular límite máximo basado en capacidad de pago.
     * @return El límite de crédito máximo calculado.
     */
    private Money calcularLimiteCreditoMaximo() {
        double capacidadPago = informacionFinanciera.calcularCapacidadPago();
        double limiteAnual = capacidadPago * CAPACIDAD_PAGO_FACTOR * MESES_EN_ANIO;
        return new Money(Math.max(0, limiteAnual));
    }

    public boolean estaEnRevision() {
        return estado == EstadoSolicitud.EN_REVISION;
    }

    // Getters
    public SolicitudId getId() {
        return id;
    }
    public ClienteId getClienteId() {
        return clienteId;
    }
    public DatosPersonales getDatosPersonales() {
        return datosPersonales;
    }
    public InformacionLaboral getInformacionLaboral() {
        return informacionLaboral;
    }
    public InformacionFinanciera getInformacionFinanciera() {
        return informacionFinanciera;
    }
    public List<Documento> getDocumentos() {
        return Collections.unmodifiableList(documentos);
    }
    public EstadoSolicitud getEstado() {
        return estado;
    }
    public Money getLimiteCredito() {
        return limiteCredito;
    }
    public Money getLimiteCreditoMaximo() {
        return limiteCreditoMaximo;
    }
    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }
    public Evaluacion getEvaluacion() {
        return evaluacion;
    }

    public static final class Builder {
        private SolicitudId id;
        private ClienteId clienteId;
        private DatosPersonales datosPersonales;
        private InformacionLaboral informacionLaboral;
        private InformacionFinanciera informacionFinanciera;
        private List<Documento> documentos = new ArrayList<>();
        private EstadoSolicitud estado = EstadoSolicitud.EN_REVISION;
        private LocalDateTime fechaEnvio = LocalDateTime.now();

        public Builder id(SolicitudId id) {
            this.id = id;
            return this;
        }

        public Builder clienteId(ClienteId clienteId) {
            this.clienteId = clienteId;
            return this;
        }

        public Builder datosPersonales(DatosPersonales datosPersonales) {
            this.datosPersonales = datosPersonales;
            return this;
        }

        public Builder informacionLaboral(InformacionLaboral informacionLaboral) {
            this.informacionLaboral = informacionLaboral;
            return this;
        }

        public Builder informacionFinanciera(InformacionFinanciera informacionFinanciera) {
            this.informacionFinanciera = informacionFinanciera;
            return this;
        }

        public Builder documentos(List<Documento> documentos) {
            this.documentos = documentos;
            return this;
        }

        public Builder estado(EstadoSolicitud estado) {
            this.estado = estado;
            return this;
        }

        public Builder fechaEnvio(LocalDateTime fechaEnvio) {
            this.fechaEnvio = fechaEnvio;
            return this;
        }

        public Solicitud build() {
            return new Solicitud(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Solicitud solicitud = (Solicitud) o;
        return Objects.equals(id, solicitud.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
