package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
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
public final class CreditCardApplication {

    /**
     * The unique identifier for this credit card application request.
     */
    @Id
    private UUID requestId;

    /**
     * A unique, human-readable request number generated upon submission.
     */
    @Column(unique = true)
    private String requestNumber;

    /**
     * The date and time when the application was submitted.
     */
    @Column
    private LocalDateTime submissionDate;

    /**
     * The current status of the credit card application (e.g., CREATED, EN_REVISION, APPROVED, REJECTED).
     */
    @Column(nullable = false)
    private String status;

    /**
     * Indicates whether the application process has been started by the user.
     */
    @Column(nullable = false)
    private boolean started;

    /**
     * Indicates whether all required form data has been completed.
     */
    @Column(nullable = false)
    private boolean formComplete;

    /**
     * Indicates whether all required documents have been attached.
     */
    @Column(nullable = false)
    private boolean documentsAttached;

    /**
     * The credit limit approved or requested for this application.
     */
    @Column
    private double creditLimit;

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
     * The type of credit card requested by the applicant.
     */
    @Column
    private String cardTypeRequested;

    /**
     * Indicates whether the applicant has accepted the terms and conditions.
     */
    @Column(nullable = false)
    private boolean termsAccepted;

    /**
     * Indicates whether the applicant has consented to personal data processing.
     */
    @Column(nullable = false)
    private boolean dataProcessingConsent;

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

    /**
     * The ID of the attached identification document.
     */
    @Column
    private UUID identificationDocumentId;

    /**
     * The ID of the attached proof of income document.
     */
    @Column
    private UUID creditReportDocumentId;

    /**
     * The ID of the attached proof of income document.
     */
    @Column
    private UUID proofOfIncomeDocumentId;

    /**
     * Default constructor. Initializes default values for a new application.
     * This constructor is called when a new {@code CreditCardApplication} is instantiated.
     */
    public CreditCardApplication() {
        this.requestId = UUID.randomUUID();
        this.started = false;
        this.formComplete = false;
        this.documentsAttached = false;
        this.status = "CREATED"; // Initial status
    }

    public boolean areDocumentsAttached() {
        return this.documentsAttached;
    }

    public UUID getProofOfIncomeDocumentId() {
        return proofOfIncomeDocumentId;
    }

    public void setProofOfIncomeDocumentId(UUID proofOfIncomeDocumentId) {
        this.proofOfIncomeDocumentId = proofOfIncomeDocumentId;
    }
}
