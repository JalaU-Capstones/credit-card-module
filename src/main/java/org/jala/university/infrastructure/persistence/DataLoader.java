package org.jala.university.infrastructure.persistence;

import org.jala.university.domain.entities.Documento;
import org.jala.university.domain.entities.Solicitud;
import org.jala.university.domain.enums.*;
import org.jala.university.domain.valueobjects.*;
import org.jala.university.domain.enums.TipoContrato;
import org.jala.university.domain.enums.TipoDocumento;
import org.jala.university.domain.valueobjects.*;
import org.jala.university.domain.valueobjects.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Clase para cargar datos de prueba
 */
public class DataLoader {

    public static List<Solicitud> cargarSolicitudesPrueba() {
        List<Solicitud> solicitudes = new ArrayList<>();

        solicitudes.add(crearSolicitud1());
        solicitudes.add(crearSolicitud2());
        solicitudes.add(crearSolicitud3());

        return solicitudes;
    }

    private static Solicitud crearSolicitud1() {
        DatosPersonales datosPersonales = new DatosPersonales(
                "Juan Carlos",
                "Pérez García",
                "12345678",
                LocalDate.of(1990, 5, 15),
                "77123456",
                new Email("juan.perez@email.com"),
                new Direccion("Av. Heroínas 123", "Cochabamba", "Cochabamba", "Bolivia")
        );

        InformacionLaboral infoLaboral = new InformacionLaboral(
                "Tech Solutions SRL",
                "Desarrollador Senior",
                36,
                TipoContrato.INDEFINIDO,
                "44567890"
        );

        InformacionFinanciera infoFinanciera = new InformacionFinanciera(
                new Money(8000.00),
                new Money(3000.00),
                new Money(1000.00),
                true,
                new Money(500.00)
        );

        List<Documento> documentos = Arrays.asList(
                new Documento(
                        DocumentoId.generate(),
                        TipoDocumento.IDENTIFICACION,
                        "cedula_juan.pdf",
                        "/docs/cedula_juan.pdf"
                ),
                new Documento(
                        DocumentoId.generate(),
                        TipoDocumento.COMPROBANTE_INGRESOS,
                        "boleta_pago_juan.pdf",
                        "/docs/boleta_pago_juan.pdf"
                )
        );

        return new Solicitud.Builder()
                .id(SolicitudId.generate())
                .clienteId(new ClienteId("CLI-001"))
                .datosPersonales(datosPersonales)
                .informacionLaboral(infoLaboral)
                .informacionFinanciera(infoFinanciera)
                .documentos(documentos)
                .fechaEnvio(LocalDateTime.now().minusDays(2))
                .build();
    }

    private static Solicitud crearSolicitud2() {
        DatosPersonales datosPersonales = new DatosPersonales(
                "María Luisa",
                "López Sánchez",
                "87654321",
                LocalDate.of(1985, 8, 20),
                "77234567",
                new Email("maria.lopez@email.com"),
                new Direccion("Calle España 456", "Santa Cruz", "Santa Cruz", "Bolivia")
        );

        InformacionLaboral infoLaboral = new InformacionLaboral(
                "Comercial XYZ",
                "Gerente de Ventas",
                24,
                TipoContrato.INDEFINIDO,
                "33456789"
        );

        InformacionFinanciera infoFinanciera = new InformacionFinanciera(
                new Money(6000.00),
                new Money(2500.00),
                new Money(500.00),
                false,
                new Money(0.00)
        );

        List<Documento> documentos = Arrays.asList(
                new Documento(
                        DocumentoId.generate(),
                        TipoDocumento.IDENTIFICACION,
                        "cedula_maria.pdf",
                        "/docs/cedula_maria.pdf"
                ),
                new Documento(
                        DocumentoId.generate(),
                        TipoDocumento.COMPROBANTE_INGRESOS,
                        "recibo_sueldo_maria.pdf",
                        "/docs/recibo_sueldo_maria.pdf"
                ),
                new Documento(
                        DocumentoId.generate(),
                        TipoDocumento.REPORTE_RIESGO,
                        "reporte_infocred_maria.pdf",
                        "/docs/reporte_infocred_maria.pdf"
                )
        );

        return new Solicitud.Builder()
                .id(SolicitudId.generate())
                .clienteId(new ClienteId("CLI-002"))
                .datosPersonales(datosPersonales)
                .informacionLaboral(infoLaboral)
                .informacionFinanciera(infoFinanciera)
                .documentos(documentos)
                .fechaEnvio(LocalDateTime.now().minusDays(1))
                .build();
    }

    private static Solicitud crearSolicitud3() {
        DatosPersonales datosPersonales = new DatosPersonales(
                "Roberto",
                "González Flores",
                "45678912",
                LocalDate.of(1992, 3, 10),
                "77345678",
                new Email("roberto.gonzalez@email.com"),
                new Direccion("Calle Ballivián 789", "La Paz", "La Paz", "Bolivia")
        );

        InformacionLaboral infoLaboral = new InformacionLaboral(
                "Consultora ABC",
                "Contador Senior",
                18,
                TipoContrato.PLAZO_FIJO,
                "22345678"
        );

        InformacionFinanciera infoFinanciera = new InformacionFinanciera(
                new Money(7000.00),
                new Money(2800.00),
                new Money(800.00),
                true,
                new Money(600.00)
        );

        List<Documento> documentos = Arrays.asList(
                new Documento(
                        DocumentoId.generate(),
                        TipoDocumento.IDENTIFICACION,
                        "cedula_roberto.pdf",
                        "/docs/cedula_roberto.pdf"
                ),
                new Documento(
                        DocumentoId.generate(),
                        TipoDocumento.COMPROBANTE_INGRESOS,
                        "boleta_roberto.pdf",
                        "/docs/boleta_roberto.pdf"
                )
        );

        return new Solicitud.Builder()
                .id(SolicitudId.generate())
                .clienteId(new ClienteId("CLI-003"))
                .datosPersonales(datosPersonales)
                .informacionLaboral(infoLaboral)
                .informacionFinanciera(infoFinanciera)
                .documentos(documentos)
                .fechaEnvio(LocalDateTime.now().minusHours(12))
                .build();
    }
}