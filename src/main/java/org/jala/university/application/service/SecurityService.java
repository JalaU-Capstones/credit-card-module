package org.jala.university.application.service;

/**
 * Defines the contract for security-related operations.
 */
public interface SecurityService {

    /**
     * Checks if the given officer ID belongs to an authorized officer.
     *
     * @param oficialId The ID of the officer to check.
     * @return true if the officer is authorized, false otherwise.
     */
    boolean esOficialAutorizado(String oficialId);

    /**
     * Gets the ID of the currently authenticated officer.
     *
     * @return The ID of the current officer.
     */
    String getOficialActual();
}
