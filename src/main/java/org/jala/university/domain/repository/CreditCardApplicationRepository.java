package org.jala.university.domain.repository;

import java.util.Optional;
import java.util.UUID;
import org.jala.university.domain.entity.CreditCardApplication;

public interface CreditCardApplicationRepository {
    CreditCardApplication save(CreditCardApplication application);
    Optional<CreditCardApplication> findById(UUID id);
}
