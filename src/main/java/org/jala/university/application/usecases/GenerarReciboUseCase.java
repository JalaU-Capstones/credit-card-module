package org.jala.university.application.usecases;

import org.jala.university.domain.entity.Transaction;
import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.domain.repository.TransactionRepository;
import org.jala.university.application.service.ReceiptGeneratorService;
import org.jala.university.application.service.EmailService;
import org.jala.university.application.service.ReceiptAuditService;

/**
 * Caso de uso para generar y enviar comprobantes digitales.
 * Clase marcada como final porque no está diseñada para ser extendida.
 */
public final class GenerarReciboUseCase {

    private final TransactionRepository repository;
    private final ReceiptGeneratorService generator;
    private final EmailService emailService;
    private final ReceiptAuditService auditService;

    public GenerarReciboUseCase(
            TransactionRepository repository,
            ReceiptGeneratorService generator,
            EmailService emailService,
            ReceiptAuditService auditService) {
        this.repository = repository;
        this.generator = generator;
        this.emailService = emailService;
        this.auditService = auditService;
    }

    /**
     * Genera un comprobante si la transacción está aprobada.
     *
     * @param id id de la transacción
     * @return DTO del comprobante
     */
    public ReceiptDTO generarComprobante(Long id) {
        Transaction tx = repository.findById(id);

        if (!tx.esAprobada()) {
            throw new IllegalStateException(
                    "No es posible generar un comprobante para esta transacción. "
                            + "Verifique el estado o inténtelo más tarde."
            );
        }

        ReceiptDTO dto = generator.generateReceipt(tx);
        auditService.registrarEvento("RECIBO_GENERADO", id);
        return dto;
    }

    /**
     * Envía el comprobante al correo del usuario (simulado).
     *
     * @param id id de la transacción
     */
    public void enviarComprobanteAlCorreo(Long id) {
        Transaction tx = repository.findById(id);
        ReceiptDTO dto = generator.generateReceipt(tx);

        String msg = "Comprobante enviado para la transacción "
                + dto.getNumeroTransaccion();

        emailService.enviarCorreo(tx.getUsuario().getEmail(), msg);
    }
}
