package org.jala.university.infrastructure.persistence.adapter;

import org.jala.university.commons.domain.repository.Repository;
import org.jala.university.domain.entity.Account;
import org.jala.university.domain.repository.AccountRepository;

import java.util.List;
import java.util.Optional; // Import Optional
import java.util.UUID;

/**
 * Adapter for AccountRepository that avoids CGLIB proxying issues.
 * Implements only the custom repository interface, not JpaRepository.
 */
public final class AccountRepositoryAdapter implements Repository<Account, UUID> {

    private final AccountRepository delegate;

    public AccountRepositoryAdapter(AccountRepository delegate) {
        this.delegate = delegate;
    }

    @Override
    public Optional<Account> findById(UUID id) { // Change return type to Optional<Account>
        return delegate.findById(id);
    }

    @Override
    public List<Account> findAll() {
        return delegate.findAll();
    }

    @Override
    public Account save(Account entity) {
        return delegate.save(entity);
    }

    @Override
    public void delete(Account entity) {
        delegate.delete(entity);
    }

    @Override
    public void deleteById(UUID entityId) {
        delegate.deleteById(entityId);
    }

    @Override
    public void deleteAll() { // Add deleteAll method
        delegate.deleteAll();
    }

    /**
     * Delegates to the underlying AccountRepository.
     * @param accountNumber The account number to search for.
     * @return The account associated with the given account number, or null if not found.
     */
    public Optional<Account> findByAccountNumber(String accountNumber) { // Change return type to Optional<Account>
        return delegate.findByAccountNumber(accountNumber);
    }
}
