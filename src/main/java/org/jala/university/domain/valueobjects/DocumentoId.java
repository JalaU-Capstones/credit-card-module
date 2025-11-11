package org.jala.university.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

public final class DocumentoId {
    private final String value;
    private static final int ID_LENGTH = 8;

    public DocumentoId(String value) {
        this.value = Objects.requireNonNull(value, "DocumentoId no puede ser nulo");
    }

    public static DocumentoId generate() {
        return new DocumentoId("DOC-" + UUID.randomUUID().toString().substring(0, ID_LENGTH).toUpperCase());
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
        DocumentoId that = (DocumentoId) o;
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
