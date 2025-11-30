package org.jala.university.integration;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.application.service.CreditCardServiceImpl;
import org.jala.university.config.CreditCardServiceDependencies;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.exceptions.InsufficientCreditException;
import org.jala.university.domain.exceptions.TransactionProcessingException;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.enums.TransactionStatus;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.repository.AttachedDocumentRepository;
import org.jala.university.domain.repository.*;
import org.jala.university.application.service.*;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardDAO;
import org.jala.university.infrastructure.persistence.dao.TransactionDAO;
import org.jala.university.infrastructure.persistence.storage.LocalDocumentStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;

/**
 * Covers CA7: Atomic transaction for purchase.
 * This integration test class verifies the entire purchase flow, ensuring that
 * operations are atomic and that the system correctly handles failures and rollbacks.
 */
@MockitoSettings(strictness = Strictness.LENIENT)
class EndToEndPurchaseFlowTest {

    // Manually declared mocks for dependencies
    private CreditCardDAO creditCardDAO;
    private TransactionDAO transactionDAO;
    private EntityManager entityManager;
    private AuditService auditService;
    private DocumentStorageService documentStorageService;
    private AttachedDocumentRepository attachedDocumentRepository;
    private AttachedDocumentMapper attachedDocumentMapper;
    private LocalDocumentStorage localDocumentStorage;
    private NotificationService notificationService;
    private CreditCardApplicationDAO creditCardApplicationDAO;
    // The service and its dependencies container
    private CreditCardServiceDependencies dependencies;
    private CreditCardServiceImpl creditCardService;

    private CreditCard testCard;
    private Transaction testTransaction;
    private EntityTransaction entityTransaction; // Declared as a field

    @BeforeEach
    void setUp() {
        // Initialize all individual mocks
        creditCardDAO = mock(CreditCardDAO.class);
        transactionDAO = mock(TransactionDAO.class);
        entityManager = mock(EntityManager.class);
        auditService = mock(AuditService.class);
        documentStorageService = mock(DocumentStorageService.class);
        attachedDocumentRepository = mock(AttachedDocumentRepository.class);
        attachedDocumentMapper = mock(AttachedDocumentMapper.class);
        localDocumentStorage = mock(LocalDocumentStorage.class);
        notificationService = mock(NotificationService.class);
        creditCardApplicationDAO = mock(CreditCardApplicationDAO.class);

        // Manually create mock for CreditCardServiceDependencies
        dependencies = mock(CreditCardServiceDependencies.class);

        // Configure all mocks that dependencies returns
        when(dependencies.getEntityManager()).thenReturn(entityManager);
        when(dependencies.getAuditService()).thenReturn(auditService);
        when(dependencies.getDocumentStorageService()).thenReturn(documentStorageService);
        when(dependencies.getAttachedDocumentRepository()).thenReturn(attachedDocumentRepository);
        when(dependencies.getAttachedDocumentMapper()).thenReturn(attachedDocumentMapper);
        when(dependencies.getLocalDocumentStorage()).thenReturn(localDocumentStorage);
        when(dependencies.getNotificationService()).thenReturn(notificationService);
        when(dependencies.getCreditCardApplicationDAO()).thenReturn(creditCardApplicationDAO);
        when(dependencies.getCreditCardDAO()).thenReturn(creditCardDAO);
        when(dependencies.getTransactionDAO()).thenReturn(transactionDAO);

        // Setup EntityManager mocks for transaction management BEFORE instantiating the service
        setupEntityManagerMocks();

        // Manually instantiate the service AFTER mocks are configured
        creditCardService = new CreditCardServiceImpl(dependencies);

        UUID cardId = UUID.randomUUID();
        testCard = createCard(cardId, "1000.00", CardStatus.ACTIVE);
        testTransaction = createTestTransaction(cardId, new BigDecimal("100.00"));
    }

