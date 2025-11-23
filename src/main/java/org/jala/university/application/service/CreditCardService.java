package org.jala.university.application.service;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.OperationResult;
import org.jala.university.application.validation.ValidationError;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.DocumentFormat;
import org.jala.university.domain.enums.DocumentType;

public interface CreditCardService {

    OperationResult validatePreviousSteps(CreditCardApplication application);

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
