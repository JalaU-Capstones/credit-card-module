package com.tarjetacredito.domain.exceptions;

public class SolicitudNoEncontradaException extends DomainException {
    public SolicitudNoEncontradaException(String solicitudId) {
        super("Solicitud no encontrada: " + solicitudId);
    }
}