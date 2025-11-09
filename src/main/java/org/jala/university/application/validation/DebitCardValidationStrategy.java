package org.jala.university.application.validation;

import java.util.ArrayList;
import java.util.List;
import org.jala.university.domain.entity.CreditCardApplication;

/**
 * Implements the validation strategy for debit card applications.
 * For debit cards, only the identification document is required.
 */
public final class DebitCardValidationStrategy implements DocumentValidationStrategy {

    /**
     * Validates that the identification document has been attached.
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
        return errors;
    }
}
