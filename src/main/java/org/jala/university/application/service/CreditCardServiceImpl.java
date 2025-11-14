package org.jala.university.application.service;
// cambio
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.Random;
import org.jala.university.application.dto.UpdateResultDTO;
import org.jala.university.application.dto.ValidationError;
import org.jala.university.application.dto.ValidationResult;
import org.jala.university.domain.entity.CardType;
import org.jala.university.domain.entity.CreditCard;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.OperationType;
import org.jala.university.domain.entity.SectionType;
import org.jala.university.infrastructure.util.JpaUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service implementation for managing credit card applications.
 * This class provides the business logic for various operations related to credit card applications,
 * including validation, submission, and updates.
 */
//CAMBIOS DE SERVICE
public final class CreditCardServiceImpl implements CreditCardService {

  private static final Logger LOGGER = LoggerFactory.getLogger(CreditCardServiceImpl.class);

  private final EntityManager entityManager;
  private final AuditService auditService;
  private static final double CREDIT_PERCENTAGE = 0.4;

  //NUMEROS MAGICOS
  // Constants for card and security code generation
  private static final int CARD_NUMBER_LENGTH = 16;
  private static final int SECURITY_CODE_LENGTH = 4;
  private static final int UNIQUE_PART_LENGTH = 6;
  private static final long NANOS_TO_MILLIS = 1_000_000L;
  private static final int CARD_EXPIRY_YEARS = 5;
  private static final int RANDOM_DIGIT_BOUND = 10;

  //EMITI
  @Override
  public CreditCard emitirTarjeta(UUID requestId) {
    EntityManager em = JpaUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();

    try {
      tx.begin();

      // Generate card number and security code
      String numero = generarNumeroTarjeta();
      String codigo = generarCodigoSeguridad();
      LocalDate vencimiento = LocalDate.now().plusYears(CARD_EXPIRY_YEARS); // Set expiration date to 5 years from now

      // Create new credit card object
      CreditCard card = new CreditCard(
          UUID.randomUUID(),
          numero,
          vencimiento,
          codigo,
          requestId
      );

      // Persist card in the database
      em.persist(card);
      tx.commit();
      return card;
    } catch (Exception e) {
      if (tx.isActive()) {
        tx.rollback();
      }
      LOGGER.error("Error al emitir la tarjeta", e);  // Improved logging
      throw new RuntimeException("Error al emitir la tarjeta", e);
    } finally {
      em.close();
    }
  }

  //ACTIVAR
  @Override
  public CreditCard activarTarjeta(UUID cardId) {
    EntityManager em = JpaUtil.getEntityManager();
    EntityTransaction tx = em.getTransaction();

    try {
      tx.begin();
      CreditCard card = em.find(CreditCard.class, cardId);
      if (card == null) {
        LOGGER.error("Tarjeta con ID {} no encontrada", cardId);  // Improved logging
        throw new IllegalArgumentException("Tarjeta no encontrada");
      }

      card.setActive(true);
      card.setActivationDate(LocalDateTime.now());

      em.merge(card);
      tx.commit();
      return card;
    } catch (Exception e) {
      if (tx.isActive()) {
        tx.rollback();
      }
      LOGGER.error("Error al activar la tarjeta", e);  // Improved logging
      throw new RuntimeException("Error al activar la tarjeta", e);
    } finally {
      em.close();
    }
  }



  /**
   * Generates a random credit card number.
   *
   * @return the generated card number
   */
  private String generarNumeroTarjeta() {
    return generarNumeroAleatorio(CARD_NUMBER_LENGTH);
  }

  /**
   * Generates a random security code.
   *
   * @return the generated security code
   */
  private String generarCodigoSeguridad() {
    return generarNumeroAleatorio(SECURITY_CODE_LENGTH);
  }

