package org.jala.university.application.service;

import org.jala.university.application.dto.SampleEntityDto;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.dto.ValidationError;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.UUID;

public interface CreditCardService {
    SampleEntityDto doSomething(SampleEntityDto sampleEntityDto);
    ValidationResult validatePreviousSteps(CreditCardApplication application);
    UpdateResultDTO submitRequest(CreditCardApplication application);
    List<ValidationError> collectValidationErrors(CreditCardApplication application);
    UpdateResultDTO updateRequestStatusToReview(UUID requestId);
    UpdateResultDTO updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication);
}
