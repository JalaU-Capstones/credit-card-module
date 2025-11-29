package org.jala.university.domain.enums;
//Step 2: Green minimal code to pass test
public enum TransactionType {
    COMPRA("Compra"),
    PAGO("Pago"),
    RETIRO("Retiro");
    private final String displayName;

    TransactionType(final String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
