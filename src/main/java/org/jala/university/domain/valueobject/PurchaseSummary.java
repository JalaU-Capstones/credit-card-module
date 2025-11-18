package org.jala.university.domain.valueobject;

import java.math.BigDecimal;

/**
 * Value object for summarizing a purchase.
 */
public final class PurchaseSummary {
    private final String maskedCardNumber;
    private final BigDecimal amount;
    private final String commercialName;
    private final String concept;
    private final BigDecimal currentCredit;
    private final BigDecimal newCredit;

    public PurchaseSummary(final String maskedCardNumber, final BigDecimal amount,
                           final String commercialName, final String concept,
                           final BigDecimal currentCredit, final BigDecimal newCredit) {
        this.maskedCardNumber = maskedCardNumber;
        this.amount = amount;
        this.commercialName = commercialName;
        this.concept = concept;
        this.currentCredit = currentCredit;
        this.newCredit = newCredit;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }
    public BigDecimal getAmount() {
        return amount;
    }
    public String getCommercialName() {
        return commercialName;
    }
    public String getConcept() {
        return concept;
    }
    public BigDecimal getCurrentCredit() {
        return currentCredit;
    }
    public BigDecimal getNewCredit() {
        return newCredit;
    }
}
