package org.jala.university.domain.entity;

/**
 * Represents the types of cards that can be requested.
 */
public enum CardType {
    CREDIT("Crédito"),
    DEBIT("Débito");

    private final String displayName;

    CardType(final String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
