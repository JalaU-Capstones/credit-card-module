package org.jala.university.domain.repository;

import org.jala.university.domain.entity.User;
import java.util.UUID;

public interface UserPort {
    User findById(UUID id);
}
