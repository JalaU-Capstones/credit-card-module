package org.jala.university.application.usecases;

import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.repository.TransactionRepository;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.ReceiptGeneratorService;
// import org.jala.university.domain.enums.TransactionStatus;

/**
 * Caso de uso para generar un recibo de transacción.
 */
public final class GenerarComprobanteUseCase {

    private final TransactionRepository transactionRepository;
    private final ReceiptGeneratorService generator;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public GenerarComprobanteUseCase(TransactionRepository transactionRepository,
                                     ReceiptGeneratorService generator,
                                     NotificationService notificationService,
                                     AuditService auditService) {

        this.transactionRepository = transactionRepository;
        this.generator = generator;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    /**
     * Genera un recibo a partir del id de transacción y envía notificaciones.
     *
     * @param transactionId Id de la transacción
     * @return ReceiptDTO con los datos de la transacción
     * @throws IllegalArgumentException si la transacción no existe
     * @throws IllegalStateException si la transacción no está aprobada
     */
    public ReceiptDTO generateReceipt(String transactionId) {
        Long id = Long.parseLong(transactionId);
        Transaction tx = findTransactionOrThrow(id);
        validateTransactionApproved(tx);

        ReceiptDTO receipt = generator.generateReceipt(tx);

        notificationService.sendReceiptEmail(tx.getUsuario().getEmail(), receipt);
        auditService.auditReceiptGeneration(transactionId);

        return receipt;
    }

    private Transaction findTransactionOrThrow(Long id) {
        Transaction tx = transactionRepository.findById(id);
        if (tx == null) {
            throw new IllegalArgumentException("La transacción no existe.");
        }
        return tx;
    }

    private void validateTransactionApproved(Transaction tx) {
        if (!tx.esAprobada()) {
            throw new IllegalStateException("La transacción no es exitosa.");
        }
    }
}
