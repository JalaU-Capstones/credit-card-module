package org.jala.university.application.service;

import org.jala.university.application.dto.PurchaseRequest;
import org.jala.university.application.dto.PurchaseResponse;
import org.jala.university.domain.model.DebitCard;
import org.jala.university.domain.model.Transaction;
import org.jala.university.domain.repository.IDebitCardRepository;
import org.jala.university.domain.repository.ITransactionRepository;
import org.jala.university.domain.service.IPurchaseService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PurchaseService implements IPurchaseService {

    private static final Logger LOGGER = Logger.getLogger(PurchaseService.class.getName());
    private final IDebitCardRepository debitCardRepository;
    private final ITransactionRepository transactionRepository;
    private final Connection connection;

    public PurchaseService(IDebitCardRepository debitCardRepository, ITransactionRepository transactionRepository, Connection connection) {
        this.debitCardRepository = debitCardRepository;
        this.transactionRepository = transactionRepository;
        this.connection = connection;
    }

    @Override
    public PurchaseResponse processPurchase(PurchaseRequest request) {
        try {
            connection.setAutoCommit(false);

            // Validaciones de entrada
            if (request.getAmount() == null) {
                connection.rollback();
                return new PurchaseResponse("El monto es obligatorio.");
            }
            if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                connection.rollback();
                return new PurchaseResponse("El monto debe ser mayor a cero.");
            }
            if (request.getAmount().scale() > 2) {
                connection.rollback();
                return new PurchaseResponse("El monto no puede tener más de 2 decimales.");
            }
            if (request.getMerchant() == null || request.getMerchant().trim().isEmpty()) {
                connection.rollback();
                return new PurchaseResponse("El comercio es obligatorio.");
            }
            if (request.getMerchant().length() > 100) {
                connection.rollback();
                return new PurchaseResponse("El comercio no puede exceder 100 caracteres.");
            }
            if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
                connection.rollback();
                return new PurchaseResponse("La descripción es obligatoria.");
            }
            if (request.getDescription().length() > 200) {
                connection.rollback();
                return new PurchaseResponse("La descripción no puede exceder 200 caracteres.");
            }

            Optional<DebitCard> cardOpt = debitCardRepository.findById(request.getCardId());

            if (cardOpt.isEmpty()) {
                connection.rollback();
                return new PurchaseResponse("Tarjeta no encontrada.");
            }

            DebitCard card = cardOpt.get();
            if (!card.isActive()) {
                connection.rollback();
                return new PurchaseResponse("La tarjeta no está activa.");
            }
            if (card.isExpired()) {
                connection.rollback();
                return new PurchaseResponse("La tarjeta está vencida.");
            }
            if (!card.hasSufficientBalance(request.getAmount())) {
                connection.rollback();
                NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
                String errorMessage = String.format(
                        "Saldo insuficiente. Disponible: %s, Monto solicitado: %s",
                        currencyFormatter.format(card.getAvailableBalance()),
                        currencyFormatter.format(request.getAmount())
                );
                return new PurchaseResponse(errorMessage);
            }

            Transaction transaction = new Transaction(null, card.getId(), "COMPRA", request.getAmount(), request.getMerchant(), request.getDescription(), LocalDateTime.now(), "APROBADA");
            Long transactionId = transactionRepository.save(transaction);

            if (transactionId == null) {
                connection.rollback();
                return new PurchaseResponse("Error al procesar la compra. Por favor, intente nuevamente");
            }

            boolean balanceUpdated = debitCardRepository.updateBalance(card.getId(), card.calculateNewBalance(request.getAmount()));

            if (!balanceUpdated) {
                connection.rollback();
                return new PurchaseResponse("Error al procesar la compra. Por favor, intente nuevamente");
            }

            connection.commit();
            NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
            return new PurchaseResponse(transactionId, card.calculateNewBalance(request.getAmount()), currencyFormatter.format(card.calculateNewBalance(request.getAmount())));

        } catch (SQLException | RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Error durante la transacción de compra.", e);
            try {
                connection.rollback();
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Error al intentar hacer rollback.", ex);
            }
            return new PurchaseResponse("Error al procesar la compra. Por favor, intente nuevamente");
        }
    }
}
