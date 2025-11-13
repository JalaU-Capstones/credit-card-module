package org.jala.university.domain.repository;

import org.jala.university.domain.entity.ResultCardApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ResultCardApplicationRepository extends JpaRepository<ResultCardApplication, UUID> {
    List<ResultCardApplication> findByUserId(UUID userId);
}
