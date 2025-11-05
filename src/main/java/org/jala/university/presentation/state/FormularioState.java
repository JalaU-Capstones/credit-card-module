package org.jala.university.presentation.state;

import org.jala.university.domain.entity.CreditCardApplication;

public final class FormularioState {
    private static FormularioState instance;
    private CreditCardApplication solicitudActual;

    private FormularioState() { }

    public static FormularioState getInstance() {
        if (instance == null) {
            instance = new FormularioState();
        }
        return instance;
    }

    public CreditCardApplication getSolicitudActual() {
        return solicitudActual;
    }

    public void setSolicitudActual(CreditCardApplication solicitud) {
        this.solicitudActual = solicitud;
    }

    public void reset() {
        solicitudActual = null;
    }
}
