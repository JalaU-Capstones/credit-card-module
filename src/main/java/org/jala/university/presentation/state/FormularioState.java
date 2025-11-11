package org.jala.university.presentation.state;

import org.jala.university.domain.entity.CreditCardApplication;
import org.springframework.stereotype.Component;

@Component
public final class FormularioState {
    private CreditCardApplication solicitudActual;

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
