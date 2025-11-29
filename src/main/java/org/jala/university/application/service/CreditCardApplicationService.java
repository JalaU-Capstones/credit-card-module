package org.jala.university.application.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.domain.entity.CreditCardApplicationAudit;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationAuditDAO;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class CreditCardApplicationService {

  private final CreditCardApplicationDAO applicationDAO;
  private final CreditCardApplicationAuditDAO auditDAO;

  public CreditCardApplicationService(CreditCardApplicationDAO applicationDAO,
      CreditCardApplicationAuditDAO auditDAO) {
    this.applicationDAO = applicationDAO;
    this.auditDAO = auditDAO;
  }

  /**
   * Actualiza la aplicación de tarjeta de crédito. Si algún campo cambia, se guarda un registro de auditoría.
   *
   * @param updatedApp La nueva aplicación con la que se actualizará la existente.
   * @param changedBy El ID del usuario que está realizando los cambios.
   * @throws RuntimeException Si no se encuentra la aplicación a actualizar.
   */
  @Transactional
  public void updateApplication(CreditCardApplication updatedApp, UUID changedBy) {
    CreditCardApplication existingApp = applicationDAO.findById(updatedApp.getId())
        .orElseThrow(() -> new RuntimeException("Application not found"));

    // Ejemplo de auditoría para fullName
    if (!existingApp.getFullName().equals(updatedApp.getFullName())) {
      CreditCardApplicationAudit audit = new CreditCardApplicationAudit();
      audit.setApplicationId(existingApp.getId());
      audit.setFieldName("fullName");
      audit.setOldValue(existingApp.getFullName());
      audit.setNewValue(updatedApp.getFullName());
      audit.setChangedAt(LocalDateTime.now());
      audit.setChangedBy(changedBy);
      auditDAO.save(audit);
    }

    // Actualizar campos básicos
    existingApp.setFullName(updatedApp.getFullName());
    existingApp.setMonthlyIncome(updatedApp.getMonthlyIncome());
    existingApp.setOtherIncome(updatedApp.getOtherIncome());
    existingApp.setTotalIncome(
        (updatedApp.getMonthlyIncome() != null ? updatedApp.getMonthlyIncome() : 0.0)
            + (updatedApp.getOtherIncome() != null ? updatedApp.getOtherIncome() : 0.0)
    );
    existingApp.setSubmittedAt(LocalDateTime.now());

    // Guardar cambios
    applicationDAO.update(existingApp);
  }

}
