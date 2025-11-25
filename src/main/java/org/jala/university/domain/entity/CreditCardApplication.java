package org.jala.university.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor; // Importar AllArgsConstructor
import lombok.Builder;
import lombok.Builder.Default;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jala.university.domain.enums.CardType;
import org.jala.university.domain.enums.DocumentType;
import org.jala.university.domain.enums.EstadoSolicitud;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a credit card application entity in the domain layer.
 * This entity stores all the necessary information for a credit card application,
 * including personal data, employment details, financial information, and document references.
 */
@Entity
@Table(name = "credit_card_application")
@Getter
@Setter
@NoArgsConstructor // Generates a no-argument constructor
@AllArgsConstructor // Generates a constructor with all fields
@Builder // Añadido para el patrón Builder
public final class CreditCardApplication extends BaseEntity {

    /**
     * A unique, human-readable request number generated upon submission.
     */
    @Column(unique = true)
    private String requestNumber;

    /**
     * The current status of the credit card application (e.g., PENDIENTE, EN_REVISION, APROBADA, RECHAZADA).
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING) // Usar el enum para el estado
    @Default // Añadido para que la inicialización por defecto funcione con Builder
    private EstadoSolicitud status = EstadoSolicitud.PENDIENTE; // Inicializado a PENDIENTE

    /**
     * Indicates whether the application process has been started by the user.
     */
    @Column(nullable = false)
    @Default // Añadido para que la inicialización por defecto funcione con Builder
    private boolean started = false; // Initialized at declaration

    /**
     * Indicates whether all required form data has been completed.
     */
    @Column(nullable = false)
    @Default // Añadido para que la inicialización por defecto funcione con Builder
    private boolean formComplete = false; // Initialized at declaration

    /**
     * The credit limit approved or requested for this application.
     */
    @Column
    private Double creditLimit;

    /**
     * The type of identification document provided by the applicant.
     */
    @Column
    private String documentType;

    /**
     * The identification number from the provided document.
     */
    @Column
    private String documentNumber;

    /**
     * The full name of the applicant.
     */
    @Column
    private String fullName;

    /**
     * The date of birth of the applicant.
     */
    @Column
    private LocalDate dateOfBirth;

    /**
     * The country where the applicant was born.
     */
    @Column
    private String countryOfBirth;

    /**
     * The marital status of the applicant.
     */
    @Column
    private String maritalStatus;

    /**
     * The primary phone number of the applicant.
     */
    @Column
    private String phoneNumber;

    /**
     * The email of the applicant.
     */
    @Column
    private String email;

    /**
     * The name of a personal reference.
     */
    @Column
    private String referenceName;

    /**
     * The relationship of the personal reference to the applicant.
     */
    @Column
    private String referenceRelationship;

    /**
     * The phone number of the personal reference.
     */
    @Column
    private String referencePhoneNumber;

    /**
     * The country of the applicant\'s address.
     */
    @Column
    private String addressCountry;

    /**
     * The city of the applicant\'s address.
     */
    @Column
    private String addressCity;

    /**
     * The zip code of the applicant\'s address.
     */
    @Column
    private String addressZipCode;

    /**
     * The street name of the applicant\'s address.
     */
    @Column
    private String addressStreet;

    /**
     * The house or building number of the applicant\'s address.
     */
    @Column
    private String addressNumber;

    /**
     * The zone or neighborhood of the applicant\'s address.
     */
    @Column
    private String addressZone;

    /**
     * The type of housing the applicant resides in (e.g., owned, rented).
     */
    @Column
    private String housingType;

    /**
     * The employment status of the applicant (e.g., employed, self-employed, unemployed).
     */
    @Column
    private String employmentStatus;

    /**
     * The name of the company where the applicant is employed.
     */
    @Column
    private String companyName;

    /**
     * The applicant\'s position or job title at their company.
     */
    @Column
    private String position;

    /**
     * The tenure of employment in months.
     */
    @Column
    private Integer employmentTenureMonths;

    /**
     * The type of employment contract (e.g., permanent, temporary).
     */
    @Column
    private String contractType;

    /**
     * The applicant\'s monthly income.
     */
    @Column
    private Double monthlyIncome;

