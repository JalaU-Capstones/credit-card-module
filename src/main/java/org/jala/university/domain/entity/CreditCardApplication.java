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
 * Entidad que representa una solicitud de tarjeta de crédito en el sistema bancario.
 * <p>
 * Esta entidad almacena toda la información necesaria para una solicitud de tarjeta de crédito,
 * incluyendo datos personales, detalles de empleo, información financiera y referencias a
 * documentos adjuntos.
 * </p>
 *
 * @author Equipo de Desarrollo - Jala University
 * @version 1.0
 * @since 2024-01
 */
@Entity
@Table(name = "credit_card_application")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CreditCardApplication extends BaseEntity {

    /**
     * Campo de versión para control de concurrencia optimista.
     * Utilizado por JPA para detectar modificaciones simultáneas.
     */
    @Version
    private Integer version;

    /**
     * Un número de solicitud único y legible, generado al momento de la presentación.
     */
    @Column(unique = true)
    private String requestNumber;

    /**
     * El estado actual de la solicitud de tarjeta de crédito (por ejemplo, PENDIENTE,
     * EN_REVISION, APROBADA, RECHAZADA).
     */
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    @Default
    private EstadoSolicitud status = EstadoSolicitud.PENDIENTE;

    /**
     * Indica si el proceso de solicitud ha sido iniciado por el usuario.
     */
    @Column(nullable = false)
    @Default
    private boolean started = false;

    /**
     * Indica si todos los datos requeridos del formulario han sido completados.
     */
    @Column(nullable = false)
    @Default
    private boolean formComplete = false;

    /**
     * El límite de crédito aprobado o solicitado para esta aplicación.
     */
    @Column
    private Double creditLimit;

    /**
     * El tipo de documento de identificación proporcionado por el solicitante.
     */
    @Column
    private String documentType;

    /**
     * El número de identificación del documento proporcionado.
     */
    @Column
    private String documentNumber;

    /**
     * El nombre completo del solicitante.
     */
    @Column
    private String fullName;

    /**
     * La fecha de nacimiento del solicitante.
     */
    @Column
    private LocalDate dateOfBirth;

    /**
     * El país de nacimiento del solicitante.
     */
    @Column
    private String countryOfBirth;

    /**
     * El estado civil del solicitante.
     */
    @Column
    private String maritalStatus;

    /**
     * El número de teléfono principal del solicitante.
     */
    @Column
    private String phoneNumber;

    /**
     * La dirección de correo electrónico del solicitante.
     */
    @Column
    private String email;

    /**
     * El nombre de una referencia personal.
     */
    @Column
    private String referenceName;

    /**
     * La relación de la referencia personal con el solicitante.
     */
    @Column
    private String referenceRelationship;

    /**
     * El número de teléfono de la referencia personal.
     */
    @Column
    private String referencePhoneNumber;

    /**
     * El país de la dirección del solicitante.
     */
    @Column
    private String addressCountry;

    /**
     * La ciudad de la dirección del solicitante.
     */
    @Column
    private String addressCity;

    /**
     * El código postal de la dirección del solicitante.
     */
    @Column
    private String addressZipCode;

    /**
     * El nombre de la calle de la dirección del solicitante.
     */
    @Column
    private String addressStreet;

    /**
     * El número de casa o edificio de la dirección del solicitante.
     */
    @Column
    private String addressNumber;

    /**
     * La zona o barrio de la dirección del solicitante.
     */
    @Column
    private String addressZone;

    /**
     * El tipo de vivienda en la que reside el solicitante (por ejemplo, propia, alquilada).
     */
    @Column
    private String housingType;

    /**
     * El estado laboral del solicitante (por ejemplo, empleado, autónomo, desempleado).
     */
    @Column
    private String employmentStatus;

    /**
     * El nombre de la empresa donde trabaja el solicitante.
     */
    @Column
    private String companyName;

    /**
     * El puesto o cargo del solicitante en su empresa.
     */
    @Column
    private String position;

    /**
     * La antigüedad laboral en meses.
     */
    @Column
    private Integer employmentTenureMonths;

    /**
     * El tipo de contrato laboral (por ejemplo, indefinido, temporal).
     */
    @Column
    private String contractType;

    /**
     * El ingreso mensual del solicitante.
     */
    @Column
    private Double monthlyIncome;

    /**
     * La moneda del ingreso mensual.
     */
    @Column
    private String incomeCurrency;

    /**
     * Otras fuentes de ingresos del solicitante.
     */
    @Column
    private Double otherIncome;

    /**
     * El ingreso total calculado del solicitante (ingreso mensual + otros ingresos).
     */
    @Column
    private Double totalIncome;

    /**
     * El saldo actual en la cuenta bancaria del solicitante.
     */
    @Column
    private Double accountBalance;

    /**
     * La moneda del saldo de la cuenta.
     */
    @Column
    private String accountBalanceCurrency;

    /**
     * Los gastos mensuales del solicitante.
     */
    @Column
    private Double monthlyExpenses;

    /**
     * La capacidad de pago del solicitante.
     */
    @Column
    private Double paymentCapacity;

    /**
     * El límite de crédito máximo calculado para el solicitante.
     */
    @Column
    private Double maxCreditLimit;

    /**
     * El tipo de tarjeta de crédito solicitado por el solicitante.
     */
    @Column
    @Enumerated(EnumType.STRING)
    private CardType cardTypeRequested;

    /**
     * Indica si el solicitante ha aceptado los términos y condiciones.
     */
    @Column(nullable = false)
    @Default
    private boolean termsAccepted = false;

    /**
     * Indica si el solicitante ha dado su consentimiento para el procesamiento de datos personales.
     */
    @Column(nullable = false)
    @Default
    private boolean dataProcessingConsent = false;

    /**
     * Referencia al ID de la cuenta de usuario asociada.
     */
    @Column
    private UUID accountId;

    /**
     * Referencia al ID del usuario asociado.
     */
    @Column(nullable = false) // Added nullable = false
    private UUID userId;

    /**
     * Lista de documentos adjuntos a esta solicitud de tarjeta de crédito.
     * La relación es One-to-Many y se gestiona en cascada.
     */
    @OneToMany(mappedBy = "solicitud", cascade = CascadeType.ALL,
            orphanRemoval = true, fetch = FetchType.EAGER) // Línea dividida
    @Default
    private List<AttachedDocument> attachedDocuments = new ArrayList<>();

    /**
     * La fecha y hora en que la solicitud fue enviada.
     */
    @Column
    private LocalDateTime submittedAt;

    /**
     * Añade un documento adjunto a la lista de documentos de esta solicitud.
     * Establece la referencia inversa del documento a esta solicitud.
     *
     * @param document El documento a añadir.
     */
    public void addAttachedDocument(AttachedDocument document) {
        attachedDocuments.add(document);
        document.setSolicitud(this); // Establecer la referencia inversa
    }

    /**
     * Establece la lista de documentos adjuntos, eliminando cualquier documento existente
     * previamente. Si la lista proporcionada no es nula, cada documento se añade
     * individualmente para establecer la referencia inversa.
     *
     * @param documents La nueva lista de documentos.
     */
    public void setAttachedDocuments(List<AttachedDocument> documents) { // Línea dividida
        this.attachedDocuments.clear();
        if (documents != null) {
            documents.forEach(this::addAttachedDocument);
        }
    }

    /**
     * Verifica si hay documentos adjuntos a la solicitud.
     *
     * @return {@code true} si hay documentos adjuntos, {@code false} en caso contrario.
     */
    public boolean isDocumentsAttached() {
        return !attachedDocuments.isEmpty();
    }

    /**
     * Recupera el ID del documento de identificación, si está presente en la lista de
     * documentos adjuntos.
     *
     * @return El UUID del documento de identificación, o {@code null} si no se encuentra.
     */
    public UUID getIdentificationDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.IDENTIFICACION)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Recupera el ID del comprobante de ingresos, si está presente en la lista de
     * documentos adjuntos.
     *
     * @return El UUID del comprobante de ingresos, o {@code null} si no se encuentra.
     */
    public UUID getProofOfIncomeDocumentId() {
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.COMPROBANTE_INGRESOS)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Recupera el ID del documento de reporte de central de riesgo, si está presente en la
     * lista de documentos adjuntos.
     *
     * @return El UUID del documento de reporte de central de riesgo, o {@code null} si no
     * se encuentra.
     */
    public UUID getCreditReportDocumentId() { // Línea dividida
        return attachedDocuments.stream()
                .filter(doc -> doc.getDocumentType() == DocumentType.REPORTE_CENTRAL_RIESGO)
                .map(AttachedDocument::getId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Obtiene el nombre completo del solicitante.
     *
     * @return El nombre completo del solicitante.
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Establece el nombre completo del solicitante.
     *
     * @param fullName El nombre completo del solicitante.
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Obtiene el ID del usuario asociado a la solicitud.
     *
     * @return El {@link UUID} del usuario.
     */
    public UUID getUserId() {
        return userId;
    }

    /**
     * Establece el ID del usuario asociado a la solicitud.
     *
     * @param userId El {@link UUID} del usuario.
     */
    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    /**
     * Obtiene el ingreso mensual del solicitante.
     *
     * @return El ingreso mensual del solicitante.
     */
    public Double getMonthlyIncome() {
        return monthlyIncome;
    }

    /**
     * Establece el ingreso mensual del solicitante.
     *
     * @param monthlyIncome El ingreso mensual del solicitante.
     */
    public void setMonthlyIncome(Double monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    /**
     * Sets the card type requested and handles conditional logic for credit limits.
     * For debit cards, credit limits are automatically set to null.
     *
     * @param cardTypeRequested the requested card type
     */
    public void setCardTypeRequested(CardType cardTypeRequested) {
        this.cardTypeRequested = cardTypeRequested;

        // Auto-clear credit limits for debit cards
        if (cardTypeRequested == CardType.DEBIT) {
            this.creditLimit = null;
            this.maxCreditLimit = null;
        }
    }
}
