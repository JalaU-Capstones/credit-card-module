package org.jala.university.domain.repository;

import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

// Minimal interface to resolve compilation errors
public interface SolicitudRepository {
    Optional<CreditCardApplication> findById(UUID id);
    List<CreditCardApplication> findAll();
    CreditCardApplication save(CreditCardApplication application);
    void deleteById(UUID id);
}
