package org.jala.university.application.service;

import org.jala.university.application.dto.SampleEntityDto;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.domain.entity.CreditCardApplication;

public interface CreditCardService {
    SampleEntityDto doSomething(SampleEntityDto sampleEntityDto);
    ValidationResult validatePreviousSteps(CreditCardApplication application);
    void submitRequest(CreditCardApplication application);
}
