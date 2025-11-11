package org.jala.university.application.services;

/**
 * HU7 - CA9: Servicio de seguridad.
 */
public interface SecurityService {

    boolean esOficialAutorizado(String oficialId);

    String getOficialActual();
}
