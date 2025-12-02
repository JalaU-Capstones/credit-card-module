package org.jala.university.infrastructure.persistence.adapter;

import org.jala.university.domain.entity.User;
import org.jala.university.domain.enums.UserRole; // Import UserRole
import org.jala.university.domain.repository.UserRepository;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery;

import java.util.List;
import java.util.Optional; // Importar Optional
import java.util.UUID;
import java.util.function.Function;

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

    // Custom methods from org.jala.university.domain.repository.UserRepository
    @Override
    public Optional<User> findByUsername(String username) { // Cambiado a Optional<User>
        return delegate.findByUsername(username);
    }

    @Override
    public Optional<User> findByEmail(String email) { // Implementación de findByEmail
        return delegate.findByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return delegate.existsByUsername(username);
    }

    @Override
    public List<User> findByRole(UserRole role) { // Add findByRole method
        return delegate.findByRole(role);
    }

    // CrudRepository methods
    @Override
    public <S extends User> S save(S entity) {
        return delegate.save(entity);
    }

    @Override
    public <S extends User> List<S> saveAll(Iterable<S> entities) {
        return delegate.saveAll(entities);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return delegate.findById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return delegate.existsById(id);
    }

    @Override
    public List<User> findAll() {
        return delegate.findAll();
    }

    @Override
    public List<User> findAllById(Iterable<UUID> ids) {
        return delegate.findAllById(ids);
    }

    @Override
    public long count() {
        return delegate.count();
    }

    @Override
    public void deleteById(UUID id) {
        delegate.deleteById(id);
    }

    @Override
    public void delete(User entity) {
        delegate.delete(entity);
    }

    @Override
    public void deleteAllById(Iterable<? extends UUID> ids) {
        delegate.deleteAllById(ids);
    }

    @Override
    public void deleteAll(Iterable<? extends User> entities) {
        delegate.deleteAll(entities);
    }

    @Override
    public void deleteAll() {
        delegate.deleteAll();
    }

    // PagingAndSortingRepository methods
    @Override
    public List<User> findAll(Sort sort) {
        return delegate.findAll(sort);
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        return delegate.findAll(pageable);
    }

    // JpaRepository methods
    @Override
    public void flush() {
        delegate.flush();
    }

    @Override
    public <S extends User> S saveAndFlush(S entity) {
        return delegate.saveAndFlush(entity);
    }
    @Override
    public <S extends User> List<S> saveAllAndFlush(Iterable<S> entities) {
        return delegate.saveAllAndFlush(entities);
    }

    @Override
    public void deleteAllInBatch(Iterable<User> entities) {
        delegate.deleteAllInBatch(entities);
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> ids) {
        delegate.deleteAllByIdInBatch(ids);
    }

    @Override
    public void deleteAllInBatch() {
        delegate.deleteAllInBatch();
    }

    @Override
    public User getOne(UUID id) {
        return delegate.getOne(id);
    }

    @Override
    public User getById(UUID id) {
        return delegate.getById(id);
    }

    @Override
    public User getReferenceById(UUID id) {
        return delegate.getReferenceById(id);
    }

    // QueryByExampleExecutor methods
    @Override
    public <S extends User> Optional<S> findOne(Example<S> example) {
        return delegate.findOne(example);
    }

    @Override
    public <S extends User> List<S> findAll(Example<S> example) {
        return delegate.findAll(example);
    }

    @Override
    public <S extends User> List<S> findAll(Example<S> example, Sort sort) {
        return delegate.findAll(example, sort);
    }

    @Override
    public <S extends User> Page<S> findAll(Example<S> example, Pageable pageable) {
        return delegate.findAll(example, pageable);
    }

    @Override
    public <S extends User> long count(Example<S> example) {
        return delegate.count(example);
    }

    @Override
    public <S extends User> boolean exists(Example<S> example) {
        return delegate.exists(example);
    }

    @Override
    public <S extends User, R> R findBy(Example<S> example, Function<FetchableFluentQuery<S>, R> queryFunction) {
        return delegate.findBy(example, queryFunction);
    }
}
