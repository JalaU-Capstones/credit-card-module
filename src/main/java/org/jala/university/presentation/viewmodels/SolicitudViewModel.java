package org.jala.university.presentation.viewmodels;

import org.jala.university.application.dto.SolicitudDto;
import javafx.beans.property.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ViewModel para la vista de solicitudes.
 */
public final class SolicitudViewModel {

    private final StringProperty id;
    private final StringProperty nombreCliente;
    private final StringProperty estado;
    private final StringProperty fechaEnvioFormateada;

    // Datos personales
    private final StringProperty dni;
    private final StringProperty email;
    private final StringProperty telefono;
    private final StringProperty direccion;

    // Información laboral
    private final StringProperty empresa;
    private final StringProperty cargo;
    private final IntegerProperty antiguedadMeses;
    private final StringProperty tipoContrato;

    // Información financiera
    private final DoubleProperty ingresoMensual;
    private final DoubleProperty egresoMensual;
    private final DoubleProperty otrosIngresos;
    private final DoubleProperty capacidadPago;
    private final DoubleProperty limiteCreditoMaximo;

    // Documentos
    private final List<String> documentos;

    private SolicitudViewModel(SolicitudDto dto) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        this.id = new SimpleStringProperty(dto.getId());
        this.nombreCliente = new SimpleStringProperty(dto.getNombreCliente());
        this.estado = new SimpleStringProperty(dto.getEstado());
        this.fechaEnvioFormateada = new SimpleStringProperty(dto.getFechaEnvio().format(formatter));

        // Datos personales
        this.dni = new SimpleStringProperty(dto.getDatosPersonales().getDni());
        this.email = new SimpleStringProperty(dto.getDatosPersonales().getEmail());
        this.telefono = new SimpleStringProperty(dto.getDatosPersonales().getTelefono());
        this.direccion = new SimpleStringProperty(dto.getDatosPersonales().getDireccion());

        // Información laboral
        this.empresa = new SimpleStringProperty(dto.getInformacionLaboral().getEmpresa());
        this.cargo = new SimpleStringProperty(dto.getInformacionLaboral().getCargo());
        this.antiguedadMeses = new SimpleIntegerProperty(dto.getInformacionLaboral().getAntiguedadMeses());
        this.tipoContrato = new SimpleStringProperty(dto.getInformacionLaboral().getTipoContrato());

        // Información financiera
        this.ingresoMensual = new SimpleDoubleProperty(dto.getInformacionFinanciera().getIngresoMensual());
        this.egresoMensual = new SimpleDoubleProperty(dto.getInformacionFinanciera().getEgresoMensual());
        this.otrosIngresos = new SimpleDoubleProperty(dto.getInformacionFinanciera().getOtrosIngresos());
        this.capacidadPago = new SimpleDoubleProperty(dto.getInformacionFinanciera().getCapacidadPago());
        this.limiteCreditoMaximo = new SimpleDoubleProperty(dto.getLimiteCreditoMaximo());

        // Documentos
        this.documentos = dto.getDocumentos().stream()
                .map(doc -> doc.getTipo() + ": " + doc.getNombreArchivo())
                .collect(Collectors.toList());
    }

    public static SolicitudViewModel fromDto(SolicitudDto dto) {
        return new SolicitudViewModel(dto);
    }

    // Getters para JavaFX Properties
    public String getId() {
        return id.get();
    }

    public StringProperty idProperty() {
        return id;
    }

    public String getNombreCliente() {
        return nombreCliente.get();
    }

    public StringProperty nombreClienteProperty() {
        return nombreCliente;
    }

    public String getEstado() {
        return estado.get();
    }

    public StringProperty estadoProperty() {
        return estado;
    }

    public String getFechaEnvioFormateada() {
        return fechaEnvioFormateada.get();
    }

    public StringProperty fechaEnvioFormateadaProperty() {
        return fechaEnvioFormateada;
    }

    public String getDni() {
        return dni.get();
    }

    public String getEmail() {
        return email.get();
    }

    public String getTelefono() {
        return telefono.get();
    }

    public String getDireccion() {
        return direccion.get();
    }

    public String getEmpresa() {
        return empresa.get();
    }

    public String getCargo() {
        return cargo.get();
    }

    public int getAntiguedadMeses() {
        return antiguedadMeses.get();
    }

    public String getTipoContrato() {
        return tipoContrato.get();
    }

    public double getIngresoMensual() {
        return ingresoMensual.get();
    }

    public double getEgresoMensual() {
        return egresoMensual.get();
    }

    public double getOtrosIngresos() {
        return otrosIngresos.get();
    }

    public double getCapacidadPago() {
        return capacidadPago.get();
    }

    public double getLimiteCreditoMaximo() {
        return limiteCreditoMaximo.get();
    }

    public List<String> getDocumentos() {
        return documentos;
    }
}
