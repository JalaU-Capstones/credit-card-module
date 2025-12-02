package org.jala.university.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.enums.EstadoSolicitud;

public interface CreditCardApplicationRepository {
    CreditCardApplication save(CreditCardApplication application);
    Optional<CreditCardApplication> findById(UUID id);
    List<CreditCardApplication> findByUserId(UUID userId); // Added
    List<CreditCardApplication> findByUserIdAndStatus(UUID userId, EstadoSolicitud status); // Added
    boolean existsById(UUID applicationId); // Added
    void deleteById(UUID applicationId); // Added
}
