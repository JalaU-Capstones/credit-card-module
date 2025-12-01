package org.jala.university.application.service;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.Transaction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardService {

    CreditCardApplication submitRequest(CreditCardApplication application);

    CreditCardApplication saveWithDocuments(CreditCardApplication application, List<AttachedDocumentDto> documents);

    Optional<CreditCardApplication> findById(UUID id);

    boolean validateCreditLimit(double requestedLimit, double maxLimit);

    double calculateMaxLimit(double monthlyIncome);

    CreditCardApplication updateCreditCardApplication(CreditCardApplication application);

    Transaction processPurchase(Transaction transaction);

    List<Card> getActiveCardsByUser(UUID userId);

    Card createCard(CreditCardApplication application);

    List<Card> getAllCards();

    Card getCardByUserId(UUID userId);
}
