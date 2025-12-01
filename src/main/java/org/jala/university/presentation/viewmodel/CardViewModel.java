package org.jala.university.presentation.viewmodel;

import java.util.UUID;
import org.jala.university.domain.entity.Card;

public final class CardViewModel {
    private static final int MASK_VISIBLE_DIGITS = 4;

    private final UUID id;
    private final String maskedCardNumber;

    public CardViewModel(Card card) {
        this.id = card.getId();
        this.maskedCardNumber = maskCardNumber(card.getCardNumber());
    }

    public UUID getId() {
        return id;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    @Override
    public String toString() {
        return maskedCardNumber;
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber != null && cardNumber.length() > MASK_VISIBLE_DIGITS) {
            return "**** **** **** " + cardNumber.substring(cardNumber.length() - MASK_VISIBLE_DIGITS);
        }
        return "";
    }
}
