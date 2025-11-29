package org.jala.university.application.service;

import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;

import java.util.UUID;

public interface CardService {
    Card getCardByUserId(UUID userId);
    CreditCardApplication getCreditCardApplicationByUserId(UUID userId);
    Card createCard(CreditCardApplication application);
    boolean existsAnyCard(); // Nuevo método
}
