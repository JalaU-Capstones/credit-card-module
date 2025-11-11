package org.jala.university.domain.valueobjects;

import org.jala.university.domain.enums.TipoContrato;
import java.util.Objects;

/**
 * HU7 - CA2: Value Object para información laboral.
 */
public final class InformacionLaboral {

    private final String empresa;
    private final String cargo;
    private final int antiguedadMeses;
    private final TipoContrato tipoContrato;
    private final String telefonoEmpresa;

    public InformacionLaboral(String empresa, String cargo, int antiguedadMeses,
                              TipoContrato tipoContrato, String telefonoEmpresa) {
        this.empresa = validarTexto(empresa, "Empresa");
        this.cargo = validarTexto(cargo, "Cargo");
        this.antiguedadMeses = validarAntiguedad(antiguedadMeses);
        this.tipoContrato = Objects.requireNonNull(tipoContrato, "Tipo de contrato requerido");
        this.telefonoEmpresa = telefonoEmpresa;
    }

    private String validarTexto(String texto, String campo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío");
        }
        return texto.trim();
    }

    private int validarAntiguedad(int meses) {
        if (meses < 0) {
            throw new IllegalArgumentException("Antigüedad no puede ser negativa");
        }
        return meses;
    }

    // Getters
    public String getEmpresa() {
        return empresa;
    }
    public String getCargo() {
        return cargo;
    }
    public int getAntiguedadMeses() {
        return antiguedadMeses;
    }
    public TipoContrato getTipoContrato() {
        return tipoContrato;
    }
    public String getTelefonoEmpresa() {
        return telefonoEmpresa;
    }
}
