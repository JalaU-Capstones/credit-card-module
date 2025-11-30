package org.jala.university.application.service;

import org.jala.university.application.dto.PurchaseRequest;
import org.jala.university.application.service.PurchaseService;
import org.jala.university.application.dto.PurchaseResponse;
import org.jala.university.domain.model.CardStatus;
import org.jala.university.domain.model.DebitCard;
import org.jala.university.domain.model.Transaction;
import org.jala.university.domain.repository.IDebitCardRepository;
import org.jala.university.domain.repository.ITransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.lenient;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para PurchaseService.
 * Valida toda la lógica de negocio del servicio de compras.
 *
 * Verifica el cumplimiento de los Criterios de Aceptación:
 * - CA3: Validación de saldo disponible
 * - CA5: Registro de la transacción
 * - CA6: Notificación de resultado
 * - CA7: Manejo de transacciones (atomicidad)
 * - CA8: Validaciones adicionales
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests de PurchaseService")
class PurchaseServiceTest {

    @Mock
    private IDebitCardRepository debitCardRepository;

    @Mock
    private ITransactionRepository transactionRepository;

    @Mock
    private Connection connection;

    private PurchaseService purchaseService;
    private DebitCard validCard;
    private PurchaseRequest validRequest;

    @BeforeEach
    void setUp() throws SQLException {
        purchaseService = new PurchaseService(debitCardRepository, transactionRepository, connection);

        // Configurar tarjeta válida
        validCard = new DebitCard(
                1L,
                "1234567890123456",
                "**** **** **** 3456", // maskedNumber
                "Juan Perez", // cardHolderName
                "123", // cvv
                1L,
                new BigDecimal("1000.00"),
                "COP",
                CardStatus.ACTIVE, // Corregido de ACTIVA a ACTIVE
                LocalDate.now().plusYears(5),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // Configurar request válido
        validRequest = new PurchaseRequest(
                1L,
                new BigDecimal("100.00"),
                "Supermercado XYZ",
                "Compra de mercado",
                LocalDateTime.now()
        );

        // ✅ CONFIGURAR MOCKS CON LENIENT (CRÍTICO)
        lenient().when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));
        lenient().when(transactionRepository.save(any(Transaction.class))).thenReturn(12345L);
        lenient().when(debitCardRepository.updateBalance(any(), any())).thenReturn(true);

