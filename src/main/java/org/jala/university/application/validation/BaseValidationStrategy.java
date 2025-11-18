package org.jala.university.application.validation;

import java.util.ArrayList;
import java.util.List;
import org.jala.university.domain.entity.CreditCardApplication;

/**
 * Abstract base class for document validation strategies.
 */
public abstract class BaseValidationStrategy implements DocumentValidationStrategy {

    /**
     * Executes common validation logic for the given credit card application.
     * <p>
     * Subclasses may override this method to provide specific validation rules,
     * but they should always call {@code super.validate(application)} first
     * to preserve core validation logic, such as checking for the identification document.
     * </p>
     *
     * @param application The credit card application containing document information.
     * @return A list of validation error messages. The list is empty if validation is successful.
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
