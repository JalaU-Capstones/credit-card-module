package org.jala.university.application.service;

import org.jala.university.application.dto.SampleEntityDto;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.application.mapper.SampleEntityMapper;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.SampleEntity;
import org.jala.university.domain.repository.SampleEntityRepository;

public final class CreditCardServiceImpl implements CreditCardService {
    private final SampleEntityRepository sampleEntityRepository;
    private final SampleEntityMapper sampleEntityMapper;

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
}
