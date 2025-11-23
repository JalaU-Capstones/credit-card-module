package org.jala.university.domain.repository;

import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SolicitudRepository {
    Optional<CreditCardApplication> findById(UUID id);
    List<CreditCardApplication> findAll();
    List<CreditCardApplication> findByUserId(UUID userId);
    CreditCardApplication save(CreditCardApplication application);
    void deleteById(UUID id);
}
