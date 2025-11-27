package org.jala.university.application.service;

import org.jala.university.application.dto.OperationResult; // Importar OperationResult
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface CreditCardService {
    BigDecimal getAvailableCredit(UUID cardId);
    void validatePurchase(UUID cardId, BigDecimal amount) throws CreditCardException, InsufficientCreditException;
    void processPurchase(Transaction transaction);
    List<CreditCard> getActiveCardsByUser(UUID userId);

    // Métodos agregados para controladores
    boolean validateCreditLimit(double currentDebt, double requestedAmount);
    double calculateMaxLimit(double monthlyIncome);
    OperationResult submitRequest(CreditCardApplication application); // Cambiado el tipo de retorno a OperationResult
    void saveWithDocuments(CreditCardApplication application);

    void updateCreditCardApplication(CreditCardApplication application);
}
