package org.jala.university.application.service;

public interface ReceiptAuditService {
    void registrarEvento(String evento, Long idTransaccion);
}

