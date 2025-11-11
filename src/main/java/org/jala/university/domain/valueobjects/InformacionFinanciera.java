package org.jala.university.domain.valueobjects;

/**
 * HU7 - CA2: Value Object para información financiera.
 */
public final class InformacionFinanciera {

    private final Money ingresoMensual;
    private final Money egresoMensual;
    private final Money otrosIngresos;
    private final boolean tieneDeudasActuales;
    private final Money montoDeudasActuales;

    public InformacionFinanciera(Money ingresoMensual, Money egresoMensual,
                                 Money otrosIngresos, boolean tieneDeudasActuales,
                                 Money montoDeudasActuales) {
        this.ingresoMensual = validarMonto(ingresoMensual, "Ingreso mensual");
        this.egresoMensual = validarMonto(egresoMensual, "Egreso mensual");
        this.otrosIngresos = validarMonto(otrosIngresos, "Otros ingresos");
        this.tieneDeudasActuales = tieneDeudasActuales;
        this.montoDeudasActuales = validarMonto(montoDeudasActuales, "Monto deudas");
    }

    private Money validarMonto(Money monto, String campo) {
        if (monto == null || monto.getAmount() < 0) {
            throw new IllegalArgumentException(campo + " no puede ser negativo");
        }
        return monto;
    }

    /**
     * HU7 - CA5: Calcular capacidad de pago mensual.
     * @return La capacidad de pago mensual.
     */
    public double calcularCapacidadPago() {
        double ingresoTotal = ingresoMensual.getAmount() + otrosIngresos.getAmount();
        double gastoTotal = egresoMensual.getAmount() + montoDeudasActuales.getAmount();
        return Math.max(0, ingresoTotal - gastoTotal);
    }

    // Getters
    public Money getIngresoMensual() {
        return ingresoMensual;
    }
    public Money getEgresoMensual() {
        return egresoMensual;
    }
    public Money getOtrosIngresos() {
        return otrosIngresos;
    }
    public boolean isTieneDeudasActuales() {
        return tieneDeudasActuales;
    }
    public Money getMontoDeudasActuales() {
        return montoDeudasActuales;
    }
}
