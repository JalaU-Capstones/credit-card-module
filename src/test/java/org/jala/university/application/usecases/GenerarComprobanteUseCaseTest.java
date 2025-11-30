package org.jala.university.application.usecases;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.ReceiptGeneratorService;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.repository.TransactionRepository;
import org.jala.university.domain.repository.UserPort;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class GenerarComprobanteUseCaseTest {

    private TransactionRepository repository;
    private UserPort userPort;
    private ReceiptGeneratorService generator;
    private NotificationService notification;
    private AuditService audit;

    private GenerarComprobanteUseCase useCase;

    @BeforeEach
    void init() {
        repository = mock(TransactionRepository.class);
        userPort = mock(UserPort.class);
        generator = mock(ReceiptGeneratorService.class);
        notification = mock(NotificationService.class);
        audit = mock(AuditService.class);

        useCase = new GenerarComprobanteUseCase(
                repository,
                userPort,
                generator,
                notification,
                audit
        );
    }

    @Test
    void generarRecibo_debeGenerarYNotificar_correctamente() {
        UUID txId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Transaction tx = crearTransaccionMock(txId, userId);
        User user = crearUsuarioMock(userId);
        ReceiptDTO dto = crearReceiptMock(txId);

        when(repository.findById(txId)).thenReturn(tx);
        when(userPort.findById(userId)).thenReturn(user);
        when(generator.generateReceipt(tx)).thenReturn(dto);

        ReceiptDTO result = useCase.generateReceipt(txId.toString());

        assertNotNull(result);
        assertEquals(dto.getId(), result.getId());
        assertEquals(dto.getTransactionId(), result.getTransactionId()); // Added assertion for transactionId
        assertEquals(dto.getMerchantName(), result.getMerchantName()); // Changed from getComercio
        assertEquals(dto.getAmount(), result.getAmount()); // Changed from getMonto

        verify(generator, times(1)).generateReceipt(tx);
        verify(notification, times(1)).sendReceiptEmail(user.getEmail(), dto);
        verify(audit, times(1)).auditReceiptGeneration(txId.toString());
    }

    @Test
    void generarRecibo_lanzaExcepcion_siTransaccionNoExiste() {
        UUID txId = UUID.randomUUID();
        when(repository.findById(txId)).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.generateReceipt(txId.toString())
        );

        verify(generator, never()).generateReceipt(any());
        verify(notification, never()).sendReceiptEmail(any(), any());
        verify(audit, never()).auditReceiptGeneration(any());
    }

    @Test
    void generarRecibo_lanzaExcepcion_siTransaccionNoEsAprobada() {
        UUID txId = UUID.randomUUID();
        Transaction tx = crearTransaccionMock(txId, UUID.randomUUID());
        tx.setStatus("RECHAZADA");

        when(repository.findById(txId)).thenReturn(tx);

        assertThrows(IllegalStateException.class,
                () -> useCase.generateReceipt(txId.toString())
        );
    }

    // ----------------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------------

    private Transaction crearTransaccionMock(UUID id, UUID userId) {
        Transaction tx = new Transaction();
        tx.setId(id);
        tx.setUserId(userId);
        tx.setCardId(UUID.randomUUID());
        tx.setType("COMPRA");
        tx.setAmount(new BigDecimal("100.50"));
        tx.setCommercialName("TIENDA XYZ");
        tx.setConcept("COMPRA DE PRUEBA");
        tx.setTimestamp(LocalDateTime.now());
        tx.setStatus("APROBADA");
        return tx;
    }

    private User crearUsuarioMock(UUID userId) {
        User user = new User();
        user.setId(userId);
        user.setEmail("test@example.com");
        return user;
    }

    /**
     * Helper para crear un ReceiptDTO mock.
     * Adaptado para usar los setters del ReceiptDTO real.
     */
    private ReceiptDTO crearReceiptMock(UUID transactionId) {
        ReceiptDTO dto = new ReceiptDTO();
        dto.setId(UUID.randomUUID()); // Generar un UUID para el ID del recibo
        dto.setTransactionId(transactionId.toString()); // Usar el UUID de la transacción como transactionId
        dto.setAmount(new BigDecimal("100.50"));
        dto.setMerchantName("TIENDA XYZ");
        dto.setIssueDate(LocalDateTime.now());
        // cardNumber no se usa en este test, se puede dejar nulo o establecer un valor ficticio si es necesario
        return dto;
    }
}
