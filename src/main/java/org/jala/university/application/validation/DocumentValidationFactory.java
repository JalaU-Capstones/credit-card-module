package org.jala.university.application.validation;

import org.jala.university.domain.entity.CardType;
import org.jala.university.domain.entity.CreditCardApplication;

/**
 * A factory for creating {@link DocumentValidationStrategy} instances based on the card type.
 */
public final class DocumentValidationFactory {

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private DocumentValidationFactory() {
    }

    /**
     * Returns the appropriate validation strategy for the given application.
     *
     * @param application The credit card application.
     * @return The validation strategy.
     */
    public static DocumentValidationStrategy getStrategy(final CreditCardApplication application) {
        final CardType cardType = application.getCardTypeRequested();

        if (CardType.DEBIT == cardType) {
            return new DebitCardValidationStrategy();
        } else {
            // Default to credit card validation for any other type, including CREDIT
            return new CreditCardValidationStrategy();
        }
    }
}
