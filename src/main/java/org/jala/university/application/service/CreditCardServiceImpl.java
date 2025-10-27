package org.jala.university.application.service;

import org.jala.university.application.dto.SampleEntityDto;
import org.jala.university.application.dto.ValidationError;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.application.mapper.SampleEntityMapper;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.SampleEntity;
import org.jala.university.domain.entity.SectionType;
import org.jala.university.domain.repository.SampleEntityRepository;

import java.util.ArrayList;
import java.util.List;

public final class CreditCardServiceImpl implements CreditCardService {
    private final SampleEntityRepository sampleEntityRepository;
    private final SampleEntityMapper sampleEntityMapper;
    private static final double CREDIT_PERCENTAGE = 0.4;

    public CreditCardServiceImpl(SampleEntityRepository sampleEntityRepository, SampleEntityMapper sampleEntityMapper) {
        this.sampleEntityRepository = sampleEntityRepository;
        this.sampleEntityMapper = sampleEntityMapper;
    }
    // Here should be added all the functionality to handle the business logic
    @Override
    public SampleEntityDto doSomething(SampleEntityDto sampleEntityDto) {
        SampleEntity saved = sampleEntityRepository.save(sampleEntityMapper.mapFrom(sampleEntityDto));
        return sampleEntityMapper.mapTo(saved);
    }

    public ValidationResult validatePreviousSteps(CreditCardApplication application) {
        // Integrate with HU1
        if (application == null || !application.isStarted()) {
            return new ValidationResult(false, "Debe iniciar la solicitud antes de enviarla.");
        }

        // Integrate with HU2
        if (!application.isFormComplete()) {
            return new ValidationResult(false, "Complete el formulario de solicitud antes de continuar.");
        }

        // Integrate with HU3
        if (!application.areDocumentsAttached()) {
            return new ValidationResult(false, "Adjunte los documentos requeridos antes de enviar la solicitud.");
        }

        // Integrate with HU4
        if (application.getCreditLimit() <= 0) {
            return new ValidationResult(false, "Seleccione un límite de crédito antes de enviar la solicitud.");
        }

        return new ValidationResult(true, null);
    }

    @Override
    public void submitRequest(CreditCardApplication application) {
        // Implement submission logic
    }

    @Override
    public List<ValidationError> collectValidationErrors(CreditCardApplication application) {
        List<ValidationError> errors = new ArrayList<>();

        // Integrate with HU2
        boolean isFormComplete = false;
        if (!isFormComplete) {
            errors.add(new ValidationError(SectionType.FORM_DATA, null));
        }

        // Integrate with HU3
        boolean areDocumentsAttached = false;
        if (!areDocumentsAttached) {
            errors.add(new ValidationError(SectionType.DOCUMENTS, null));
        }

        // Integrate with HU4
        boolean creditLimitSelected = false;
        if (!creditLimitSelected) {
            errors.add(new ValidationError(SectionType.CREDIT_LIMIT, null));
        }

        return errors;
    }
}
