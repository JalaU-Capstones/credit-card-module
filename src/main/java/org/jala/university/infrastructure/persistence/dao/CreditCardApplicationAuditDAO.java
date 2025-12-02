package org.jala.university.infrastructure.persistence.dao;

import org.jala.university.domain.entity.CreditCardApplicationAudit;

public interface CreditCardApplicationAuditDAO {
  void save(CreditCardApplicationAudit audit);
}
