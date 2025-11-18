package org.jala.university.domain.enums;

/**
 * Represents the possible final outcomes for a credit or debit card application
 * processed by the credit officer.
 */
public enum StatusResultCardApplication {
    /**
     * Indicates that the card application has been submitted by the user and is pending review.
     */
    ENVIADA,
    /**
     * Indicates that the card application has been formally approved by the credit officer.
     * The client will proceed to the next steps (e.g., card issuance).
     */
    APROBADA,
    /**
     * Indicates that the card application has been formally rejected by credit officer.
     * The client's request will not proceed further.
     */
    RECHAZADA
}
