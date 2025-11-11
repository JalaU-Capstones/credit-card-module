package org.jala.university.application.service;

import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.dto.ValidationError;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.DocumentFormat;
import org.jala.university.domain.entity.DocumentType;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Defines the contract for managing credit card applications.
 * This service provides business logic for various operations related to credit card applications,
 * including validation, submission, and updates.
 */
public interface CreditCardService {

    /**
     * Validates the previous steps of a credit card application.
     *
     * @param application The {@link CreditCardApplication} to validate.
     * @return A {@link ValidationResult} indicating whether the previous steps are valid
     * and any associated error message.
     */
    ValidationResult validatePreviousSteps(CreditCardApplication application);

    /**
     * Submits a new credit card application.
     *
     * @param application The {@link CreditCardApplication} to submit.
     * @return An {@link UpdateResultDTO} indicating the success or failure of the submission.
     */
    UpdateResultDTO submitRequest(CreditCardApplication application);

    /**
     * Guarda la aplicación junto con sus documentos en una sola transacción.
     *
     * @param application La {@link CreditCardApplication} a guardar.
     * @return La {@link CreditCardApplication} guardada con sus documentos.
     */
    CreditCardApplication saveWithDocuments(CreditCardApplication application);

    /**
     * Collects all validation errors for a given credit card application.
     *
     * @param application The {@link CreditCardApplication} to validate.
     * @return A list of {@link ValidationError} objects, or an empty list if no errors are found.
     */
    List<ValidationError> collectValidationErrors(CreditCardApplication application);

    /**
     * Updates the status of a credit card application to 'review'.
     *
     * @param requestId The unique identifier of the credit card application.
     * @return An {@link UpdateResultDTO} indicating the success or failure of the status update.
     */
    UpdateResultDTO updateRequestStatusToReview(UUID requestId);

    /**
     * Updates the details of an existing credit card application.
     *
     * @param requestId The unique identifier of the credit card application to update.
     * @param updatedApplication The {@link CreditCardApplication} object containing the updated details.
     * @return An {@link UpdateResultDTO} indicating the success or failure of the update operation.
     */
    UpdateResultDTO updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication);

    /**
     * Calculates the maximum credit limit based on the provided monthly salary.
     *
     * @param salary The monthly income of the applicant.
     * @return The calculated maximum credit limit.
     * @throws IllegalArgumentException if the salary is less than or equal to zero.
     */
    double calculateMaxLimit(double salary);

    /**
     * Validates if the selected credit limit is within the allowed maximum based on the applicant's salary.
     *
     * @param selectedLimit The credit limit selected by the applicant.
     * @param salary The monthly income of the applicant.
     * @throws IllegalArgumentException if the selected limit is not positive or exceeds the maximum allowed limit.
     */
    void validateCreditLimit(double selectedLimit, double salary);

    /**
     * Defines the contract for storing and retrieving documents related to credit card applications.
     */
    interface DocumentStorageService {
        /**
         * Stores a document.
         *
         * @param applicationId The ID of the application associated with the document.
         * @param documentType The type of the document.
         * @param documentFormat The format of the document.
         * @param originalFileName The original file name of the document.
         * @param fileBytes The content of the document as a byte array.
         * @param uploadedAt The timestamp when the document was uploaded.
         * @return The {@link Path} where the document is stored.
         */
        Path store(UUID applicationId,
                   DocumentType documentType,
                   DocumentFormat documentFormat,
                   String originalFileName,
                   byte[] fileBytes,
                   LocalDateTime uploadedAt); // Updated signature

        /**
         * Reads a document from the specified path.
         *
         * @param filePath The {@link Path} to the document.
         * @return The content of the document as a byte array.
         */
        byte[] read(Path filePath);

        /**
         * Deletes a document from the specified path.
         *
         * @param filePath The {@link Path} to the document to delete.
         */
        void delete(Path filePath);
    }
}