  /**
   * Generates a random number of a given length.
   *
   * @param length the length of the generated number
   * @return a string representing the random number
   */
  private String generarNumeroAleatorio(int length) {
    Random random = new Random();
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < length; i++) {
      sb.append(random.nextInt(RANDOM_DIGIT_BOUND));  // Generates digits from 0 to 9
    }
    return sb.toString();
  }

  /**
   * Constructs a new {@code CreditCardServiceImpl}.
   *
   * @param entityManager The JPA {@link EntityManager} for database operations.
   * @param auditService  The {@link AuditService} for logging audit events.
   */
  public CreditCardServiceImpl(EntityManager entityManager, AuditService auditService) {
    this.entityManager = entityManager;
    this.auditService = auditService;
  }

  @Override
  public ValidationResult validatePreviousSteps(CreditCardApplication application) {
    if (application == null || !application.isStarted()) {
      return ValidationResult.failure("Debe iniciar la solicitud antes de enviarla.");
    }
    return ValidationResult.success();
  }

  @Override
  public UpdateResultDTO submitRequest(CreditCardApplication application) {
    long startTime = System.nanoTime();
    List<ValidationError> errors = collectValidationErrors(application);

    if (!errors.isEmpty()) {
      String errorMessage = "No se puede enviar la solicitud. Falta completar las siguientes secciones:\n"
          + errors.stream()
          .map(ValidationError::getMessage)
          .collect(Collectors.joining("\n- ", "- ", ""));
      long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
      LOGGER.warn("Submit request validation failed for requestId: {}. Duration: {} ms. Errors: {}",
          application.getRequestId(), duration, errorMessage);
      auditService.registerLog("SYSTEM", LocalDateTime.now(),
          OperationType.APPLICATION_FAILED, application.getRequestId().toString());
      return new UpdateResultDTO(false, errorMessage);
    }

    application.setSubmissionDate(LocalDateTime.now());
    application.setRequestNumber(generateRequestNumber(application.getSubmissionDate()));
    application.setStatus("EN_REVISION");
    application.setEnviada(true); // Set to true upon successful submission

    entityManager.getTransaction().begin();
    try {
      entityManager.persist(application);
      entityManager.getTransaction().commit();
    } catch (Exception e) {
      if (entityManager.getTransaction().isActive()) {
        entityManager.getTransaction().rollback();
      }
      long duration = (System.nanoTime() - startTime) / NANOS_TO_MILLIS;
      LOGGER.error("Submit request persistence failed for requestId: {}. Duration: {} ms. Error: {}",
          application.getRequestId(), duration, e.getMessage(), e);
      auditService.registerLog("SYSTEM", LocalDateTime.now(),
          OperationType.APPLICATION_FAILED,
          application.getRequestId().toString() + ": " + e.getMessage());
      return new UpdateResultDTO(false, "Error al guardar la solicitud: " + e.getMessage());
    }

    auditService.registerLog(
        "USR-1045", // Mock user ID
        application.getSubmissionDate(),
        OperationType.APPLICATION_SUBMITTED,
        application.getRequestNumber());

    String successMessage = String.format(
        "Solicitud enviada y en revisión. Su número de solicitud es: %s",
        application.getRequestNumber()
    );

    return new UpdateResultDTO(true, successMessage);
  }

  @Override
  public List<ValidationError> collectValidationErrors(CreditCardApplication application) {
    List<ValidationError> errors = new ArrayList<>();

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
      errors.add(new ValidationError(SectionType.FORM_DATA,
          "Ingreso mensual es requerido y debe ser mayor a 0."));
    }
    if (!application.isTermsAccepted()) {
      errors.add(new ValidationError(SectionType.FORM_DATA,
          "Debe aceptar los términos y condiciones."));
    }
    if (!application.isDataProcessingConsent()) {
      errors.add(new ValidationError(SectionType.FORM_DATA,
          "Debe aceptar el tratamiento de datos personales."));
    }

    if (application.getCardTypeRequested() == CardType.DEBIT) {
      if (application.getIdentificationDocumentId() == null) {
        errors.add(new ValidationError(SectionType.DOCUMENTS,
            "Falta adjuntar el documento de identificación."));
      }
    } else if (application.getCardTypeRequested() == CardType.CREDIT) {
      if (application.getIdentificationDocumentId() == null) {
        errors.add(new ValidationError(SectionType.DOCUMENTS,
            "Falta adjuntar el documento de identificación."));
      }
      if (application.getProofOfIncomeDocumentId() == null) {
        errors.add(new ValidationError(SectionType.DOCUMENTS,
            "Falta adjuntar el comprobante de ingresos."));
      }
      if (application.getCreditReportDocumentId() == null) {
        errors.add(new ValidationError(SectionType.DOCUMENTS,
            "Falta adjuntar el reporte central de riesgo."));
      }
    }

    if (application.getCreditLimit() <= 0) {
      errors.add(new ValidationError(SectionType.CREDIT_LIMIT,
          "Debe calcular y validar el límite de crédito."));
    }

    if (!errors.isEmpty()) {
      LOGGER.warn("Validation errors found for requestId {}: {}",
          application.getRequestId(),
          errors.stream().map(ValidationError::getMessage)
              .collect(Collectors.joining(", ")));
    }
    return errors;
  }

  @Override
  public UpdateResultDTO updateRequestStatusToReview(UUID requestId) {
    entityManager.getTransaction().begin();
    CreditCardApplication application = entityManager.find(CreditCardApplication.class, requestId);
    if (application == null) {
      entityManager.getTransaction().rollback();
      LOGGER.warn("Request not found for status update: {}", requestId);
      auditService.registerLog("SYSTEM", LocalDateTime.now(),
          OperationType.APPLICATION_FAILED, requestId.toString());
      return new UpdateResultDTO(false, "Solicitud no encontrada.");
    }

    if (application.isEnviada()) {
      entityManager.getTransaction().rollback();
      return new UpdateResultDTO(false, "No se puede actualizar el estado de una solicitud ya enviada.");
    }

    application.setStatus("EN_REVISION");
    entityManager.merge(application);
    entityManager.getTransaction().commit();
    auditService.registerLog("SYSTEM", LocalDateTime.now(),
        OperationType.APPLICATION_SUBMITTED, requestId.toString());

    return new UpdateResultDTO(true, "El estado de la solicitud ha sido actualizado a 'En revisión'.");
  }

  @Override
  public UpdateResultDTO updateApplicationDetails(UUID requestId, CreditCardApplication updatedApplication) {
    entityManager.getTransaction().begin();
    CreditCardApplication existingApplication = entityManager.find(CreditCardApplication.class, requestId);
    if (existingApplication == null) {
      entityManager.getTransaction().rollback();
      LOGGER.warn("Application not found for details update: {}", requestId);
      auditService.registerLog("SYSTEM", LocalDateTime.now(),
          OperationType.APPLICATION_FAILED, requestId.toString());
      return new UpdateResultDTO(false, "Solicitud no encontrada.");
    }

    if (existingApplication.isEnviada()) {
      entityManager.getTransaction().rollback();
      LOGGER.warn("Rejected attempt to modify a submitted application. Request ID: {}", requestId);
      auditService.registerLog("SYSTEM", LocalDateTime.now(),
          OperationType.APPLICATION_FAILED, requestId.toString());
      return new UpdateResultDTO(false, "La solicitud no puede modificarse porque ya fue enviada.");
    }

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
    auditService.registerLog("SYSTEM", LocalDateTime.now(),
        OperationType.APPLICATION_SUBMITTED, requestId.toString());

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
      LOGGER.warn("Max credit limit calculation failed: Invalid salary ({}).", salary);
      throw new IllegalArgumentException("El ingreso mensual debe ser mayor o igual a cero.");
    }
    return salary * CREDIT_PERCENTAGE;
  }

  public void validateCreditLimit(double selectedLimit, double salary) {
    if (selectedLimit <= 0) {
      LOGGER.warn("Credit limit validation failed: Selected limit ({}) is not positive.", selectedLimit);
      throw new IllegalArgumentException("El límite de crédito debe ser mayor a cero.");
    }

    double maxLimit = calculateMaxLimit(salary);

    if (selectedLimit > maxLimit) {
      LOGGER.warn("Credit limit validation failed: Selected limit ({}) exceeds max limit ({}).",
          selectedLimit, maxLimit);
      throw new IllegalArgumentException("El monto seleccionado ("
          + selectedLimit
          + ") excede el máximo permitido ("
          + maxLimit
          + ").");
    }
  }
}
