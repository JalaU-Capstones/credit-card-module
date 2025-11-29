package org.jala.university.application.mapper;

import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.dto.SolicitudDto;
import org.jala.university.domain.entity.AttachedDocument;
import org.jala.university.domain.entity.CreditCardApplication;

import java.util.stream.Collectors;

/**
 * Mapper between domain entities and DTOs.
 */
public final class SolicitudMapper {

    /**
     * Converts a CreditCardApplication entity to a SolicitudDto.
     * @param application The CreditCardApplication entity.
     * @return The SolicitudDto.
     */
    public SolicitudDto toDto(CreditCardApplication application) {
        SolicitudDto dto = new SolicitudDto();

        dto.setId(application.getId() != null ? application.getId().toString() : null);
        dto.setClienteId(application.getUserId() != null ? application.getUserId().toString() : null);
        dto.setNombreCliente(application.getFullName());
        dto.setEstado(application.getStatus() != null ? application.getStatus().name() : null);

        // Map personal data
        // Assuming full name can be split into first and last names
        String[] names = application.getFullName() != null
            ? application.getFullName().split(" ", 2) : new String[]{null, null};
        dto.setNombres(names[0]);
        dto.setApellidos(names.length > 1 ? names[1] : null);
        dto.setDni(application.getDocumentNumber());
        dto.setTelefono(application.getPhoneNumber());
        // Email is not directly in CreditCardApplication, setting to null
        dto.setEmail(null);
        // Construct full address
        String fullAddress = String.join(", ",
                application.getAddressStreet() != null ? application.getAddressStreet() : "",
                application.getAddressNumber() != null ? application.getAddressNumber() : "",
                application.getAddressZone() != null ? application.getAddressZone() : "",
                application.getAddressCity() != null ? application.getAddressCity() : "",
                application.getAddressCountry() != null ? application.getAddressCountry() : ""
        ).trim();
        dto.setDireccion(fullAddress.isEmpty() ? null : fullAddress);

        // Map employment information
        dto.setEmpresa(application.getCompanyName());
        dto.setCargo(application.getPosition());
        dto.setAntiguedadMeses(application.getEmploymentTenureMonths());
        dto.setTipoContrato(application.getContractType());
        // Company phone is not directly in CreditCardApplication, setting to null
        dto.setTelefonoEmpresa(null);

        // Map financial information
        dto.setIngresoMensual(application.getMonthlyIncome() != null
            ? application.getMonthlyIncome() : 0.0);
        // EgresoMensual is not directly in CreditCardApplication, setting to 0.0
        dto.setEgresoMensual(0.0);
        dto.setOtrosIngresos(application.getOtherIncome() != null
            ? application.getOtherIncome() : 0.0);
        // TieneDeudasActuales is not directly in CreditCardApplication, setting to false
        dto.setTieneDeudasActuales(false);
        // MontoDeudasActuales is not directly in CreditCardApplication, setting to 0.0
        dto.setMontoDeudasActuales(0.0);
        // CapacidadPago needs custom logic, setting to 0.0 for now
        dto.setCapacidadPago(0.0);

        // Map documents
        dto.setDocumentos(
                application.getAttachedDocuments().stream()
                        .map(this::attachedDocumentToDto)
                        .collect(Collectors.toList())
        );

        // Evaluation data
        // LimiteCreditoMaximo is not directly in CreditCardApplication, setting to 0.0
        dto.setLimiteCreditoMaximo(0.0);
        dto.setLimiteCredito(application.getCreditLimit() != null
            ? application.getCreditLimit() : 0.0);
        dto.setFechaEnvio(application.getCreatedAt()); // Use getCreatedAt from BaseEntity

        // Evaluation is not directly in CreditCardApplication, setting to null
        dto.setEvaluacion(null);

        return dto;
    }

    /**
     * Converts an AttachedDocument entity to an AttachedDocumentDto.
     * @param doc The AttachedDocument entity.
     * @return The AttachedDocumentDto.
     */
    private AttachedDocumentDto attachedDocumentToDto(AttachedDocument doc) {
        return new AttachedDocumentDto(
                doc.getId(),
                doc.getSolicitud() != null ? doc.getSolicitud().getId() : null, // CAMBIO AQUI
                doc.getClienteId(),
                doc.getDocumentType(),
                doc.getDocumentFormat(),
                doc.getFileName(),
                doc.getUrlStorage(),
                doc.getDocumentSize(),
                doc.getCreatedAt(), // Use getCreatedAt from BaseEntity
                doc.getUpdatedAt(), // Use getUpdatedAt from BaseEntity
                doc.getUploadedAt()
        );
    }
}
