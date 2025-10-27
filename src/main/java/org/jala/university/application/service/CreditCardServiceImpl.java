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

import java.util.*;
import java.util.stream.Collectors;

public final class CreditCardServiceImpl implements CreditCardService {
    // Note: Replace this mock with a real repository implementation.
    private final Map<UUID, CreditCardApplication> applicationDatabase = new HashMap<>();

    private final SampleEntityRepository sampleEntityRepository;
    private final SampleEntityMapper sampleEntityMapper;

    public CreditCardServiceImpl(SampleEntityRepository sampleEntityRepository, SampleEntityMapper sampleEntityMapper) {
        this.sampleEntityRepository = sampleEntityRepository;
        this.sampleEntityMapper = sampleEntityMapper;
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
        // 1. Perform validation before proceeding
        List<ValidationError> errors = collectValidationErrors(application);
        if (!errors.isEmpty()) {
            String errorMessage = "No se puede enviar la solicitud. Falta completar las siguientes secciones:\n"
                    + errors.stream()
                          .map(ValidationError::getMessage)
                          .collect(Collectors.joining("\n- ", "- ", ""));
            return new UpdateResultDTO(false, errorMessage);
        }

        // 2. Assign a unique ID
        application.setRequestId(UUID.randomUUID());

        // 3. Update status
        application.setStatus("EN_REVISION");

        // 4. Save to our mock database
        // Future work: Integrate with a real persistence layer (e.g., JPA repository)
        applicationDatabase.put(application.getRequestId(), application);

        // 5. Return a success result
        return new UpdateResultDTO(true, "Solicitud enviada y en revisión.");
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

        // Save the updated application back to the mock database
        applicationDatabase.put(requestId, application);

        return new UpdateResultDTO(true, "El estado de la solicitud ha sido actualizado a 'En revisión'.");
    }
}
