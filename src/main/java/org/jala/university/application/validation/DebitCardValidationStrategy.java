package org.jala.university.application.validation;

import java.util.List;
import org.jala.university.domain.entity.CreditCardApplication;

/**
 * Implements the validation strategy for debit card applications.
 * For debit cards, only the identification document is required.
 */
public final class DebitCardValidationStrategy extends BaseValidationStrategy {

    /**
     * Validates that the identification document has been attached.
     *
     * @param application The credit card application.
     * @return A list of error messages. Empty if validation succeeds.
     */
    @Override
    public List<String> validate(final CreditCardApplication application) {
        return super.validate(application);
    }
}
