package org.jala.university.application.validation;

import java.util.ArrayList;
import java.util.List;
import org.jala.university.domain.entity.CreditCardApplication;

/**
 * Implements the validation strategy for credit card applications.
 * For credit cards, all documents (ID, income proof, and credit report) are required.
 */
public final class CreditCardValidationStrategy implements DocumentValidationStrategy {

    /**
     * Validates that all required documents for a credit card have been attached.
     *
     * @param application The credit card application.
     * @return A list of error messages. Empty if validation succeeds.
     */
    @Override
    public List<String> validate(final CreditCardApplication application) {
        final List<String> errors = new ArrayList<>();
        if (application.getIdentificationDocumentId() == null) {
            errors.add("Falta adjuntar el documento de identificación.");
        }
        if (application.getProofOfIncomeDocumentId() == null) {
            errors.add("Falta adjuntar el comprobante de ingresos.");
        }
        if (application.getCreditReportDocumentId() == null) {
            errors.add("Falta adjuntar el reporte central de riesgo.");
        }
        return errors;
    }
}
