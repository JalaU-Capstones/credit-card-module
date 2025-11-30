package org.jala.university.domain.entity;

import org.jala.university.domain.enums.CardType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class CardTest {
    @Test
    void build_withValidData_shouldCreateCardSuccessfully(){
        //Arrange
        UUID id = UUID.randomUUID();
        CardType cardtype = CardType.CREDIT;
        String cardNumber = "1234567890123456";
        LocalDate expirationDate = LocalDate.of(2029, 12, 31);
        String cardHolderName = "UserTest";
        String status = "ACTIVE";
        UUID requestId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        //Act
        Card card = new Card.Builder()
                .id(id)
                .type(cardtype)
                .cardNumber(cardNumber)
                .expirationDate(expirationDate)
                .cardholderName(cardHolderName)
                .status(status)
                .requestId(requestId)
                .userId(userId)
                .build();
        //Assert
        assertEquals(id, card.getId());
        assertEquals(cardtype, card.getType());
        assertEquals(cardNumber, card.getCardNumber());
        assertEquals(expirationDate, card.getExpirationDate());
        assertEquals(cardHolderName, card.getCardholderName());
        assertEquals(status, card.getStatus());
        assertEquals(requestId, card.getRequestId());
        assertEquals(userId, card.getUserId());
    }
    @Test
    void getters_forUnsetDatabaseFields_shouldReturnNull(){
        //Arrange
        // Using builder to create a minimal Card object
        Card card = new Card.Builder()
                .id(UUID.randomUUID())
                .type(CardType.CREDIT)
                .cardNumber("1111222233334444")
                .expirationDate(LocalDate.now().plusYears(5))
                .cardholderName("Test User")
                .status("ACTIVE")
                .build();
        //Act
        //Assert
        assertNull(card.getCreatedAt(), "createdAt should be null for a new, non-persisted Card");
        assertNull(card.getUpdatedAt(), "updatedAt should be null for a new, non-persisted Card");
    }
    @Test
    void getMaskedCardNumber_withValidCardNumber_shouldReturnMaskedNumber(){
        //Arrange
        String cardNumber = "1234567890123456";
        Card card = new Card.Builder()
                .cardNumber(cardNumber)
                .id(UUID.randomUUID())
                .type(CardType.CREDIT)
                .expirationDate(LocalDate.now().plusYears(5))
                .cardholderName("Test User")
                .status("ACTIVE")
                .build();
        //Act
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("**** **** **** 3456", maskedCardNumber);
    }
    @Test
    void getMaskedCardNumber_withNullCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = new Card.Builder()
                .id(UUID.randomUUID())
                .type(CardType.CREDIT)
                .expirationDate(LocalDate.now().plusYears(5))
                .cardholderName("Test User")
                .status("ACTIVE")
                .build();
        //Act
        // cardNumber is null by default if not set in builder
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("", maskedCardNumber);
    }
    @Test
    void getMaskedCardNumber_withEmptyStringCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = new Card.Builder()
                .cardNumber("")
                .id(UUID.randomUUID())
                .type(CardType.CREDIT)
                .expirationDate(LocalDate.now().plusYears(5))
                .cardholderName("Test User")
                .status("ACTIVE")
                .build();
        //Act
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("", maskedCardNumber);
    }
    @Test
    void getMaskedCardNumber_withShortCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = new Card.Builder()
                .cardNumber("12")
                .id(UUID.randomUUID())
                .type(CardType.CREDIT)
                .expirationDate(LocalDate.now().plusYears(5))
                .cardholderName("Test User")
                .status("ACTIVE")
                .build();
        //Act
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("", maskedCardNumber);
    }
}
