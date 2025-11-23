package org.jala.university.infrastructure.persistance;

import org.jala.university.domain.entity.User;
import org.jala.university.domain.repository.UserRepository;

import java.util.UUID;

/**
 * Adapter for UserRepository that allows Spring proxying.
 * This class wraps the UserRepositoryImpl from the account-module
 * to avoid CGLIB proxying issues with final classes.
 */
public final class UserRepositoryAdapter implements UserRepository {

    private final UserRepository delegate;

    public UserRepositoryAdapter(UserRepository delegate) {
        this.delegate = delegate;
    }

    @Override
    public User findById(UUID id) {
        return delegate.findById(id);
    }

    @Override
    public java.util.List<User> findAll() {
        return delegate.findAll();
    }

    @Override
    public User save(User entity) {
        return delegate.save(entity);
    }

    @Override
    public void delete(User entity) {
        delegate.delete(entity);
    }

    @Override
    public void deleteById(UUID entityId) {
        delegate.deleteById(entityId);
    }

    @Override
    public User findByUsername(String username) {
        return delegate.findByUsername(username);
    }
}
