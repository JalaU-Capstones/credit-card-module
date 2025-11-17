package org.jala.university.application.usecases;

import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.entity.UserAccount;
import org.jala.university.domain.enums.TransactionStatus;
import org.jala.university.application.dto.ReceiptDTO;
import org.jala.university.domain.repository.TransactionRepository;
import org.jala.university.application.service.ReceiptGeneratorService;
import org.jala.university.application.service.EmailService;
import org.jala.university.application.service.ReceiptAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Fase RED: Tests que definen el comportamiento esperado,
 * pero aún NO hay implementación real ni mocks funcionando.
 */
final class GenerarReciboUseCaseTest {

    private TransactionRepository repository;
    private ReceiptGeneratorService generator;
    private EmailService emailService;
    private ReceiptAuditService auditService;
    private GenerarReciboUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = null;
        generator = null;
        emailService = null;
        auditService = null;

        useCase = new GenerarReciboUseCase(
                repository,
                generator,
                emailService,
                auditService
        );
    }

    @Test
    void generarComprobante_debeRetornarDTO_siTransaccionAprobada() {
        Long id = 10L;
        ReceiptDTO dto = useCase.generarComprobante(id);

        assertNotNull(dto);
        assertNotNull(dto.getNumeroTransaccion());
        assertNotNull(dto.getEstado());
    }

    @Test
    void generarComprobante_debeFallar_siTransaccionNoAprobada() {
        Long id = 20L;

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> useCase.generarComprobante(id)
        );

        assertTrue(
                ex.getMessage().contains("No es posible generar un comprobante")
        );
    }

    @Test
    void enviarComprobanteAlCorreo_debeSimularEnvio() {
        Long id = 30L;

        assertDoesNotThrow(() -> useCase.enviarComprobanteAlCorreo(id));
    }

    @Test
    void comprobanteDebeContenerCamposMinimos() {
        Long id = 40L;
        ReceiptDTO dto = useCase.generarComprobante(id);

        assertNotNull(dto.getNumeroTransaccion());
        assertNotNull(dto.getTipo());
        assertNotNull(dto.getFechaHora());
        assertNotNull(dto.getNombreTitular());
        assertNotNull(dto.getHash());
    }

    @Test
    void soloTransaccionesAprobadas_puedenGenerarComprobante() {
        Long id = 50L;

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> useCase.generarComprobante(id)
        );

        assertTrue(ex.getMessage().contains("No es posible generar"));
    }
}
