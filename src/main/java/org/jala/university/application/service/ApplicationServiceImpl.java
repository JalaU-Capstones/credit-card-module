package org.jala.university.application.service;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.repository.SolicitudRepository; // Importar la interfaz de dominio
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of the {@link ApplicationService} interface.
 * This service handles the business logic related to credit card applications,
 * interacting with the persistence layer through {@link SolicitudRepository}.
 */
@Service
public class ApplicationServiceImpl implements ApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationServiceImpl.class);

    private final SolicitudRepository solicitudRepository; // Inyectar la interfaz de dominio
    private final CreditCardService creditCardService; // Inject CreditCardService

    /**
     * Constructs an {@code ApplicationServiceImpl} with the necessary dependencies.
     *
     * @param solicitudRepository The domain repository for credit card application persistence.
     * @param creditCardService The service for credit card related operations, including document storage.
     */
    @Autowired
    public ApplicationServiceImpl(SolicitudRepository solicitudRepository, CreditCardService creditCardService) {
        this.solicitudRepository = solicitudRepository;
        this.creditCardService = creditCardService;
    }

    /**
     * Retrieves all credit card applications for a given user ID.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link CreditCardApplication} objects.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> getApplicationsByUserId(UUID userId) {
        LOGGER.debug("Attempting to retrieve all applications for user ID: {}", userId);
        List<CreditCardApplication> applications = solicitudRepository.findByUserId(userId);
        LOGGER.info("Found {} applications for user ID: {}", applications.size(), userId);
        return applications;
    }

    /**
     * Retrieves all pending credit card applications for a given user ID.
     * A pending application is one that has been submitted but not yet approved or rejected.
     * This method considers applications with status PENDIENTE, ENVIADA, or EN_REVISION as pending.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link CreditCardApplication} objects with PENDIENTE, ENVIADA, or EN_REVISION status.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> getPendingApplicationsByUserId(UUID userId) {
        LOGGER.debug("Attempting to retrieve pending applications for user ID: {}", userId);
        // Definir los estados que se consideran "pendientes"
        List<EstadoSolicitud> pendingStatuses = Arrays.asList(
                EstadoSolicitud.PENDIENTE, EstadoSolicitud.ENVIADA, EstadoSolicitud.EN_REVISION);

        // Filtrar las aplicaciones por userId y por los estados pendientes
        List<CreditCardApplication> pendingApplications = solicitudRepository.findByUserId(userId).stream()
                .filter(app -> pendingStatuses.contains(app.getStatus()))
                .collect(Collectors.toList());

        LOGGER.info("Found {} pending applications for user ID: {}", pendingApplications.size(), userId);
        return pendingApplications;
    }

    /**
     * Saves a new credit card application or updates an existing one.
     * This method now delegates to CreditCardService to handle document storage.
     *
     * @param application The {@link CreditCardApplication} object to save.
     * @return The saved {@link CreditCardApplication} object, potentially with updated ID or status.
     */
    @Override
    @Transactional
    public CreditCardApplication saveApplication(CreditCardApplication application) {
        LOGGER.info("Saving application for user ID: {}", application.getUserId());
        // Delegate to CreditCardService to handle document storage
        CreditCardApplication savedApplication = creditCardService.saveWithDocuments(application);
        LOGGER.debug("Application saved successfully with ID: {}", savedApplication.getId());
        return savedApplication;
    }

    /**
     * Retrieves a credit card application by its unique identifier.
     *
     * @param id The unique identifier of the application.
     * @return An {@link Optional} containing the {@link CreditCardApplication} if found,
     *         or an empty {@link Optional} otherwise.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<CreditCardApplication> getApplicationById(UUID id) {
        LOGGER.debug("Attempting to retrieve application by ID: {}", id);
        Optional<CreditCardApplication> application = solicitudRepository.findById(id);
        if (application.isPresent()) {
            LOGGER.info("Application found with ID: {}", id);
        } else {
            LOGGER.warn("Application not found with ID: {}", id);
        }
        return application;
    }
}