    /**
     * The currency of the monthly income.
     */
    @Column
    private String incomeCurrency;

    /**
     * Any other sources of income for the applicant.
     */
    @Column
    private Double otherIncome;

    /**
     * The total calculated income of the applicant.
     */
    @Column
    private Double totalIncome;

    /**
     * The current balance in the applicant\'s bank account.
     */
    @Column
    private Double accountBalance;

    /**
     * The currency of the account balance.
     */
    @Column
    private String accountBalanceCurrency;

    /**
     * The applicant's monthly expenses.
     */
    @Column
    private Double monthlyExpenses;

    /**
     * The applicant's payment capacity.
     */
    @Column
    private Double paymentCapacity;

    /**
     * The maximum credit limit calculated for the applicant.
     */
    @Column
    private Double maxCreditLimit;

    /**
     * The type of credit card requested by the applicant.
     */
    @Column
    @Enumerated(EnumType.STRING)
    private CardType cardTypeRequested;

    /**
     * Indicates whether the applicant has accepted the terms and conditions.
     */
    @Column(nullable = false)
    @Default // Añadido para que la inicialización por defecto funcione con Builder
    private boolean termsAccepted = false; // Initialized at declaration

    /**
     * Indicates whether the applicant has consented to personal data processing.
     */
    @Column(nullable = false)
    @Default // Añadido para que la inicialización por defecto funcione con Builder
    private boolean dataProcessingConsent = false; // Initialized at declaration

    /**
     * Reference to the associated user account ID.
     */
    @Column
    private UUID accountId;

    /**
     * Reference to the associated user ID.
     */
    @Column
    private UUID userId;

