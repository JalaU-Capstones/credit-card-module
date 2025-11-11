package org.jala.university.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

public final class ClienteId {
    private final String value;

    public ClienteId(String value) {
        this.value = Objects.requireNonNull(value, "ClienteId no puede ser nulo");
    }

    public static ClienteId generate() {
        return new ClienteId("CLI-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
    }

    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ClienteId clienteId = (ClienteId) o;
        return Objects.equals(value, clienteId.value);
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