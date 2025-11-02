package org.jala.university.application.service;

import org.jala.university.application.dto.SampleEntityDto;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.dto.ValidationError;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.application.mapper.SampleEntityMapper;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.SampleEntity;
import org.jala.university.domain.entity.SectionType;
import org.jala.university.domain.repository.SampleEntityRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public final class CreditCardServiceImpl implements CreditCardService {
    // Note: Replace this mock with a real repository implementation.
    private final Map<UUID, CreditCardApplication> applicationDatabase = new HashMap<>();

    private final SampleEntityRepository sampleEntityRepository;
    private final SampleEntityMapper sampleEntityMapper;
    private final AuditService auditService;
    private static final double CREDIT_PERCENTAGE = 0.4;
    // Constant for the length of the unique part of the request number
    private static final int UNIQUE_PART_LENGTH = 6;
    // Constant for converting nanoseconds to milliseconds
    private static final long NANOS_TO_MILLIS = 1_000_000;

    public CreditCardServiceImpl(
            SampleEntityRepository sampleEntityRepository,
            SampleEntityMapper sampleEntityMapper,
            AuditService auditService) {
        this.sampleEntityRepository = sampleEntityRepository;
        this.sampleEntityMapper = sampleEntityMapper;
        this.auditService = auditService;
    }

    @Override
    public SampleEntityDto doSomething(SampleEntityDto sampleEntityDto) {
        SampleEntity saved = sampleEntityRepository.save(sampleEntityMapper.mapFrom(sampleEntityDto));
        return sampleEntityMapper.mapTo(saved);
    }

    @Override
    public ValidationResult validatePreviousSteps(CreditCardApplication application) {
        // This logic remains for preliminary checks before submission.
        if (application == null || !application.isStarted()) {
            return new ValidationResult(false, "Debe iniciar la solicitud antes de enviarla.");
        }
        // ... other validations
        return new ValidationResult(true, null);
    }

    @Override
    public UpdateResultDTO submitRequest(CreditCardApplication application) {
        long startTime = System.nanoTime(); // Start timing

        // 1. Perform validation before proceeding
        List<ValidationError> errors = collectValidationErrors(application);
        if (!errors.isEmpty()) {
            String errorMessage = "No se puede enviar la solicitud. Falta completar las siguientes secciones:\n"
                    + errors.stream()
                          .map(ValidationError::getMessage)
                          .collect(Collectors.joining("\n- ", "- ", ""));
            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / NANOS_TO_MILLIS; // milliseconds
            System.out.println("Submit request (validation failed) took: " + duration + " ms");
            return new UpdateResultDTO(false, errorMessage);
        }

        // 2. Generate unique request number and submission date
        application.setRequestId(UUID.randomUUID());
        application.setSubmissionDate(LocalDateTime.now());
        application.setRequestNumber(generateRequestNumber(application.getSubmissionDate()));

        // 3. Update status
        application.setStatus("EN_REVISION");

        // 4. Save to our mock database
        applicationDatabase.put(application.getRequestId(), application);

        // 5. Register audit log (asynchronously in a real scenario)
        // For now, we use a mock user ID.
        auditService.registerLog(
                "USR-1045",
                application.getSubmissionDate(),
                "Envió solicitud de tarjeta",
                application.getRequestNumber());

        // 6. Return a success result
        String successMessage = String.format(
                "Solicitud enviada y en revisión. Su número de solicitud es: %s",
                application.getRequestNumber()
        );

        long endTime = System.nanoTime(); // End timing
        long duration = (endTime - startTime) / NANOS_TO_MILLIS; // milliseconds
        System.out.println("Submit request (success) took: " + duration + " ms");

        return new UpdateResultDTO(true, successMessage);
    }

    @Override
    public List<ValidationError> collectValidationErrors(CreditCardApplication application) {
        List<ValidationError> errors = new ArrayList<>();

        // Future work: Integrate with HU2 real validation
        if (!application.isFormComplete()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, null));
        }

        // Future work: Integrate with HU3 real validation
        if (!application.areDocumentsAttached()) {
            errors.add(new ValidationError(SectionType.DOCUMENTS, null));
        }

        // Future work: Integrate with HU4 real validation
        if (application.getCreditLimit() <= 0) {
            errors.add(new ValidationError(SectionType.CREDIT_LIMIT, null));
        }
        return errors;
    }

    @Override
    public UpdateResultDTO updateRequestStatusToReview(UUID requestId) {
        // Future work: Replace this with a real database lookup.
        if (!applicationDatabase.containsKey(requestId)) {
            return new UpdateResultDTO(false, "Solicitud no encontrada.");
        }

        CreditCardApplication application = applicationDatabase.get(requestId);
        application.setStatus("EN_REVISION");

        applicationDatabase.put(requestId, application);

        return new UpdateResultDTO(true, "El estado de la solicitud ha sido actualizado a 'En revisión'.");
    }

    @Override
    public UpdateResultDTO updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication) {
        if (!applicationDatabase.containsKey(requestId)) {
            return new UpdateResultDTO(false, "Solicitud no encontrada.");
        }

        CreditCardApplication existingApplication = applicationDatabase.get(requestId);

        if ("EN_REVISION".equals(existingApplication.getStatus())) {
            System.out.println("Rejected attempt to modify a submitted application. Request ID: " + requestId);
            String errorMessage = "La solicitud no puede modificarse porque ya fue enviada y está en revisión.";
            return new UpdateResultDTO(false, errorMessage);
        }

        applicationDatabase.put(requestId, updatedApplication);

        return new UpdateResultDTO(true, "Solicitud actualizada correctamente.");
    }

    private String generateRequestNumber(LocalDateTime submissionDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = submissionDate.format(formatter);
        String uniquePart = UUID.randomUUID().toString().substring(0, UNIQUE_PART_LENGTH).toUpperCase();
        return String.format("SOL-%s-%s", datePart, uniquePart);
    }


    public double calculateMaxLimit(double salary) {
        if (salary <= 0) {
            throw new IllegalArgumentException("El ingreso mensual debe ser mayor o igual a cero.");
        }
        return salary * CREDIT_PERCENTAGE;
    }

    public void validateCreditLimit(double selectedLimit, double salary) {
        if (selectedLimit <= 0) {
          throw new IllegalArgumentException("El límite de crédito debe ser mayor a cero.");
        }

        double maxLimit = calculateMaxLimit(salary);

        if (selectedLimit > maxLimit) {
          throw new IllegalArgumentException("El monto seleccionado ("
              + selectedLimit
              + ") excede el máximo permitido ("
              + maxLimit
              + ").");
        }
    }
}
