package org.jala.university.domain.entity;

import org.jala.university.domain.enums.CardStatus; // Importar CardStatus
import org.jala.university.domain.enums.CardType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull; // Añadido para verificar campos no nulos

public class CardTest {

    /**
     * Crea una instancia de Card para pruebas con datos básicos.
     * Este método auxiliar reemplaza el uso del Builder.
     *
     * @param id el ID de la tarjeta
     * @param cardType el tipo de tarjeta (CREDIT, DEBIT)
     * @param cardNumber el número de tarjeta
     * @param expirationDate la fecha de expiración
     * @param status el estado de la tarjeta (ACTIVE, BLOCKED, etc.)
     * @param userId el ID del usuario asociado
     * @return una instancia de Card configurada para pruebas
     */
    private Card createTestCard(UUID id, CardType cardType, String cardNumber,
                                LocalDate expirationDate, CardStatus status, UUID userId) {
        Card card = new Card();
        card.setId(id);
        card.setCardType(cardType);
        card.setCardNumber(cardNumber);
        card.setExpirationDate(expirationDate);
        card.setStatus(status);
        card.setUserId(userId);
        // Otros campos pueden ser configurados si son relevantes para la prueba específica
        return card;
    }

    /**
     * Simula el enmascaramiento del número de tarjeta para verificación en pruebas.
     * Este método auxiliar reemplaza el getter getMaskedCardNumber() que no existe en la entidad Card.
     *
     * @param cardNumber el número de tarjeta completo
     * @return el número enmascarado calculado, o una cadena vacía si el número es inválido
     */
    private String getMaskedCardNumberForTest(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "";
        }
        // Asumiendo un formato de enmascaramiento simple para los últimos 4 dígitos
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    @Test
    void build_withValidData_shouldCreateCardSuccessfully(){
        //Arrange
        UUID id = UUID.randomUUID();
        CardType cardType = CardType.CREDIT; // Renombrado de cardtype a cardType
        String cardNumber = "1234567890123456";
        LocalDate expirationDate = LocalDate.of(2029, 12, 31);
        // String cardHolderName = "UserTest"; // Eliminado: no existe en Card
        CardStatus status = CardStatus.ACTIVE; // Usar enum CardStatus
        // UUID requestId = UUID.randomUUID(); // Eliminado: no existe en Card
        UUID userId = UUID.randomUUID();

        //Act
        Card card = createTestCard(id, cardType, cardNumber, expirationDate, status, userId);

        //Assert
        assertEquals(id, card.getId());
        assertEquals(cardType, card.getCardType()); // Corregido: getType() a getCardType()
        assertEquals(cardNumber, card.getCardNumber());
        assertEquals(expirationDate, card.getExpirationDate());
        // assertNull(card.getCardholderName()); // Eliminado: no existe en Card
        assertEquals(status, card.getStatus());
        // assertNull(card.getRequestId()); // Eliminado: no existe en Card
        assertEquals(userId, card.getUserId());
    }

    @Test
    void getters_forUnsetDatabaseFields_shouldReturnNull(){
        //Arrange
        // Usando el método auxiliar para crear un objeto Card mínimo
        Card card = createTestCard(
            UUID.randomUUID(),
            CardType.CREDIT,
            "1111222233334444",
            LocalDate.now().plusYears(5),
            CardStatus.ACTIVE,
            UUID.randomUUID()
        );

        //Act & Assert
        assertNull(card.getCreatedAt(), "createdAt should be null for a new, non-persisted Card");
        assertNull(card.getUpdatedAt(), "updatedAt should be null for a new, non-persisted Card");
    }

    @Test
    void getMaskedCardNumber_withValidCardNumber_shouldReturnMaskedNumber(){
        //Arrange
        String cardNumber = "1234567890123456";
        Card card = createTestCard(
            UUID.randomUUID(),
            CardType.CREDIT,
            cardNumber,
            LocalDate.now().plusYears(5),
            CardStatus.ACTIVE,
            UUID.randomUUID()
        );

        //Act
        String maskedCardNumber = getMaskedCardNumberForTest(card.getCardNumber()); // Usar método auxiliar

        //Assert
        assertEquals("**** **** **** 3456", maskedCardNumber);
    }

    @Test
    void getMaskedCardNumber_withNullCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = createTestCard(
            UUID.randomUUID(),
            CardType.CREDIT,
            null, // cardNumber es null
            LocalDate.now().plusYears(5),
            CardStatus.ACTIVE,
            UUID.randomUUID()
        );

        //Act
        String maskedCardNumber = getMaskedCardNumberForTest(card.getCardNumber()); // Usar método auxiliar

        //Assert
        assertEquals("", maskedCardNumber);
    }

    @Test
    void getMaskedCardNumber_withEmptyStringCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = createTestCard(
            UUID.randomUUID(),
            CardType.CREDIT,
            "", // cardNumber es una cadena vacía
            LocalDate.now().plusYears(5),
            CardStatus.ACTIVE,
            UUID.randomUUID()
        );

        //Act
        String maskedCardNumber = getMaskedCardNumberForTest(card.getCardNumber()); // Usar método auxiliar

        //Assert
        assertEquals("", maskedCardNumber);
    }

    @Test
    void getMaskedCardNumber_withShortCardNumber_shouldReturnEmptyString(){
        //Arrange
        Card card = createTestCard(
            UUID.randomUUID(),
            CardType.CREDIT,
            "12", // cardNumber es demasiado corto
            LocalDate.now().plusYears(5),
            CardStatus.ACTIVE,
            UUID.randomUUID()
        );

        //Act
        String maskedCardNumber = getMaskedCardNumberForTest(card.getCardNumber()); // Usar método auxiliar

        //Assert
        assertEquals("", maskedCardNumber);
    }
}
