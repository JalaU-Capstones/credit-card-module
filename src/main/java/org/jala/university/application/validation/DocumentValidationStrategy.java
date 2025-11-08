package org.jala.university.application.validation;

import java.util.List;
import org.jala.university.domain.entity.CreditCardApplication;

/**
 * Defines the contract for a document validation strategy based on the type of credit card application.
 */
public interface DocumentValidationStrategy {

    /**
     * Validates the attached documents for a given credit card application.
     *
     * @param application The credit card application containing document information.
     * @return A list of validation error messages. The list is empty if validation is successful.
     */
    List<String> validate(CreditCardApplication application);
}
