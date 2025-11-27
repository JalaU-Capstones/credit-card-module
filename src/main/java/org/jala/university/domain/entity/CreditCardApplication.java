package org.jala.university.domain.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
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
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder // Cambiado a SuperBuilder
@EqualsAndHashCode(callSuper = true) // Añadido para Lombok
@ToString(callSuper = true) // Añadido para Lombok
public class CreditCardApplication extends BaseEntity { // Eliminado 'final'

    @Version
    private Integer version;

    /**
     * A unique, human-readable request number generated upon submission.
     */
    @Column(unique = true)
    private String requestNumber;

    /**
     * The current status of the credit card application (e.g., PENDIENTE, EN_REVISION, APROBADA, RECHAZADA).
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Default
    private EstadoSolicitud status = EstadoSolicitud.PENDIENTE;

    /**
     * Indicates whether the application process has been started by the user.
     */
    @Column(nullable = false)
    @Default
    private boolean started = false;

    /**
     * Indicates whether all required form data has been completed.
     */
    @Column(nullable = false)
    @Default
    private boolean formComplete = false;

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
     * The applicant\'s monthly expenses.
     */
    @Column
    private Double monthlyExpenses;

    /**
     * The applicant\'s payment capacity.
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
    @Default
    private boolean termsAccepted = false;

    /**
     * Indicates whether the applicant has consented to personal data processing.
     */
    @Column(nullable = false)
    @Default
    private boolean dataProcessingConsent = false;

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

    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Default
    private List<AttachedDocument> attachedDocuments = new ArrayList<>();

    @Column
    private LocalDateTime submittedAt;

    // Los getters y setters son generados por Lombok @Getter y @Setter.
    // Se han eliminado los métodos manuales para evitar conflictos con Checkstyle.

    /**
     * Adds an attached document to the list of documents.
     *
     * @param document The document to add.
     */
    public void addAttachedDocument(AttachedDocument document) {
        attachedDocuments.add(document);
        document.setSolicitud(this); // CAMBIO AQUI: Establecer la referencia inversa
    }

    /**
     * Sets the list of attached documents, clearing any existing ones.
     *
     * @param documents The new list of documents.
     */
    public void setAttachedDocuments(List<AttachedDocument> documents) {
        this.attachedDocuments.clear();
        if (documents != null) {
            documents.forEach(this::addAttachedDocument);
        }
    }

    /**
     * Checks if there are any documents attached to the application.
     *
     * @return true if documents are attached, false otherwise.
     */
    public boolean isDocumentsAttached() {
        return !attachedDocuments.isEmpty();
    }

    /**
     * Retrieves the ID of the identification document, if present.
     *
     * @return The UUID of the identification document, or null if not found.
     */
    public UUID getIdentificationDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.IDENTIFICACION)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves the ID of the proof of income document, if present.
     *
     * @return The UUID of the proof of income document, or null if not found.
     */
    public UUID getProofOfIncomeDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.COMPROBANTE_INGRESOS)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Retrieves the ID of the credit report document, if present.
     *
     * @return The UUID of the credit report document, or null if not found.
     */
    public UUID getCreditReportDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.REPORTE_CENTRAL_RIESGO)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }
}
