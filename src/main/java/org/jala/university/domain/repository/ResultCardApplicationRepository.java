package org.jala.university.domain.repository;

import org.jala.university.domain.entity.ResultCardApplication;
import org.jala.university.commons.domain.repository.Repository;

import java.util.List;
import java.util.UUID;

public interface ResultCardApplicationRepository extends Repository<ResultCardApplication, UUID> {
    List<ResultCardApplication> findByUserId(UUID userId);
}
