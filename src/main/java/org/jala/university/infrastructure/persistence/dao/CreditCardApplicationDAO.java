package org.jala.university.infrastructure.persistence.dao;

import java.util.Optional;
import org.jala.university.domain.entity.CreditCardApplication;

import java.util.List;
import java.util.UUID;

public interface CreditCardApplicationDAO {
    List<CreditCardApplication> findAllSentApplications();
    void updateApplicationStatus(UUID requestId, String newStatus);
    Optional<CreditCardApplication> findById(UUID id);
    void update(CreditCardApplication application);
}
