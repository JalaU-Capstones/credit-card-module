package org.jala.university.infrastructure.persistence;

import org.jala.university.domain.entity.User;
import org.jala.university.domain.repository.UserPort;

import java.util.UUID;

public final class UserPortImpl implements UserPort {
    @Override
    public User findById(UUID id) {
        // This is a mock implementation.
        // In a real scenario, this would call the user service/repository.
        User user = new User();
        user.setId(id);
        user.setEmail("test@example.com");
        return user;
    }
}
