package org.jala.university.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

public final class SolicitudId {
    private static final int UUID_SUBSTRING_LENGTH = 8;
    private final String value;

    public SolicitudId(String value) {
        this.value = Objects.requireNonNull(value, "ID no puede ser nulo");
    }

    public static SolicitudId generate() {
        return new SolicitudId("SOL-" + UUID.randomUUID().toString().substring(0, UUID_SUBSTRING_LENGTH).toUpperCase());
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
        SolicitudId that = (SolicitudId) o;
        return Objects.equals(value, that.value);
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
