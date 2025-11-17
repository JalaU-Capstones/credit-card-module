package org.jala.university.application.service;

import java.time.LocalDate;
import java.util.UUID;
import org.jala.university.domain.entity.Card;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public final class CardServiceImpl implements CardService {

    private static final int CARD_EXPIRATION_YEARS = 5;
    private final CardRepository cardRepository;

    @Autowired
    public CardServiceImpl(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Override
    public Card getCardByUserId(UUID userId) {
        return cardRepository.findByUserId(userId);
    }

    @Override
    public Card createCard(CreditCardApplication application) {
        CardType requestedType =
                application.getCardTypeRequested() == CardType.DEBIT
                        ? CardType.DEBIT
                        : CardType.CREDIT;

        Card card = new Card.Builder()
                .id(UUID.randomUUID())
                .type(requestedType)
                .cardNumber(generateCardNumber())
                .expirationDate(LocalDate.now().plusYears(CARD_EXPIRATION_YEARS))
                .cardHolderName(application.getFullName())
                .status("ACTIVE")
                .requestId(application.getId())
                .userId(application.getUserId())
                .build();

        return cardRepository.save(card);
    }

    @Override
    public boolean existsAnyCard() {
        return cardRepository.count() > 0;
    }

    private String generateCardNumber() {
        // Dummy card number generation
        return String.valueOf(System.currentTimeMillis());
    }
}
