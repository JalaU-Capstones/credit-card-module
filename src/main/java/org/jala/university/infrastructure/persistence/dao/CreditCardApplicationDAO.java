package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.UUID;

public interface CreditCardApplicationDAO {
    List<CreditCardApplication> findAllSentApplications();
    void updateApplicationStatus(UUID requestId, String newStatus);
    List<CreditCardApplication> findByUserId(UUID userId);
    List<CreditCardApplication> findAll(); // Nuevo método añadido
}
