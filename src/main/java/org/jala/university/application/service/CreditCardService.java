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

    OperationResult submitRequest(CreditCardApplication application);

    CreditCardApplication saveWithDocuments(CreditCardApplication application);

    List<ValidationError> collectValidationErrors(CreditCardApplication application);

    OperationResult updateRequestStatusToReview(UUID requestId);

    OperationResult updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication);

    double calculateMaxLimit(double salary);

    void validateCreditLimit(double selectedLimit, double salary);

    AttachedDocumentDto save(AttachedDocumentDto documentDto);

    List<AttachedDocumentDto> findBySolicitudId(UUID solicitudId);

    AttachedDocumentDto findByDocumentId(UUID documentId);

    AttachedDocumentDto uploadDocument(UUID clienteId, DocumentType type, File file);

    List<String> validateApplicationDocuments(CreditCardApplication application);

    List<CreditCardApplication> getApplicationsByUserId(UUID userId);

    interface DocumentStorageService {
        Path store(UUID applicationId,
                   DocumentType documentType,
                   DocumentFormat documentFormat,
                   String originalFileName,
                   byte[] fileBytes,
                   LocalDateTime uploadedAt);

        byte[] read(Path filePath);

        void delete(Path filePath);
    }
}
