package org.jala.university.domain.valueobjects;

import java.util.Objects;

public final class OficialId {
    private final String value;

    public OficialId(String value) {
        this.value = Objects.requireNonNull(value, "OficialId no puede ser nulo");
    }

    public String getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        OficialId oficialId = (OficialId) o;
        return Objects.equals(value, oficialId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
