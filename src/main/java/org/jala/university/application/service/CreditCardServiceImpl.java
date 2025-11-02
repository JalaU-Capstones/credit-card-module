package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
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

    private final EntityManager entityManager;
    private final SampleEntityRepository sampleEntityRepository;
    private final SampleEntityMapper sampleEntityMapper;
    private final AuditService auditService;
    private static final double CREDIT_PERCENTAGE = 0.4;
    // Constant for the length of the unique part of the request number
    private static final int UNIQUE_PART_LENGTH = 6;
    // Constant for converting nanoseconds to milliseconds
    private static final long NANOS_TO_MILLIS = 1_000_000;

    public CreditCardServiceImpl(
            EntityManager entityManager,
            SampleEntityRepository sampleEntityRepository,
            SampleEntityMapper sampleEntityMapper,
            AuditService auditService) {
        this.entityManager = entityManager;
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
        // RequestId is already generated in the CreditCardApplication constructor
        application.setSubmissionDate(LocalDateTime.now());
        application.setRequestNumber(generateRequestNumber(application.getSubmissionDate()));

        // 3. Update status
        application.setStatus("EN_REVISION");

        // 4. Persist to database using EntityManager
        entityManager.getTransaction().begin();
        try {
            entityManager.persist(application);
            entityManager.getTransaction().commit();
        } catch (Exception e) {
            if (entityManager.getTransaction().isActive()) {
                entityManager.getTransaction().rollback();
            }
            long endTime = System.nanoTime();
            long duration = (endTime - startTime) / NANOS_TO_MILLIS; // milliseconds
            System.out.println("Submit request (persistence failed) took: " + duration + " ms");
            return new UpdateResultDTO(false, "Error al guardar la solicitud: " + e.getMessage());
        }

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
            errors.add(new ValidationError(SectionType.FORM_DATA, "Datos del formulario incompletos."));
        }

        // Future work: Integrate with HU3 real validation
        if (!application.areDocumentsAttached()) {
            errors.add(new ValidationError(SectionType.DOCUMENTS, "Documentos adjuntos incompletos."));
        }

        // Future work: Integrate with HU4 real validation
        if (application.getCreditLimit() <= 0) {
            errors.add(new ValidationError(SectionType.CREDIT_LIMIT, "Límite de crédito no válido."));
        }

        if (application.getDocumentType() == null || application.getDocumentType().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Tipo de documento es requerido."));
        }
        if (application.getDocumentNumber() == null || application.getDocumentNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Número de documento es requerido."));
        }
        if (application.getFullName() == null || application.getFullName().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Nombre completo es requerido."));
        }
        if (application.getDateOfBirth() == null) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Fecha de nacimiento es requerida."));
        }
        if (application.getPhoneNumber() == null || application.getPhoneNumber().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Número de teléfono es requerido."));
        }
        if (application.getAddressStreet() == null || application.getAddressStreet().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Calle de la dirección es requerida."));
        }
        if (application.getEmploymentStatus() == null || application.getEmploymentStatus().isBlank()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Situación laboral es requerida."));
        }
        if (application.getMonthlyIncome() == null || application.getMonthlyIncome() <= 0) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Ingreso mensual es requerido y debe ser mayor a 0."));
        }
        if (!application.isTermsAccepted()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Debe aceptar los términos y condiciones."));
        }
        if (!application.isDataProcessingConsent()) {
            errors.add(new ValidationError(SectionType.FORM_DATA, "Debe aceptar el tratamiento de datos personales."));
        }

        return errors;
    }

    @Override
    public UpdateResultDTO updateRequestStatusToReview(UUID requestId) {
        entityManager.getTransaction().begin();
        CreditCardApplication application = entityManager.find(CreditCardApplication.class, requestId);
        if (application == null) {
            entityManager.getTransaction().rollback();
            return new UpdateResultDTO(false, "Solicitud no encontrada.");
        }

        application.setStatus("EN_REVISION");
        entityManager.merge(application);
        entityManager.getTransaction().commit();

        return new UpdateResultDTO(true, "El estado de la solicitud ha sido actualizado a 'En revisión'.");
    }

    @Override
    public UpdateResultDTO updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication) {
        entityManager.getTransaction().begin();
        CreditCardApplication existingApplication = entityManager.find(CreditCardApplication.class, requestId);
        if (existingApplication == null) {
            entityManager.getTransaction().rollback();
            return new UpdateResultDTO(false, "Solicitud no encontrada.");
        }

        if ("EN_REVISION".equals(existingApplication.getStatus())) {
            entityManager.getTransaction().rollback();
            System.out.println("Rejected attempt to modify a submitted application. Request ID: " + requestId);
            String errorMessage = "La solicitud no puede modificarse porque ya fue enviada y está en revisión.";
            return new UpdateResultDTO(false, errorMessage);
        }

        // Update fields from updatedApplication to existingApplication
        existingApplication.setDocumentType(updatedApplication.getDocumentType());
        existingApplication.setDocumentNumber(updatedApplication.getDocumentNumber());
        existingApplication.setFullName(updatedApplication.getFullName());
        existingApplication.setDateOfBirth(updatedApplication.getDateOfBirth());
        existingApplication.setCountryOfBirth(updatedApplication.getCountryOfBirth());
        existingApplication.setMaritalStatus(updatedApplication.getMaritalStatus());
        existingApplication.setPhoneNumber(updatedApplication.getPhoneNumber());
        existingApplication.setReferenceName(updatedApplication.getReferenceName());
        existingApplication.setReferenceRelationship(updatedApplication.getReferenceRelationship());
        existingApplication.setReferencePhoneNumber(updatedApplication.getReferencePhoneNumber());
        existingApplication.setAddressCountry(updatedApplication.getAddressCountry());
        existingApplication.setAddressCity(updatedApplication.getAddressCity());
        existingApplication.setAddressZipCode(updatedApplication.getAddressZipCode());
        existingApplication.setAddressStreet(updatedApplication.getAddressStreet());
        existingApplication.setAddressNumber(updatedApplication.getAddressNumber());
        existingApplication.setAddressZone(updatedApplication.getAddressZone());
        existingApplication.setHousingType(updatedApplication.getHousingType());
        existingApplication.setEmploymentStatus(updatedApplication.getEmploymentStatus());
        existingApplication.setCompanyName(updatedApplication.getCompanyName());
        existingApplication.setPosition(updatedApplication.getPosition());
        existingApplication.setEmploymentTenureMonths(updatedApplication.getEmploymentTenureMonths());
        existingApplication.setContractType(updatedApplication.getContractType());
        existingApplication.setMonthlyIncome(updatedApplication.getMonthlyIncome());
        existingApplication.setIncomeCurrency(updatedApplication.getIncomeCurrency());
        existingApplication.setOtherIncome(updatedApplication.getOtherIncome());
        existingApplication.setTotalIncome(updatedApplication.getTotalIncome());
        existingApplication.setAccountBalance(updatedApplication.getAccountBalance());
        existingApplication.setAccountBalanceCurrency(updatedApplication.getAccountBalanceCurrency());
        existingApplication.setCardTypeRequested(updatedApplication.getCardTypeRequested());
        existingApplication.setTermsAccepted(updatedApplication.isTermsAccepted());
        existingApplication.setDataProcessingConsent(updatedApplication.isDataProcessingConsent());
        existingApplication.setCreditLimit(updatedApplication.getCreditLimit());
        existingApplication.setStarted(updatedApplication.isStarted());
        existingApplication.setFormComplete(updatedApplication.isFormComplete());
        existingApplication.setDocumentsAttached(updatedApplication.areDocumentsAttached());

        entityManager.merge(existingApplication);
        entityManager.getTransaction().commit();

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
