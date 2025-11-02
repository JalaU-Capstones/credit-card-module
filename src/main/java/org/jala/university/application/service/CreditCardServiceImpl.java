package org.jala.university.application.service;

import org.jala.university.application.dto.SampleEntityDto;

public final class CreditCardServiceImpl implements CreditCardService {
//    private final SampleEntityRepository sampleEntityRepository;
//    private final SampleEntityMapper sampleEntityMapper;
    private static final double CREDIT_PERCENTAGE = 0.4;

//  public CreditCardServiceImpl(SampleEntityRepository sampleEntityRepository,
//      SampleEntityMapper sampleEntityMapper) {
//    this.sampleEntityRepository = sampleEntityRepository;
//    this.sampleEntityMapper = sampleEntityMapper;
//  }

  public CreditCardServiceImpl() {
  }

  // Here should be added all the functionality to handle the business logic
//    @Override
//    public SampleEntityDto doSomething(SampleEntityDto sampleEntityDto) {
//        SampleEntity saved = sampleEntityRepository.save(sampleEntityMapper.mapFrom(sampleEntityDto));
//        return sampleEntityMapper.mapTo(saved);
//    }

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

  @Override
  public SampleEntityDto doSomething(SampleEntityDto sampleEntityDto) {
    return null;
  }
}
