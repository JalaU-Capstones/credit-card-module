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
                .cardHolderName(cardHolderName)
                .status(status)
                .requestId(requestId)
                .userId(userId)
                .build();
        //Assert
        assertEquals(id, card.getId());
        assertEquals(cardtype, card.getType());
        assertEquals(cardNumber, card.getCardNumber());
        assertEquals(expirationDate, card.getExpirationDate());
        assertEquals(cardHolderName, card.getCardHolderName());
        assertEquals(status, card.getStatus());
        assertEquals(requestId, card.getRequestId());
        assertEquals(userId, card.getUserId());
    }
    @Test
    void settersAndGetters_withValidData_shouldFunctionCorrectly(){
        //Arrange
        Card card = new Card();
        UUID id = UUID.randomUUID();
        CardType cardtype = CardType.CREDIT;
        String cardNumber = "1234562028202019";
        LocalDate expirationDate = LocalDate.of(2029, 12, 31);
        String cardHolderName = "UserTest";
        String status = "ACTIVE";
        UUID requestId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        //Act
        card.setId(id);
        card.setType(cardtype);
        card.setCardNumber(cardNumber);
        card.setExpirationDate(expirationDate);
        card.setCardHolderName(cardHolderName);
        card.setStatus(status);
        card.setRequestId(requestId);
        card.setUserId(userId);
        //Assert
        assertEquals(id, card.getId());
        assertEquals(cardtype, card.getType());
        assertEquals(cardNumber, card.getCardNumber());
        assertEquals(expirationDate, card.getExpirationDate());
        assertEquals(cardHolderName, card.getCardHolderName());
        assertEquals(status, card.getStatus());
        assertEquals(requestId, card.getRequestId());
        assertEquals(userId, card.getUserId());
    }
    @Test
    void getters_forUnsetDatabaseFields_shouldReturnNull(){
        //Arrange
        Card card = new Card();
        //Act
        //Assert
        assertNull(card.getCreatedAt(), "createdAt should be null for a new, non-persisted Card");
        assertNull(card.getUpdatedAt(), "updatedAt should be null for a new, non-persisted Card");
    }
    @Test
    void getMaskedCardNumber_withValidCardNumber_shouldReturnMaskedNumber(){
        //Arrange
        Card card = new Card();
        String cardNumber = "1234567890123456";
        //Act
        card.setCardNumber(cardNumber);
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("**** **** **** 3456", maskedCardNumber);
    }
    @Test
    void getMaskedCardNumber_withNullCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = new Card();
        //Act
        card.setCardNumber(null);
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("", maskedCardNumber);
    }
    @Test
    void getMaskedCardNumber_withEmptyStringCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = new Card();
        //Act
        card.setCardNumber("");
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("", maskedCardNumber);
    }
    @Test
    void getMaskedCardNumber_withShortCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = new Card();
        //Act
        card.setCardNumber("12");
        String maskedCardNumber = card.getMaskedCardNumber();
        //Assert
        assertEquals("", maskedCardNumber);
    }
}
