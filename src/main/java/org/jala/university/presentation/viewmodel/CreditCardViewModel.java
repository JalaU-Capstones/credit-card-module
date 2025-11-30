package org.jala.university.presentation.viewmodel;

import java.util.UUID;
import org.jala.university.domain.entity.CreditCard;

/**
 * ViewModel for representing a credit card in the UI.
 */
public final class CreditCardViewModel {
    private static final int MASK_VISIBLE_DIGITS = 4;
    private final CreditCard card;

    public CreditCardViewModel(final CreditCard card) {
        this.card = card;
    }

    public UUID getId() {
        return card.getId();
    }

    private String getMaskedCardNumber() {
        final String cardNumber = card.getCardNumber();
        if (cardNumber == null || cardNumber.length() <= MASK_VISIBLE_DIGITS) {
            return "****";
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - MASK_VISIBLE_DIGITS);
    }

    @Override
    public String toString() {
        return String.format("%s | Disp: %.2f",
            getMaskedCardNumber(),
            card.getAvailableCredit());
    }
}
