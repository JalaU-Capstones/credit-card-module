package org.jala.university.application.service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.jala.university.domain.repository.SolicitudRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.jala.university.domain.enums.UserRole;

/**
 * Implementation of the {@link ApplicationService} interface.
 * This service handles the business logic related to credit card applications.
 * This class is designed for extension and is not final.
 */
@Service
public class ApplicationServiceImpl implements ApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApplicationServiceImpl.class);

    /**
     * The minimum bound for the random number in the request number generation.
     */
    private static final int RANDOM_NUMBER_ORIGIN = 100;

    /**
     * The maximum bound for the random number in the request number generation.
     */
    private static final int RANDOM_NUMBER_BOUND = 1000;

    private final SolicitudRepository solicitudRepository;
    private final CreditCardService creditCardService;
    private final NotificationService notificationService;
    private final UserService userService;
    private final UserMapper userMapper;

    /**
     * Constructs an {@code ApplicationServiceImpl} with the necessary dependencies.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param solicitudRepository The repository for application persistence.
     * @param creditCardService   The service for credit card related operations.
     * @param notificationService The service for handling notifications.
     * @param userService         The service for user-related operations.
     * @param userMapper          The mapper for user entities and DTOs.
     */
    @Autowired
    public ApplicationServiceImpl(
            final SolicitudRepository solicitudRepository,
            final CreditCardService creditCardService,
            final NotificationService notificationService,
            final UserService userService,
            final UserMapper userMapper) {
        this.solicitudRepository = solicitudRepository;
        this.creditCardService = creditCardService;
        this.notificationService = notificationService;
        this.userService = userService;
        this.userMapper = userMapper;
    }

    /**
     * Retrieves all credit card applications for a given user ID.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link CreditCardApplication} objects.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> getApplicationsByUserId(final UUID userId) {
        LOGGER.debug("Attempting to retrieve all applications for user ID: {}", userId);
        List<CreditCardApplication> applications = solicitudRepository.findByUserId(userId);
        LOGGER.info("Found {} applications for user ID: {}", applications.size(), userId);
        return applications;
    }

    /**
     * Retrieves all pending credit card applications for a given user ID.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param userId The unique identifier of the user.
     * @return A list of {@link CreditCardApplication} objects with pending status.
     */
    @Override
    @Transactional(readOnly = true)
    public List<CreditCardApplication> getPendingApplicationsByUserId(final UUID userId) {
        LOGGER.debug("Attempting to retrieve pending applications for user ID: {}", userId);
        List<EstadoSolicitud> pendingStatuses = Arrays.asList(
                EstadoSolicitud.PENDIENTE, EstadoSolicitud.ENVIADA, EstadoSolicitud.EN_REVISION);

        List<CreditCardApplication> pendingApplications = solicitudRepository.findByUserId(userId).stream()
                .filter(app -> pendingStatuses.contains(app.getStatus()))
                .collect(Collectors.toList());

        LOGGER.info("Found {} pending applications for user ID: {}", pendingApplications.size(), userId);
        return pendingApplications;
    }

    /**
     * Saves an application, generates a request number, and sends notifications.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param application The {@link CreditCardApplication} object to save.
     * @return The saved {@link CreditCardApplication} object, potentially with updated ID or status.
     */
    @Override
    @Transactional
    public CreditCardApplication saveApplication(final CreditCardApplication application) {
        LOGGER.info("Saving application for user ID: {}", application.getUserId());

        if (application.getRequestNumber() == null || application.getRequestNumber().isEmpty()) {
            application.setRequestNumber(generateRequestNumber());
        }

        CreditCardApplication savedApplication = creditCardService.saveWithDocuments(application);
        LOGGER.debug("Application saved successfully with ID: {}", savedApplication.getId());

        notificationService.createNotification(
                savedApplication.getUserId(),
                "Tu solicitud ha sido enviada.",
                savedApplication.getId());

        List<UserDto> creditOfficersDto = userService.getUsersByRole(UserRole.OFICIAL_CREDITO);
        for (UserDto officerDto : creditOfficersDto) {
            notificationService.createNotification(
                    officerDto.getId(),
                    "Nueva solicitud pendiente de revisión.",
                    savedApplication.getId());
        }

        return savedApplication;
    }

    /**
     * Retrieves a credit card application by its unique identifier.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param id The unique identifier of the application.
     * @return An {@link Optional} with the {@link CreditCardApplication} if found.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<CreditCardApplication> getApplicationById(final UUID id) {
        LOGGER.debug("Attempting to retrieve application by ID: {}", id);
        Optional<CreditCardApplication> application = solicitudRepository.findById(id);
        if (application.isPresent()) {
            LOGGER.info("Application found with ID: {}", id);
        } else {
            LOGGER.warn("Application not found with ID: {}", id);
        }
        return application;
    }

    /**
     * Generates a unique human-readable request number.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return A unique string representing the request number.
     */
    private String generateRequestNumber() {
        long timestamp = Instant.now().getEpochSecond();
        int randomNum = ThreadLocalRandom.current().nextInt(RANDOM_NUMBER_ORIGIN, RANDOM_NUMBER_BOUND);
        return "REQ-" + timestamp + "-" + randomNum;
    }
}
