package org.jala.university.domain.enums;
//Step 2: Green minimal code to pass test
public enum TransactionState {
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada"),
    PENDIENTE("Pendiente");
    private final String displayName;

    TransactionState(final String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
