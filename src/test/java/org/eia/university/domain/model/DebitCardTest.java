package org.eia.university.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para la entidad DebitCard.
 * Valida toda la lógica de negocio del modelo de dominio.
 */
@DisplayName("Tests de DebitCard")
class DebitCardTest {

    private DebitCard debitCard;
    private static final String VALID_CARD_NUMBER = "1234567890123456";
    private static final Long USER_ID = 1L;
    private static final BigDecimal INITIAL_BALANCE = new BigDecimal("1000.00");
    private static final String CURRENCY = "COP";
    private static final LocalDate FUTURE_DATE = LocalDate.now().plusYears(5);

    @BeforeEach
    void setUp() {
        debitCard = new DebitCard(
                1L,
                VALID_CARD_NUMBER,
                USER_ID,
                INITIAL_BALANCE,
                CURRENCY,
                CardStatus.ACTIVA,
                FUTURE_DATE
        );
    }

    @Test
    @DisplayName("Debe crear una tarjeta de débito válida")
    void shouldCreateValidDebitCard() {
        assertNotNull(debitCard);
        assertEquals(1L, debitCard.getId());
        assertEquals(VALID_CARD_NUMBER, debitCard.getNumber());
        assertEquals(USER_ID, debitCard.getUserId());
        assertEquals(INITIAL_BALANCE, debitCard.getAvailableBalance());
        assertEquals(CURRENCY, debitCard.getCurrency());
        assertEquals(CardStatus.ACTIVA, debitCard.getStatus());
        assertEquals(FUTURE_DATE, debitCard.getExpirationDate());
    }

    @Test
    @DisplayName("Debe retornar número de tarjeta enmascarado correctamente")
    void shouldReturnMaskedNumber() {
        String maskedNumber = debitCard.getMaskedNumber();
        assertEquals("●●●● ●●●● ●●●● 3456", maskedNumber);
        assertFalse(maskedNumber.contains(VALID_CARD_NUMBER.substring(0, 12)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "12345678901234567", "abcd5678901234567", "123456789012345a"})
    @DisplayName("Debe rechazar números de tarjeta inválidos")
    void shouldRejectInvalidCardNumbers(String invalidNumber) {
        assertThrows(IllegalArgumentException.class, () -> {
            new DebitCard(1L, invalidNumber, USER_ID, INITIAL_BALANCE, CURRENCY, CardStatus.ACTIVA, FUTURE_DATE);
        });
    }

    @Test
    @DisplayName("Debe rechazar saldo negativo")
    void shouldRejectNegativeBalance() {
        BigDecimal negativeBalance = new BigDecimal("-100.00");
        assertThrows(IllegalArgumentException.class, () -> {
            new DebitCard(1L, VALID_CARD_NUMBER, USER_ID, negativeBalance, CURRENCY, CardStatus.ACTIVA, FUTURE_DATE);
        });
    }

    @Test
    @DisplayName("Debe identificar correctamente una tarjeta activa")
    void shouldIdentifyActiveCard() {
        assertTrue(debitCard.isActive());

        debitCard.setStatus(CardStatus.BLOQUEADA);
        assertFalse(debitCard.isActive());

        debitCard.setStatus(CardStatus.VENCIDA);
        assertFalse(debitCard.isActive());
    }

    @Test
    @DisplayName("Debe identificar correctamente una tarjeta vencida")
    void shouldIdentifyExpiredCard() {
        assertFalse(debitCard.isExpired());

        LocalDate pastDate = LocalDate.now().minusDays(1);
        debitCard.setExpirationDate(pastDate);
        assertTrue(debitCard.isExpired());
    }

    @Test
    @DisplayName("Debe verificar saldo suficiente correctamente")
    void shouldVerifySufficientBalance() {
        BigDecimal smallAmount = new BigDecimal("500.00");
        assertTrue(debitCard.hasSufficientBalance(smallAmount));

        BigDecimal exactAmount = new BigDecimal("1000.00");
        assertTrue(debitCard.hasSufficientBalance(exactAmount));

        BigDecimal largeAmount = new BigDecimal("1500.00");
        assertFalse(debitCard.hasSufficientBalance(largeAmount));
    }

    @Test
    @DisplayName("Debe calcular nuevo saldo correctamente")
    void shouldCalculateNewBalanceCorrectly() {
        BigDecimal purchaseAmount = new BigDecimal("300.00");
        BigDecimal expectedNewBalance = new BigDecimal("700.00");

        BigDecimal newBalance = debitCard.calculateNewBalance(purchaseAmount);

        assertEquals(0, expectedNewBalance.compareTo(newBalance));
    }

    @Test
    @DisplayName("Debe permitir transacción cuando todas las condiciones son válidas")
    void shouldAllowTransactionWhenValid() {
        BigDecimal validAmount = new BigDecimal("500.00");
        assertTrue(debitCard.canMakeTransaction(validAmount));
    }

    @Test
    @DisplayName("Debe rechazar transacción si tarjeta está bloqueada")
    void shouldRejectTransactionWhenBlocked() {
        debitCard.setStatus(CardStatus.BLOQUEADA);
        BigDecimal validAmount = new BigDecimal("500.00");
        assertFalse(debitCard.canMakeTransaction(validAmount));
    }

    @Test
    @DisplayName("Debe rechazar transacción si tarjeta está vencida")
    void shouldRejectTransactionWhenExpired() {
        debitCard.setExpirationDate(LocalDate.now().minusDays(1));
        BigDecimal validAmount = new BigDecimal("500.00");
        assertFalse(debitCard.canMakeTransaction(validAmount));
    }

    @Test
    @DisplayName("Debe rechazar transacción si saldo es insuficiente")
    void shouldRejectTransactionWhenInsufficientBalance() {
        BigDecimal largeAmount = new BigDecimal("1500.00");
        assertFalse(debitCard.canMakeTransaction(largeAmount));
    }

    @Test
    @DisplayName("Dos tarjetas con el mismo número deben ser iguales")
    void shouldBeEqualWithSameNumber() {
        DebitCard card1 = new DebitCard(1L, VALID_CARD_NUMBER, USER_ID, INITIAL_BALANCE, CURRENCY, CardStatus.ACTIVA, FUTURE_DATE);
        DebitCard card2 = new DebitCard(2L, VALID_CARD_NUMBER, USER_ID, INITIAL_BALANCE, CURRENCY, CardStatus.ACTIVA, FUTURE_DATE);

        assertEquals(card1, card2);
        assertEquals(card1.hashCode(), card2.hashCode());
    }
}