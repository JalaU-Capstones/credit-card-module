package org.jala.university.infrastructure.persistence.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.jala.university.domain.entity.CreditCardApplicationAudit;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class CreditCardApplicationAuditDAOImpl implements CreditCardApplicationAuditDAO {

  @PersistenceContext
  private EntityManager entityManager;

  /**
   * Guarda un registro de auditoría para una aplicación de tarjeta de crédito. Este método puede
   * ser sobrescrito por subclases para proporcionar implementaciones específicas de persistencia.
   *
   * @param audit Los datos de auditoría que se van a guardar.
   */

  @Override
  public final void save(CreditCardApplicationAudit audit) {
    entityManager.persist(audit);
  }

}
