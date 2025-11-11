package org.jala.university.infrastructure.mappers;

import org.jala.university.application.dto.DatosPersonalesDto;
import org.jala.university.application.dto.DocumentoDto;
import org.jala.university.application.dto.EvaluacionDto;
import org.jala.university.application.dto.InformacionFinancieraDto;
import org.jala.university.application.dto.InformacionLaboralDto;
import org.jala.university.application.dto.SolicitudDto;
import org.jala.university.domain.entities.Documento;
import org.jala.university.domain.entities.Solicitud;

import java.util.stream.Collectors;

/**
 * Mapper entre entidades de dominio y DTOs.
 */
public final class SolicitudMapper {

    /**
     * Converts a Solicitud entity to a SolicitudDto.
     * @param solicitud The Solicitud entity.
     * @return The SolicitudDto.
     */
    public SolicitudDto toDto(Solicitud solicitud) {
        SolicitudDto dto = new SolicitudDto();

        dto.setId(solicitud.getId().getValue());
        dto.setClienteId(solicitud.getClienteId().getValue());
        dto.setNombreCliente(solicitud.getDatosPersonales().getNombreCompleto());
        dto.setEstado(solicitud.getEstado().getDescripcion());

        // Mapear datos personales
        DatosPersonalesDto datosDto = new DatosPersonalesDto();
        datosDto.setNombres(solicitud.getDatosPersonales().getNombres());
        datosDto.setApellidos(solicitud.getDatosPersonales().getApellidos());
        datosDto.setDni(solicitud.getDatosPersonales().getDni());
        datosDto.setTelefono(solicitud.getDatosPersonales().getTelefono());
        datosDto.setEmail(solicitud.getDatosPersonales().getEmail().getValue());
        datosDto.setDireccion(solicitud.getDatosPersonales().getDireccion().getDireccionCompleta());
        dto.setDatosPersonales(datosDto);

        // Mapear información laboral
        InformacionLaboralDto laboralDto = new InformacionLaboralDto();
        laboralDto.setEmpresa(solicitud.getInformacionLaboral().getEmpresa());
        laboralDto.setCargo(solicitud.getInformacionLaboral().getCargo());
        laboralDto.setAntiguedadMeses(solicitud.getInformacionLaboral().getAntiguedadMeses());
        laboralDto.setTipoContrato(solicitud.getInformacionLaboral().getTipoContrato().getDescripcion());
        laboralDto.setTelefonoEmpresa(solicitud.getInformacionLaboral().getTelefonoEmpresa());
        dto.setInformacionLaboral(laboralDto);

        // Mapear información financiera
        InformacionFinancieraDto financieraDto = new InformacionFinancieraDto();
        financieraDto.setIngresoMensual(solicitud.getInformacionFinanciera().getIngresoMensual().getAmount());
        financieraDto.setEgresoMensual(solicitud.getInformacionFinanciera().getEgresoMensual().getAmount());
        financieraDto.setOtrosIngresos(solicitud.getInformacionFinanciera().getOtrosIngresos().getAmount());
        financieraDto.setTieneDeudasActuales(solicitud.getInformacionFinanciera().isTieneDeudasActuales());
        financieraDto.setMontoDeudasActuales(solicitud.getInformacionFinanciera().getMontoDeudasActuales().getAmount());
        financieraDto.setCapacidadPago(solicitud.getInformacionFinanciera().calcularCapacidadPago());
        dto.setInformacionFinanciera(financieraDto);

        // Mapear documentos
        dto.setDocumentos(
                solicitud.getDocumentos().stream()
                        .map(this::documentoToDto)
                        .collect(Collectors.toList())
        );

        // Datos de evaluación
        dto.setLimiteCreditoMaximo(solicitud.getLimiteCreditoMaximo().getAmount());
        if (solicitud.getLimiteCredito() != null) {
            dto.setLimiteCredito(solicitud.getLimiteCredito().getAmount());
        }
        dto.setFechaEnvio(solicitud.getFechaEnvio());

        if (solicitud.getEvaluacion() != null) {
            EvaluacionDto evalDto = new EvaluacionDto();
            evalDto.setOficialId(solicitud.getEvaluacion().getOficialId().getValue());
            evalDto.setFechaEvaluacion(solicitud.getEvaluacion().getFechaEvaluacion());
            evalDto.setResultado(solicitud.getEvaluacion().getResultado().getDescripcion());
            evalDto.setComentarios(solicitud.getEvaluacion().getComentarios());
            dto.setEvaluacion(evalDto);
        }

        return dto;
    }

    private DocumentoDto documentoToDto(Documento doc) {
        DocumentoDto dto = new DocumentoDto();
        dto.setId(doc.getId().getValue());
        dto.setTipo(doc.getTipo().getDescripcion());
        dto.setNombreArchivo(doc.getNombreArchivo());
        dto.setRutaArchivo(doc.getRutaArchivo());
        return dto;
    }
}
