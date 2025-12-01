package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jala.university.application.dto.AttachedDocumentDto;
import org.jala.university.application.mapper.AttachedDocumentMapper;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.enums.OperationType;
import org.jala.university.domain.repository.CreditCardApplicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación del servicio para la gestión de solicitudes de tarjeta de crédito.
 * Proporciona la lógica de negocio para procesar solicitudes, incluyendo la validación,
 * cálculo de límites y la gestión de documentos adjuntos.
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Service
public class CreditCardApplicationServiceImpl implements CreditCardApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardApplicationServiceImpl.class);

    private static final double CREDIT_PERCENTAGE = 0.4;
    private static final int UNIQUE_PART_LENGTH = 6;

    private final EntityManager entityManager;
    private final AuditService auditService;
    private final DocumentStorageService documentStorageService;
    private final AttachedDocumentMapper attachedDocumentMapper;
    private final NotificationService notificationService;
    private final CreditCardApplicationRepository creditCardApplicationRepository;
    private final AttachedDocumentService attachedDocumentService;

    /**
     * Constructor para CreditCardApplicationServiceImpl.
     *
     * @param entityManager El EntityManager para operaciones de persistencia.
     * @param auditService El servicio de auditoría para registrar eventos.
     * @param documentStorageService el servicio de almacenamiento de documentos
     * @param attachedDocumentMapper el mapper de documentos adjuntos
     * @param notificationService El servicio de notificación.
     * @param creditCardApplicationRepository El repositorio para operaciones de persistencia
     *                                        de CreditCardApplication.
     * @param attachedDocumentService El servicio para la gestión de documentos adjuntos.
     */
    public CreditCardApplicationServiceImpl(
        final EntityManager entityManager,
        final AuditService auditService,
        final DocumentStorageService documentStorageService,
        final AttachedDocumentMapper attachedDocumentMapper,
        final NotificationService notificationService,
        final CreditCardApplicationRepository creditCardApplicationRepository,
        final AttachedDocumentService attachedDocumentService) {
        this.entityManager = entityManager;
        this.auditService = auditService;
        this.documentStorageService = documentStorageService;
        this.attachedDocumentMapper = attachedDocumentMapper;
        this.notificationService = notificationService;
        this.creditCardApplicationRepository = creditCardApplicationRepository;
        this.attachedDocumentService = attachedDocumentService;
    }

    /**
     * Envía una solicitud de tarjeta de crédito para su procesamiento.
     *
     * @param application La solicitud de tarjeta de crédito a enviar.
     * @return La solicitud de tarjeta de crédito enviada.
     */
    @Override
    @Transactional
    public CreditCardApplication submitRequest(final CreditCardApplication application) {
        application.setSubmittedAt(LocalDateTime.now());
        application.setRequestNumber(generateRequestNumber(application.getSubmittedAt()));
        application.setStatus(EstadoSolicitud.ENVIADA);

        notificationService.notifyChange(application);

        CreditCardApplication savedApplication = creditCardApplicationRepository.save(application);
        auditService.registerLog("SYSTEM", LocalDateTime.now(),
                OperationType.CREAR_SOLICITUD, savedApplication.getId().toString());

        return savedApplication;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CreditCardApplication saveWithDocuments(CreditCardApplication application,
        List<AttachedDocumentDto> documents) {
        // 1. Guardar la solicitud principal
        CreditCardApplication savedApplication = creditCardApplicationRepository.save(application);

        // 2. Procesar y guardar documentos si existen
        if (documents != null && !documents.isEmpty()) {
            for (AttachedDocumentDto documentDto : documents) {
                try {
                    FileData fileData = new FileData(
                        documentDto.getFileName(),
                        null, // El contenido del archivo no está en el DTO
                        documentDto.getFileSize(),
                        null // El tipo de contenido no está en el DTO
                    );
                    attachedDocumentService.saveDocumentForApplication(
                        fileData,
                        savedApplication.getId(),
                        documentDto.getDocumentType(),
                        documentDto.getClienteId()
                    );
                } catch (IOException e) {
                    LOGGER.error("Error saving document: {}", documentDto.getFileName(), e);
                    // Manejar la excepción, por ejemplo, lanzando una excepción personalizada
                }
            }
        }

        return savedApplication;
    }

    /**
     * Busca una solicitud de tarjeta de crédito por su identificador único.
     *
     * @param id El ID de la solicitud a buscar.
     * @return Un Optional que contiene la solicitud encontrada, o vacío si no se encuentra.
     */
    @Override
    public Optional<CreditCardApplication> findById(final UUID id) {
        return creditCardApplicationRepository.findById(id);
    }

    /**
     * Valida el límite de crédito solicitado contra el límite máximo permitido.
     *
     * @param requested El límite de crédito solicitado por el usuario.
     * @param max El límite de crédito máximo permitido.
     * @return true si el límite solicitado es válido, false en caso contrario.
     */
    @Override
    public boolean validateCreditLimit(final double requested, final double max) {
        return requested <= max;
    }

    /**
     * Calcula el límite de crédito máximo basado en el ingreso mensual.
     *
     * @param salary El ingreso mensual del solicitante.
     * @return El límite de crédito máximo calculado.
     */
    @Override
    public double calculateMaxLimit(final double salary) {
        if (salary <= 0) {
            throw new IllegalArgumentException("Monthly income must be greater than zero.");
        }
        return salary * CREDIT_PERCENTAGE;
    }

    /**
     * Actualiza una solicitud de tarjeta de crédito existente.
     *
     * @param application La aplicación con los detalles actualizados.
     * @return La solicitud de tarjeta de crédito actualizada.
     */
    @Override
    @Transactional
    public CreditCardApplication updateCreditCardApplication(final CreditCardApplication application) {
        return creditCardApplicationRepository.save(application);
    }

    /**
     * Actualiza una solicitud de tarjeta de crédito con un ID de usuario específico.
     *
     * @param application La solicitud de tarjeta de crédito a actualizar.
     * @param userId El ID del usuario asociado con la solicitud.
     */
    @Override
    public void updateApplication(final CreditCardApplication application, final UUID userId) {
        application.setUserId(userId);
        creditCardApplicationRepository.save(application);
    }

    /**
     * Genera un número de solicitud único basado en la fecha de envío y un UUID.
     *
     * @param submissionDate La fecha y hora de envío de la solicitud.
     * @return Un String que representa el número de solicitud generado.
     */
    private String generateRequestNumber(final LocalDateTime submissionDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = submissionDate.format(formatter);
        String uniquePart = UUID.randomUUID().toString().substring(0, UNIQUE_PART_LENGTH).toUpperCase();
        return String.format("SOL-%s-%s", datePart, uniquePart);
    }
}