    @OneToMany(mappedBy = "solicitudId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Default // Añadido para que la inicialización por defecto funcione con Builder
    private List<AttachedDocument> attachedDocuments = new ArrayList<>();

    @Column
    private LocalDateTime submittedAt;

    // Los getters y setters son generados por Lombok @Getter y @Setter.
    // El constructor para @Builder es generado por Lombok.
    // Se elimina el constructor manual que causaba errores de Checkstyle.

    public String getRequestNumber() {
        return requestNumber;
    }

    public void setRequestNumber(final String requestNumber) {
        this.requestNumber = requestNumber;
    }

    public EstadoSolicitud getStatus() {
        return status;
    }

    public void setStatus(final EstadoSolicitud status) {
        this.status = status;
    }

    public boolean isStarted() {
        return started;
    }

    public void setStarted(final boolean started) {
        this.started = started;
    }

    public boolean isFormComplete() {
        return formComplete;
    }

    public void setFormComplete(final boolean formComplete) {
        this.formComplete = formComplete;
    }

    public Double getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(final Double creditLimit) {
        this.creditLimit = creditLimit;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(final String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(final String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(final String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(final LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getCountryOfBirth() {
        return countryOfBirth;
    }

    public void setCountryOfBirth(final String countryOfBirth) {
        this.countryOfBirth = countryOfBirth;
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(final String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(final String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public String getReferenceName() {
        return referenceName;
    }

    public void setReferenceName(final String referenceName) {
        this.referenceName = referenceName;
    }

    public String getReferenceRelationship() {
        return referenceRelationship;
    }

    public void setReferenceRelationship(final String referenceRelationship) {
        this.referenceRelationship = referenceRelationship;
    }

    public String getReferencePhoneNumber() {
        return referencePhoneNumber;
    }

    public void setReferencePhoneNumber(final String referencePhoneNumber) {
        this.referencePhoneNumber = referencePhoneNumber;
    }

    public String getAddressCountry() {
        return addressCountry;
    }

    public void setAddressCountry(final String addressCountry) {
        this.addressCountry = addressCountry;
    }

    public String getAddressCity() {
        return addressCity;
    }

    public void setAddressCity(final String addressCity) {
        this.addressCity = addressCity;
    }

    public String getAddressZipCode() {
        return addressZipCode;
    }

    public void setAddressZipCode(final String addressZipCode) {
        this.addressZipCode = addressZipCode;
    }

    public String getAddressStreet() {
        return addressStreet;
    }

    public void setAddressStreet(final String addressStreet) {
        this.addressStreet = addressStreet;
    }

    public String getAddressNumber() {
        return addressNumber;
    }

    public void setAddressNumber(final String addressNumber) {
        this.addressNumber = addressNumber;
    }

    public String getAddressZone() {
        return addressZone;
    }

    public void setAddressZone(final String addressZone) {
        this.addressZone = addressZone;
    }

    public String getHousingType() {
        return housingType;
    }

    public void setHousingType(final String housingType) {
        this.housingType = housingType;
    }

    public String getEmploymentStatus() {
        return employmentStatus;
    }

    public void setEmploymentStatus(final String employmentStatus) {
        this.employmentStatus = employmentStatus;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(final String position) {
        this.position = position;
    }

    public Integer getEmploymentTenureMonths() {
        return employmentTenureMonths;
    }

    public void setEmploymentTenureMonths(final Integer employmentTenureMonths) {
        this.employmentTenureMonths = employmentTenureMonths;
    }

    public String getContractType() {
        return contractType;
    }

    public void setContractType(final String contractType) {
        this.contractType = contractType;
    }

    public Double getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(final Double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public String getIncomeCurrency() {
        return incomeCurrency;
    }

    public void setIncomeCurrency(final String incomeCurrency) {
        this.incomeCurrency = incomeCurrency;
    }

    public Double getOtherIncome() {
        return otherIncome;
    }

    public void setOtherIncome(final Double otherIncome) {
        this.otherIncome = otherIncome;
    }

    public Double getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(final Double totalIncome) {
        this.totalIncome = totalIncome;
    }

    public Double getAccountBalance() {
        return accountBalance;
    }

    public void setAccountBalance(final Double accountBalance) {
        this.accountBalance = accountBalance;
    }

    public String getAccountBalanceCurrency() {
        return accountBalanceCurrency;
    }

    public void setAccountBalanceCurrency(final String accountBalanceCurrency) {
        this.accountBalanceCurrency = accountBalanceCurrency;
    }

    public Double getMonthlyExpenses() {
        return monthlyExpenses;
    }

    public void setMonthlyExpenses(final Double monthlyExpenses) {
        this.monthlyExpenses = monthlyExpenses;
    }

    public Double getPaymentCapacity() {
        return paymentCapacity;
    }

    public void setPaymentCapacity(final Double paymentCapacity) {
        this.paymentCapacity = paymentCapacity;
    }

    public Double getMaxCreditLimit() {
        return maxCreditLimit;
    }

    public void setMaxCreditLimit(final Double maxCreditLimit) {
        this.maxCreditLimit = maxCreditLimit;
    }

    public CardType getCardTypeRequested() {
        return cardTypeRequested;
    }

    public void setCardTypeRequested(final CardType cardTypeRequested) {
        this.cardTypeRequested = cardTypeRequested;
    }

    public boolean isTermsAccepted() {
        return termsAccepted;
    }

    public void setTermsAccepted(final boolean termsAccepted) {
        this.termsAccepted = termsAccepted;
    }

    public boolean isDataProcessingConsent() {
        return dataProcessingConsent;
    }

    public void setDataProcessingConsent(final boolean dataProcessingConsent) {
        this.dataProcessingConsent = dataProcessingConsent;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public void setAccountId(final UUID accountId) {
        this.accountId = accountId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(final UUID userId) {
        this.userId = userId;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    // Métodos helper para la lista de documentos
    public List<AttachedDocument> getAttachedDocuments() {
        return attachedDocuments;
    }

    public void addAttachedDocument(AttachedDocument document) {
        attachedDocuments.add(document);
        document.setSolicitudId(this.getId()); // Set the solicitudId on the AttachedDocument
    }

    public void setAttachedDocuments(List<AttachedDocument> documents) {
        this.attachedDocuments.clear();
        if (documents != null) {
            documents.forEach(this::addAttachedDocument);
        }
    }

    public boolean isDocumentsAttached() {
        return !attachedDocuments.isEmpty();
    }

    public UUID getIdentificationDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.IDENTIFICACION)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }

    public UUID getProofOfIncomeDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.COMPROBANTE_INGRESOS)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }

    public UUID getCreditReportDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.REPORTE_CENTRAL_RIESGO)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }
}
