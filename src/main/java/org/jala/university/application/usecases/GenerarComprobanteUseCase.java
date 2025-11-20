package org.jala.university.application.usecases;

import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.repository.TransactionRepository;
import org.jala.university.domain.repository.UserPort;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.ReceiptGeneratorService;

import java.util.UUID;

/**
 * Caso de uso para generar un recibo de transacción.
 */
public final class GenerarComprobanteUseCase {

    private final TransactionRepository transactionRepository;
    private final UserPort userPort;
    private final ReceiptGeneratorService generator;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public GenerarComprobanteUseCase(TransactionRepository transactionRepository,
                                     UserPort userPort,
                                     ReceiptGeneratorService generator,
                                     NotificationService notificationService,
                                     AuditService auditService) {

        this.transactionRepository = transactionRepository;
        this.userPort = userPort;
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
        UUID id = UUID.fromString(transactionId);
        Transaction tx = findTransactionOrThrow(id);
        validateTransactionApproved(tx);

        User user = userPort.findById(tx.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("El usuario de la transacción no existe.");
        }

        ReceiptDTO receipt = generator.generateReceipt(tx);

        notificationService.sendReceiptEmail(user.getEmail(), receipt);
        auditService.auditReceiptGeneration(transactionId);

        return receipt;
    }

    private Transaction findTransactionOrThrow(UUID id) {
        Transaction tx = transactionRepository.findById(id);
        if (tx == null) {
            throw new IllegalArgumentException("La transacción no existe.");
        }
        return tx;
    }

    private void validateTransactionApproved(Transaction tx) {
        if (!tx.isApproved()) {
            throw new IllegalStateException("La transacción no es exitosa.");
        }
    }
}