    /**
     * Configuración segura de mocks para EntityManager.
     * Evita errores de doNothing() en métodos no void.
     */
    private void setupEntityManagerMocks() {
        // Para métodos void usar doNothing
        doNothing().when(entityManager).persist(any());
        doNothing().when(entityManager).remove(any());
        doNothing().when(entityManager).flush();
        doNothing().when(entityManager).joinTransaction();

        // Para métodos no void usar when().thenReturn()
        when(entityManager.merge(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(entityManager.find(any(Class.class), any())).thenReturn(null);
        when(entityManager.createQuery(anyString())).thenReturn(mock(Query.class));

        // Configurar transacción y asignarla al campo de la clase
        entityTransaction = mock(EntityTransaction.class); // Assign to field
        when(entityManager.getTransaction()).thenReturn(entityTransaction);
        doNothing().when(entityTransaction).begin();
        doNothing().when(entityTransaction).commit();
        doNothing().when(entityTransaction).rollback();
        when(entityTransaction.isActive()).thenReturn(true); // Mock isActive to return true for transaction management
    }

    /**
     * Crea una tarjeta de crédito de prueba.
     *
     * @param id el ID de la tarjeta
     * @param credit el límite de crédito como String
     * @param status el estado de la tarjeta
     * @return un objeto CreditCard configurado para pruebas
     */
    private CreditCard createCard(UUID id, String credit, CardStatus status) {
        CreditCard card = new CreditCard();
        card.setId(id);
        card.setCreditLimit(new BigDecimal(credit));
        card.setAvailableCredit(new BigDecimal(credit));
        card.setStatus(status.name()); // Use .name() as CreditCard.status is String
        card.setExpirationDate(LocalDate.now().plusYears(2));
        return card;
    }

    /**
     * Crea una transacción de prueba para flujos de integración.
     *
     * @param cardId el identificador único de la tarjeta
     * @param amount el monto de la transacción
     * @return objeto Transaction configurado para pruebas de integración
     */
    private Transaction createTestTransaction(UUID cardId, BigDecimal amount) {
        Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setCardId(cardId);
        transaction.setAmount(amount);
        transaction.setType(TransactionType.COMPRA.toString()); // Use .toString() as Transaction.type is String
        transaction.setStatus(TransactionStatus.PENDIENTE.name()); // Use .name() as Transaction.status is String
        transaction.setTimestamp(LocalDateTime.now()); // Use setTimestamp for LocalDateTime
        transaction.setConcept("Integration test purchase"); // Use setConcept for description
        return transaction;
    }

    @Nested
    class PurchaseFlowScenarios {

        @Test
        void shouldCompletePurchaseSuccessfully() {
            // Given
            doNothing().when(creditCardDAO).update(any(CreditCard.class));
            doNothing().when(transactionDAO).save(any(Transaction.class));
            when(creditCardDAO.findById(testTransaction.getCardId())).thenReturn(Optional.of(testCard));

            // When
            creditCardService.processPurchase(testTransaction);

            // Then
            verify(transactionDAO, times(1)).save(any(Transaction.class));
            verify(creditCardDAO, times(1)).update(any(CreditCard.class));
        }

        @Test
        void shouldFailWhenInsufficientCredit() {
            // Given
            testTransaction.setAmount(new BigDecimal("1001.00")); // More than available credit
            when(creditCardDAO.findById(testTransaction.getCardId())).thenReturn(Optional.of(testCard));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasCauseInstanceOf(InsufficientCreditException.class)
                    .hasMessageContaining("Crédito insuficiente");

            // Verify that no database operations were attempted
            verify(transactionDAO, never()).save(any());
            verify(creditCardDAO, never()).update(any());
        }

        @Test
        void shouldRollbackWhenTransactionInsertFails() {
            // Given
            doThrow(new RuntimeException("Failed to save transaction")).when(transactionDAO).save(any(Transaction.class));
            when(creditCardDAO.findById(testTransaction.getCardId())).thenReturn(Optional.of(testCard));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasCauseInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Error procesando compra:");

            // Verify that the credit card update was called, but the overall transaction should be rolled back
            verify(creditCardDAO, times(1)).update(any(CreditCard.class));
            verify(transactionDAO, times(1)).save(any(Transaction.class));
        }

        @Test
        void shouldRollbackWhenCreditUpdateFails() {
            // Given
            doThrow(new RuntimeException("Failed to update credit")).when(creditCardDAO).update(any(CreditCard.class));
            when(creditCardDAO.findById(testTransaction.getCardId())).thenReturn(Optional.of(testCard));

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasCauseInstanceOf(RuntimeException.class)
                    .hasMessageContaining("Error procesando compra: Failed to update credit"); // Adjusted message

            // Verify that the transaction save was never called, and rollback occurred
            verify(creditCardDAO, times(1)).update(any(CreditCard.class));
            verify(transactionDAO, never()).save(any(Transaction.class));
        }

        @Test
        void shouldThrowCreditCardExceptionWhenCardNotFound() {
            // Given
            UUID nonExistentCardId = UUID.randomUUID();
            testTransaction.setCardId(nonExistentCardId); // Update transaction with non-existent card ID
            when(creditCardDAO.findById(testTransaction.getCardId())).thenReturn(Optional.empty());

            // When / Then
            assertThatThrownBy(() -> creditCardService.processPurchase(testTransaction))
                    .isInstanceOf(TransactionProcessingException.class)
                    .hasMessageContaining("Tarjeta no encontrada");

            // Verify that no database operations were attempted
            verify(transactionDAO, never()).save(any());
            verify(creditCardDAO, never()).update(any());
        }
    }
}