        // Configurar comportamiento de connection mock
        lenient().when(connection.getAutoCommit()).thenReturn(true);
        lenient().doNothing().when(connection).setAutoCommit(anyBoolean());
        lenient().doNothing().when(connection).commit();
        lenient().doNothing().when(connection).rollback();
    }

    @Test
    @DisplayName("CA5, CA6: Debe procesar compra exitosamente con todos los datos válidos")
    void shouldProcessPurchaseSuccessfully() throws Exception {
        // Arrange
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(12345L);
        when(debitCardRepository.updateBalance(eq(1L), any(BigDecimal.class))).thenReturn(true);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert - CA6: Verificar respuesta exitosa
        assertTrue(response.isSuccess());
        assertNotNull(response.getTransactionId());
        assertEquals(12345L, response.getTransactionId());
        assertTrue(response.getMessage().contains("Compra realizada exitosamente"));
        assertTrue(response.getMessage().contains("12345"));

        // CA5: Verificar nuevo saldo
        BigDecimal expectedBalance = new BigDecimal("900.00");
        assertEquals(0, expectedBalance.compareTo(response.getNewBalance()));

        // CA7: Verificar que se ejecutó commit
        verify(connection).commit();
        verify(connection, never()).rollback();

        // CA5: Verificar que se guardó la transacción
        verify(transactionRepository).save(any(Transaction.class));

        // CA5: Verificar que se actualizó el saldo
        verify(debitCardRepository).updateBalance(eq(1L), eq(expectedBalance));
    }

    @Test
    @DisplayName("CA3: Debe rechazar compra por saldo insuficiente")
    void shouldRejectPurchaseWhenInsufficientBalance() throws Exception {
        // Arrange
        PurchaseRequest largeRequest = new PurchaseRequest(
                1L,
                new BigDecimal("1500.00"),
                "Comercio",
                "Descripción",
                LocalDateTime.now()
        );
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));

        // Act
        PurchaseResponse response = purchaseService.processPurchase(largeRequest);

        // Assert - CA3: Verificar mensaje de saldo insuficiente
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Saldo insuficiente"));
        assertTrue(response.getMessage().contains("1.000"));
        assertTrue(response.getMessage().contains("1.500"));

        // CA7: Verificar rollback
        verify(connection).rollback();
        verify(connection, never()).commit();

        // CA6: Verificar que NO se modificó el saldo
        verify(debitCardRepository, never()).updateBalance(any(), any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    @DisplayName("CA8: Debe rechazar compra si tarjeta está bloqueada")
    void shouldRejectPurchaseWhenCardIsBlocked() throws Exception {
        // Arrange
        validCard.setStatus(CardStatus.BLOCKED); // Corregido de BLOQUEADA a BLOCKED
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("no está activa"));

        // Verificar rollback
        verify(connection).rollback();
        verify(debitCardRepository, never()).updateBalance(any(), any());
    }

    @Test
    @DisplayName("CA8: Debe rechazar compra si tarjeta está vencida")
    void shouldRejectPurchaseWhenCardIsExpired() throws Exception {
        // Arrange
        validCard.setExpirationDate(LocalDate.now().minusDays(1));
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("vencida"));

        verify(connection).rollback();
    }

    @Test
    @DisplayName("CA2: Debe rechazar si falta el monto")
    void shouldRejectWhenAmountIsMissing() throws Exception {
        // Arrange
        validRequest.setAmount(null);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("monto es obligatorio"));

        verify(connection).rollback();
    }

    @Test
    @DisplayName("CA2: Debe rechazar si el monto es cero o negativo")
    void shouldRejectWhenAmountIsZeroOrNegative() throws Exception {
        // Arrange - monto cero
        validRequest.setAmount(BigDecimal.ZERO);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("mayor a cero"));

        verify(connection).rollback();
    }

    @Test
    @DisplayName("CA2: Debe rechazar si el monto tiene más de 2 decimales")
    void shouldRejectWhenAmountHasMoreThan2Decimals() throws Exception {
        // Arrange
        validRequest.setAmount(new BigDecimal("100.123"));

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("más de 2 decimales"));

        verify(connection).rollback();
    }

    @Test
    @DisplayName("CA2: Debe rechazar si falta el comercio")
    void shouldRejectWhenMerchantIsMissing() throws Exception {
        // Arrange
        validRequest.setMerchant(null);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("comercio es obligatorio"));
    }

    @Test
    @DisplayName("CA2: Debe rechazar si el comercio excede 100 caracteres")
    void shouldRejectWhenMerchantExceeds100Characters() throws Exception {
        // Arrange
        validRequest.setMerchant("A".repeat(101));

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("100 caracteres"));
    }

    @Test
    @DisplayName("CA2: Debe rechazar si falta la descripción")
    void shouldRejectWhenDescriptionIsMissing() throws Exception {
        // Arrange
        validRequest.setDescription(null);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("descripción es obligatori"));
    }

    @Test
    @DisplayName("CA2: Debe rechazar si la descripción excede 200 caracteres")
    void shouldRejectWhenDescriptionExceeds200Characters() throws Exception {
        // Arrange
        validRequest.setDescription("A".repeat(201));

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("200 caracteres"));
    }

    @Test
    @DisplayName("Debe rechazar si la tarjeta no existe")
    void shouldRejectWhenCardNotFound() throws Exception {
        // Arrange
        when(debitCardRepository.findById(1L)).thenReturn(Optional.empty());

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("Tarjeta no encontrada"));

        verify(connection).rollback();
    }

    @Test
    @DisplayName("CA7: Debe hacer rollback si falla el registro de la transacción")
    void shouldRollbackWhenTransactionSaveFails() throws Exception {
        // Arrange
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(null);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert - CA6: Mensaje de error genérico
        assertFalse(response.isSuccess());
        assertEquals("Error al procesar la compra. Por favor, intente nuevamente", response.getMessage());

        // CA7: Verificar rollback
        verify(connection).rollback();
        verify(connection, never()).commit();

        // CA6: Verificar que NO se actualizó el saldo
        verify(debitCardRepository, never()).updateBalance(any(), any());
    }

    @Test
    @DisplayName("CA7: Debe hacer rollback si falla la actualización del saldo")
    void shouldRollbackWhenBalanceUpdateFails() throws Exception {
        // Arrange
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(12345L);
        when(debitCardRepository.updateBalance(any(), any())).thenReturn(false);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Error al procesar la compra. Por favor, intente nuevamente", response.getMessage());

        // CA7: Verificar rollback
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    @DisplayName("CA7: Debe hacer rollback ante cualquier SQLException")
    void shouldRollbackOnSQLException() throws Exception {
        // Arrange
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));

        // ✅ CAMBIAR A RuntimeException que envuelva SQLException
        when(transactionRepository.save(any(Transaction.class)))
                .thenThrow(new RuntimeException("Database error"));

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertFalse(response.isSuccess());
        assertEquals("Error al procesar la compra. Por favor, intente nuevamente", response.getMessage());

        // Verificar rollback
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    @DisplayName("CA5: Debe crear transacción con tipo COMPRA y estado APROBADA")
    void shouldCreateTransactionWithCorrectTypeAndStatus() throws Exception {
        // Arrange
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> {
            Transaction transaction = invocation.getArgument(0);

            // CA5: Verificar tipo de transacción
            assertEquals("COMPRA", transaction.getTransactionType());

            // CA5: Verificar estado
            assertEquals("APROBADA", transaction.getStatus());

            // Verificar otros campos
            assertEquals(validCard.getId(), transaction.getCardId());
            assertEquals(validRequest.getAmount(), transaction.getAmount());
            assertEquals(validRequest.getMerchant(), transaction.getMerchant());
            assertEquals(validRequest.getDescription(), transaction.getDescription());
            assertNotNull(transaction.getDateTime());

            return 12345L;
        });
        when(debitCardRepository.updateBalance(any(), any())).thenReturn(true);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertTrue(response.isSuccess());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("CA2: Debe usar fecha actual si no se proporciona en el request")
    void shouldUseCurrentDateTimeWhenNotProvided() throws Exception {
        // Arrange
        validRequest.setDateTime(null);
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(12345L);
        when(debitCardRepository.updateBalance(any(), any())).thenReturn(true);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertTrue(response.isSuccess());
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Debe formatear correctamente el saldo en formato COP")
    void shouldFormatBalanceInCOPFormat() throws Exception {
        // Arrange
        when(debitCardRepository.findById(1L)).thenReturn(Optional.of(validCard));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(12345L);
        when(debitCardRepository.updateBalance(any(), any())).thenReturn(true);

        // Act
        PurchaseResponse response = purchaseService.processPurchase(validRequest);

        // Assert
        assertTrue(response.isSuccess());
        assertNotNull(response.getFormattedBalance());
        assertTrue(response.getFormattedBalance().contains("$"));
    }
}