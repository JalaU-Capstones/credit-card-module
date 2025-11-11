package org.jala.university.infrastructure.persistence;

import org.jala.university.domain.entities.Documento;
import org.jala.university.domain.entities.Solicitud;
import org.jala.university.domain.enums.TipoContrato;
import org.jala.university.domain.enums.TipoDocumento;
import org.jala.university.domain.valueobjects.ClienteId;
import org.jala.university.domain.valueobjects.DatosPersonales;
import org.jala.university.domain.valueobjects.Direccion;
import org.jala.university.domain.valueobjects.DocumentoId;
import org.jala.university.domain.valueobjects.Email;
import org.jala.university.domain.valueobjects.InformacionFinanciera;
import org.jala.university.domain.valueobjects.InformacionLaboral;
import org.jala.university.domain.valueobjects.Money;
import org.jala.university.domain.valueobjects.SolicitudId;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Clase para cargar datos de prueba.
 */
public final class DataLoader {

    private static final int SOL1_YEAR = 1990;
    private static final int SOL1_MONTH = 5;
    private static final int SOL1_DAY = 15;
    private static final int SOL1_ANTIGUEDAD = 36;
    private static final double SOL1_INGRESO = 8000.00;
    private static final double SOL1_EGRESO = 3000.00;
    private static final double SOL1_OTROS_INGRESOS = 1000.00;
    private static final double SOL1_DEUDAS = 500.00;

    private static final int SOL2_YEAR = 1985;
    private static final int SOL2_MONTH = 8;
    private static final int SOL2_DAY = 20;
    private static final int SOL2_ANTIGUEDAD = 24;
    private static final double SOL2_INGRESO = 6000.00;
    private static final double SOL2_EGRESO = 2500.00;
    private static final double SOL2_OTROS_INGRESOS = 500.00;

    private static final int SOL3_YEAR = 1992;
    private static final int SOL3_MONTH = 3;
    private static final int SOL3_DAY = 10;
    private static final int SOL3_ANTIGUEDAD = 18;
    private static final double SOL3_INGRESO = 7000.00;
    private static final double SOL3_EGRESO = 2800.00;
    private static final double SOL3_OTROS_INGRESOS = 800.00;
    private static final double SOL3_DEUDAS = 600.00;
    private static final int SOL3_HOURS_AGO = 12;

    private DataLoader() {
        // Clase de utilidad
    }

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
                LocalDate.of(SOL1_YEAR, SOL1_MONTH, SOL1_DAY),
                "77123456",
                new Email("juan.perez@email.com"),
                new Direccion("Av. Heroínas 123", "Cochabamba", "Cochabamba", "Bolivia")
        );

        InformacionLaboral infoLaboral = new InformacionLaboral(
                "Tech Solutions SRL",
                "Desarrollador Senior",
                SOL1_ANTIGUEDAD,
                TipoContrato.INDEFINIDO,
                "44567890"
        );

        InformacionFinanciera infoFinanciera = new InformacionFinanciera(
                new Money(SOL1_INGRESO),
                new Money(SOL1_EGRESO),
                new Money(SOL1_OTROS_INGRESOS),
                true,
                new Money(SOL1_DEUDAS)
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
                LocalDate.of(SOL2_YEAR, SOL2_MONTH, SOL2_DAY),
                "77234567",
                new Email("maria.lopez@email.com"),
                new Direccion("Calle España 456", "Santa Cruz", "Santa Cruz", "Bolivia")
        );

        InformacionLaboral infoLaboral = new InformacionLaboral(
                "Comercial XYZ",
                "Gerente de Ventas",
                SOL2_ANTIGUEDAD,
                TipoContrato.INDEFINIDO,
                "33456789"
        );

        InformacionFinanciera infoFinanciera = new InformacionFinanciera(
                new Money(SOL2_INGRESO),
                new Money(SOL2_EGRESO),
                new Money(SOL2_OTROS_INGRESOS),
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
                LocalDate.of(SOL3_YEAR, SOL3_MONTH, SOL3_DAY),
                "77345678",
                new Email("roberto.gonzalez@email.com"),
                new Direccion("Calle Ballivián 789", "La Paz", "La Paz", "Bolivia")
        );

        InformacionLaboral infoLaboral = new InformacionLaboral(
                "Consultora ABC",
                "Contador Senior",
                SOL3_ANTIGUEDAD,
                TipoContrato.PLAZO_FIJO,
                "22345678"
        );

        InformacionFinanciera infoFinanciera = new InformacionFinanciera(
                new Money(SOL3_INGRESO),
                new Money(SOL3_EGRESO),
                new Money(SOL3_OTROS_INGRESOS),
                true,
                new Money(SOL3_DEUDAS)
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
                .fechaEnvio(LocalDateTime.now().minusHours(SOL3_HOURS_AGO))
                .build();
    }
}
