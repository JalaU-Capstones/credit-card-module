package org.jala.university.infrastructure.services;

import org.jala.university.application.services.SecurityService;

import java.util.HashSet;
import java.util.Set;

/**
 * HU7 - CA9: Implementación simple del servicio de seguridad.
 */
public final class SimpleSecurityService implements SecurityService {

    private final Set<String> oficialesAutorizados = new HashSet<>();
    private String oficialActual;

    public SimpleSecurityService() {
        // Cargar oficiales autorizados
        oficialesAutorizados.add("OFICIAL-001");
        oficialesAutorizados.add("OFICIAL-002");
        oficialesAutorizados.add("OFICIAL-003");

        // Simular usuario autenticado
        this.oficialActual = "OFICIAL-001";
    }

    @Override
    public boolean esOficialAutorizado(String oficialId) {
        return oficialesAutorizados.contains(oficialId);
    }

    @Override
    public String getOficialActual() {
        return oficialActual;
    }

    public void setOficialActual(String oficialId) {
        this.oficialActual = oficialId;
    }
}
