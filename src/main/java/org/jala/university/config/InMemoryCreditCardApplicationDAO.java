package org.jala.university.config;

import org.jala.university.domain.entity.CreditCardApplication;
import org.jala.university.infrastructure.persistence.dao.CreditCardApplicationDAO;
import java.util.*;

public final class InMemoryCreditCardApplicationDAO implements CreditCardApplicationDAO {

  private final Map<UUID, CreditCardApplication> applications = new HashMap<>();

  @Override
  public List<CreditCardApplication> findAllSentApplications() {
    List<CreditCardApplication> sentApplications = new ArrayList<>();
    for (CreditCardApplication application : applications.values()) {
      if ("SENT".equalsIgnoreCase(application.getStatus())) {
        sentApplications.add(application);
      }
    }
    return sentApplications;
  }

  @Override
  public void updateApplicationStatus(UUID requestId, String newStatus) {
    CreditCardApplication application = applications.get(requestId);
    if (application != null) {
      application.setStatus(newStatus);
    } else {
      System.out.println("Application not found with id: " + requestId);
    }
  }

  @Override
  public Optional<CreditCardApplication> findById(UUID id) {
    return Optional.ofNullable(applications.get(id));
  }

  @Override
  public void update(CreditCardApplication application) {
    applications.put(application.getId(), application);
  }
}
