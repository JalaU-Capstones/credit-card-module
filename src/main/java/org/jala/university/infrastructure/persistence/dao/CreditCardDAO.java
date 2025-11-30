package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.CreditCard;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CreditCardDAO {
    Optional<CreditCard> findById(UUID id);
    Optional<CreditCard> findByIdForUpdate(UUID id);
    List<CreditCard> findByUserId(UUID userId);
    List<CreditCard> findActiveByUserId(UUID userId);
    void update(CreditCard card);
}
