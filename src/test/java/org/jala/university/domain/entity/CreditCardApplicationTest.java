package org.jala.university.domain.entity;

import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.enums.EstadoSolicitud;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class CreditCardApplicationTest {
    @Test
    void constructor_whenCalled_shouldSetDefaultValuesSuccesfully(){
        //Arrenge

        //Act
        CreditCardApplication app = new CreditCardApplication();

        //Assert
        assertEquals(EstadoSolicitud.PENDIENTE, app.getStatus()); // Changed from "CREATED" and removed isEnviada
        assertEquals(false, app.isStarted());
        assertEquals(false, app.isFormComplete());
        assertEquals(false, app.isTermsAccepted());
        assertEquals(false, app.isDataProcessingConsent());
        assertEquals(null, app.getSubmittedAt());
        assertEquals(0, app.getAttachedDocuments().size());

    }
    @Test
    void settersAndGetters_withValidData_shouldFunctionCorrectly(){
        //Arrange
        CreditCardApplication app = new CreditCardApplication();
        UUID id = UUID.randomUUID();
        String requestNumber = "APP-2025-001";
        EstadoSolicitud status = EstadoSolicitud.EN_REVISION; // Changed to EstadoSolicitud
        boolean started = true;
        boolean formComplete = true;
        Double creditLimit = 5000.0;
        String documentType = "DNI";
        String documentNumber = "12345678X";
        String fullName = "UserTest";
        LocalDate dateOfBirth = LocalDate.of(1990, 5, 15);
        String countryOfBirth = "Bolivia";
        String maritalStatus = "Soltera";
        String phoneNumber = "+59176543210";
        String email = "user.test@example.com";
        String referenceName = "User Referencia";
        String referenceRelationship = "Colega";
        String referencePhoneNumber = "+59177788990";
        String addressCountry = "Bolivia";
        String addressCity = "Cochabamba";
        String addressZipCode = "0000";
        String addressStreet = "Av. Ballivian";
        String addressNumber = "123";
        String addressZone = "El Prado";
        String housingType = "Propia";
        String employmentStatus = "Dependiente";
        String companyName = "Jala University";
        String position = "Developer";
        Integer employmentTenureMonths = 24;
        String contractType = "Indefinido";
        Double monthlyIncome = 12000.50;
        String incomeCurrency = "BOB";
        Double otherIncome = 1500.0;
        Double totalIncome = 13500.50;
        Double accountBalance = 25000.0;
        String accountBalanceCurrency = "BOB";
        Double monthlyExpenses = 4000.0;
        Double paymentCapacity = 9500.50;
        Double maxCreditLimit = 20000.0;
        CardType cardTypeRequested = CardType.CREDIT;
        boolean termsAccepted = true;
        boolean dataProcessingConsent = true;
        UUID accountId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        LocalDateTime submittedAt = LocalDateTime.now();



        //Act
        app.setId(id);
        app.setRequestNumber(requestNumber);
        app.setStatus(status);
        app.setStarted(started);
        app.setFormComplete(formComplete);
        app.setCreditLimit(creditLimit);
        app.setDocumentType(documentType);
        app.setDocumentNumber(documentNumber);
        app.setFullName(fullName);
        app.setDateOfBirth(dateOfBirth);
        app.setCountryOfBirth(countryOfBirth);
        app.setMaritalStatus(maritalStatus);
        app.setPhoneNumber(phoneNumber);
        app.setEmail(email);
        app.setReferenceName(referenceName);
        app.setReferenceRelationship(referenceRelationship);
        app.setReferencePhoneNumber(referencePhoneNumber);
        app.setAddressCountry(addressCountry);
        app.setAddressCity(addressCity);
        app.setAddressZipCode(addressZipCode);
        app.setAddressStreet(addressStreet);
        app.setAddressNumber(addressNumber);
        app.setAddressZone(addressZone);
        app.setHousingType(housingType);
        app.setEmploymentStatus(employmentStatus);
        app.setCompanyName(companyName);
        app.setPosition(position);
        app.setEmploymentTenureMonths(employmentTenureMonths);
        app.setContractType(contractType);
        app.setMonthlyIncome(monthlyIncome);
        app.setIncomeCurrency(incomeCurrency);
        app.setOtherIncome(otherIncome);
        app.setTotalIncome(totalIncome);
        app.setAccountBalance(accountBalance);
        app.setAccountBalanceCurrency(accountBalanceCurrency);
        app.setMonthlyExpenses(monthlyExpenses);
        app.setPaymentCapacity(paymentCapacity);
        app.setMaxCreditLimit(maxCreditLimit);
        app.setCardTypeRequested(cardTypeRequested);
        app.setTermsAccepted(termsAccepted);
        app.setDataProcessingConsent(dataProcessingConsent);
        app.setAccountId(accountId);
        app.setUserId(userId);
        app.setSubmittedAt(submittedAt);

        //Assert
        assertEquals(id, app.getId());
        assertEquals(requestNumber, app.getRequestNumber());
        assertEquals(status, app.getStatus());
        assertEquals(started, app.isStarted());
        assertEquals(formComplete, app.isFormComplete());
        assertEquals(creditLimit, app.getCreditLimit());
        assertEquals(documentType, app.getDocumentType());
        assertEquals(documentNumber, app.getDocumentNumber());
        assertEquals(fullName, app.getFullName());
        assertEquals(dateOfBirth, app.getDateOfBirth());
        assertEquals(countryOfBirth, app.getCountryOfBirth());
        assertEquals(maritalStatus, app.getMaritalStatus());
        assertEquals(phoneNumber, app.getPhoneNumber());
        assertEquals(email, app.getEmail());
        assertEquals(referenceName, app.getReferenceName());
        assertEquals(referenceRelationship, app.getReferenceRelationship());
        assertEquals(referencePhoneNumber, app.getReferencePhoneNumber());
        assertEquals(addressCountry, app.getAddressCountry());
        assertEquals(addressCity, app.getAddressCity());
        assertEquals(addressZipCode, app.getAddressZipCode());
        assertEquals(addressStreet, app.getAddressStreet());
        assertEquals(addressNumber, app.getAddressNumber());
        assertEquals(addressZone, app.getAddressZone());
        assertEquals(housingType, app.getHousingType());
        assertEquals(employmentStatus, app.getEmploymentStatus());
        assertEquals(companyName, app.getCompanyName());
        assertEquals(position, app.getPosition());
        assertEquals(employmentTenureMonths, app.getEmploymentTenureMonths());
        assertEquals(contractType, app.getContractType());
        assertEquals(monthlyIncome, app.getMonthlyIncome());
        assertEquals(incomeCurrency, app.getIncomeCurrency());
        assertEquals(otherIncome, app.getOtherIncome());
        assertEquals(totalIncome, app.getTotalIncome());
        assertEquals(accountBalance, app.getAccountBalance());
        assertEquals(accountBalanceCurrency, app.getAccountBalanceCurrency());
        assertEquals(monthlyExpenses, app.getMonthlyExpenses());
        assertEquals(paymentCapacity, app.getPaymentCapacity());
        assertEquals(maxCreditLimit, app.getMaxCreditLimit());
        assertEquals(cardTypeRequested, app.getCardTypeRequested());
        assertEquals(termsAccepted, app.isTermsAccepted());
        assertEquals(dataProcessingConsent, app.isDataProcessingConsent());
        assertEquals(accountId, app.getAccountId());
        assertEquals(userId, app.getUserId());
        assertEquals(submittedAt, app.getSubmittedAt());


    }
    @Test
    void documentManagement_shouldAddAndFindDocuments() {
        // Arrange
        CreditCardApplication app = new CreditCardApplication();
        UUID applicationId = UUID.randomUUID();
        app.setId(applicationId);


        AttachedDocument doc1 = new AttachedDocument();
        UUID doc1Id = UUID.randomUUID();
        doc1.setId(doc1Id);
        doc1.setDocumentType(DocumentType.IDENTIFICACION);

        AttachedDocument doc2 = new AttachedDocument();
        UUID doc2Id = UUID.randomUUID();
        doc2.setId(doc2Id);
        doc2.setDocumentType(DocumentType.COMPROBANTE_INGRESOS);

        AttachedDocument doc3 = new AttachedDocument();
        UUID doc3Id = UUID.randomUUID();
        doc3.setId(doc3Id);
        doc3.setDocumentType(DocumentType.REPORTE_CENTRAL_RIESGO);

        // Act
        app.addAttachedDocument(doc1);
        app.addAttachedDocument(doc2);
        app.addAttachedDocument(doc3);

        // Assert

        assertTrue(app.isDocumentsAttached());
        assertEquals(3, app.getAttachedDocuments().size());
        assertEquals(applicationId, app.getAttachedDocuments().get(0).getSolicitud().getId()); // Updated assertion
        assertEquals(applicationId, app.getAttachedDocuments().get(1).getSolicitud().getId()); // Updated assertion
        assertEquals(applicationId, app.getAttachedDocuments().get(2).getSolicitud().getId()); // Updated assertion
        assertEquals(doc1Id, app.getIdentificationDocumentId());
        assertEquals(doc2Id, app.getProofOfIncomeDocumentId());
        assertEquals(doc3Id, app.getCreditReportDocumentId());
    }
    @Test
    void setAttachedDocuments_withNewList_shouldReplaceExistingDocuments(){
        //Arrange
        CreditCardApplication app = new CreditCardApplication();
        app.setId(UUID.randomUUID());


        AttachedDocument  docInicial = new AttachedDocument();
        docInicial.setDocumentType(DocumentType.IDENTIFICACION);
        app.addAttachedDocument(docInicial);

        AttachedDocument nuevoDoc1 = new AttachedDocument();
        nuevoDoc1.setDocumentType(DocumentType.COMPROBANTE_INGRESOS);
        AttachedDocument nuevoDoc2 = new AttachedDocument();
        nuevoDoc2.setDocumentType(DocumentType.REPORTE_CENTRAL_RIESGO);
        List<AttachedDocument> nuevaLista = List.of(nuevoDoc1, nuevoDoc2);

        // Act
        app.setAttachedDocuments(nuevaLista);

        // Assert
        assertEquals(2, app.getAttachedDocuments().size());
        assertFalse(app.getAttachedDocuments().contains(docInicial));
        assertTrue(app.getAttachedDocuments().contains(nuevoDoc1));
        assertTrue(app.getAttachedDocuments().contains(nuevoDoc2));
    }


    @Test
    void setAttachedDocuments_withNullList_shouldClearDocuments() {
        // Arrange
        CreditCardApplication app = new CreditCardApplication();
        app.setId(UUID.randomUUID());

        AttachedDocument doc1 = new AttachedDocument();
        app.addAttachedDocument(doc1);

        // Act
        app.setAttachedDocuments(null);

        // Assert
        assertTrue(app.getAttachedDocuments().isEmpty());
    }
    @Test
    void isDocumentsAttached_withEmptyList_shouldReturnFalse() {
        // Arrange
        CreditCardApplication app = new CreditCardApplication();
        app.setId(UUID.randomUUID());


        // Act
        boolean result = app.isDocumentsAttached();

        // Assert
        assertFalse(result);
    }
    @Test
    void getDocumentId_whenDocumentTypeIsMissing_shouldReturnNull() {
        // Arrange
        CreditCardApplication app = new CreditCardApplication();
        app.setId(UUID.randomUUID());

        AttachedDocument comprobanteIngresos = new AttachedDocument();
        comprobanteIngresos.setId(UUID.randomUUID());
        comprobanteIngresos.setDocumentType(DocumentType.COMPROBANTE_INGRESOS);
        app.addAttachedDocument(comprobanteIngresos);

        // Act
        UUID identificationIdResult = app.getIdentificationDocumentId();
        UUID creditReportIdResult = app.getCreditReportDocumentId();
        UUID proofOfIncomeIdResult = app.getProofOfIncomeDocumentId();
        //Assert
        assertNull(app.getIdentificationDocumentId());
        assertNull(app.getCreditReportDocumentId());
        assertNotNull(app.getProofOfIncomeDocumentId());
    }
}
