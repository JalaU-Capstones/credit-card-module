package org.jala.university.application.usecases;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.application.service.AuditService;
import org.jala.university.application.service.NotificationService;
import org.jala.university.application.service.ReceiptGeneratorService;
import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.entity.UserAccount;
import org.jala.university.domain.enums.TransactionStatus;
import org.jala.university.domain.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GenerarComprobanteUseCaseTest {

    private TransactionRepository repository;
    private ReceiptGeneratorService generator;
    private NotificationService notification;
    private AuditService audit;

    private GenerarComprobanteUseCase useCase;

    @BeforeEach
    void init() {
        repository = mock(TransactionRepository.class);
        generator = mock(ReceiptGeneratorService.class);
        notification = mock(NotificationService.class);
        audit = mock(AuditService.class);

        useCase = new GenerarComprobanteUseCase(
                repository,
                generator,
                notification,
                audit
        );
    }

    @Test
    void generarRecibo_debeGenerarYNotificar_correctamente() {
        Long txId = 10L;

        Transaction tx = crearTransaccionMock();
        ReceiptDTO dto = crearReceiptMock();

        // CORRECCIÓN: findById devuelve Transaction directamente, no Optional
        when(repository.findById(txId)).thenReturn(tx);
        when(generator.generateReceipt(tx)).thenReturn(dto);

        ReceiptDTO result = useCase.generateReceipt(String.valueOf(txId));

        assertNotNull(result);
        assertEquals(dto.getId(), result.getId());
        assertEquals(dto.getComercio(), result.getComercio());
        assertEquals(dto.getMonto(), result.getMonto());
        assertEquals(dto.getFecha(), result.getFecha());
        assertEquals(dto.getEstado(), result.getEstado());

        verify(generator, times(1)).generateReceipt(tx);
        verify(notification, times(1)).sendReceiptEmail(tx.getUsuario().getEmail(), dto);
        verify(audit, times(1)).auditReceiptGeneration(String.valueOf(txId));
    }

    @Test
    void generarRecibo_lanzaExcepcion_siTransaccionNoExiste() {
        Long txId = 999L;

        // CORRECCIÓN: findById devuelve null si no existe
        when(repository.findById(txId)).thenReturn(null);

        assertThrows(
                IllegalArgumentException.class,
                () -> useCase.generateReceipt(String.valueOf(txId))
        );

        verify(generator, never()).generateReceipt(any());
        verify(notification, never()).sendReceiptEmail(any(), any());
        verify(audit, never()).auditReceiptGeneration(any());
    }

    @Test
    void generarRecibo_lanzaExcepcion_siTransaccionNoEsAprobada() {
        Transaction tx = crearTransaccionMock();
        tx.setEstado(TransactionStatus.RECHAZADA);

        when(repository.findById(tx.getId())).thenReturn(tx);

        assertThrows(IllegalStateException.class,
                () -> useCase.generateReceipt(String.valueOf(tx.getId()))
        );
    }

    // ----------------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------------

    private Transaction crearTransaccionMock() {
        Transaction tx = new Transaction();
        tx.setId(10L);
        tx.setMonto(100.50);
        tx.setTipo("COMPRA");
        tx.setComercio("TIENDA XYZ");
        tx.setFechaHora("2025-10-10 12:30");
        tx.setEstado(TransactionStatus.APROBADA);
        tx.setUltimos4("1234");

        UserAccount usuario = new UserAccount("Juan Perez", "test@mail.com");

        tx.setUsuario(usuario);

        return tx;
    }

    private ReceiptDTO crearReceiptMock() {
        return new ReceiptDTO
                .Builder()
                .id(10L)
                .monto(100.50)
                .comercio("TIENDA XYZ")
                .fecha("2025-10-10 12:30")
                .estado("APROBADA")
                .build();
    }
}
