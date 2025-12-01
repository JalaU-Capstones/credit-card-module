package org.jala.university.infrastructure.persistence.adapter;

import org.jala.university.domain.entity.Transaction;
import org.jala.university.domain.entity.TransactionRecord;
import org.jala.university.domain.enums.TransactionState;
import org.jala.university.domain.enums.TransactionType;
import org.jala.university.domain.repository.TransactionRecordRepository;
import org.jala.university.domain.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementation for the {@link TransactionRepository} domain interface,
 * utilizing Spring Data JPA through {@link TransactionRecordRepository}.
 * This class bridges the domain's transaction contract with the JPA persistence mechanism,
 * mapping between {@link Transaction} domain objects and {@link TransactionRecord} JPA entities.
 * It handles conversions between enum types in the domain and String representations for persistence,
 * and vice-versa, ensuring type safety and robustness.
 * <p>
 * This bean is marked as primary to resolve conflicts when multiple {@link TransactionRepository}
 * implementations are available, ensuring this JPA-based adapter is preferred.
 * </p>
 */
@Primary
@Repository
public class JpaTransactionRepositoryAdapter implements TransactionRepository {

    private final TransactionRecordRepository transactionRecordRepository;

    /**
     * Constructor for dependency injection of the transaction record repository.
     * Uses {@code @Qualifier} to explicitly specify which bean to inject
     * when multiple implementations of the same type exist.
     *
     * @param transactionRecordRepository The transaction record repository to inject,
     *        qualified to use the automatic Spring Data JPA implementation.
     */
    public JpaTransactionRepositoryAdapter(
            @Qualifier("transactionRecordRepository") TransactionRecordRepository transactionRecordRepository) {
        this.transactionRecordRepository = transactionRecordRepository;
    }

    /**
     * Saves a new transaction or updates an existing one.
     * Maps the domain {@link Transaction} object to a {@link TransactionRecord} entity for persistence.
     *
     * @param transaction The domain Transaction object to save.
     * @return The saved domain Transaction object.
     */
    @Override
    public Transaction save(Transaction transaction) {
        TransactionRecord transactionRecord = toTransactionRecord(transaction);
        TransactionRecord savedRecord = transactionRecordRepository.save(transactionRecord);
        return convertToDomain(savedRecord);
    }

    /**
     * Finds a transaction by its unique identifier.
     * Retrieves a {@link TransactionRecord} entity
     * from persistence and maps it back to a domain {@link Transaction} object.
     *
     * @param id The UUID of the transaction.
     * @return The domain Transaction object if found, or null otherwise.
     */
    @Override
    public Transaction findById(UUID id) {
        Optional<TransactionRecord> recordOptional = transactionRecordRepository.findById(id);
        return recordOptional.map(this::convertToDomain).orElse(null);
    }

    /**
     * Maps a domain {@link Transaction} object to a {@link TransactionRecord} JPA entity.
     * This method uses the Builder pattern of {@link TransactionRecord} and handles
     * necessary type conversions between domain
     * (assuming String for type/status) and persistence (enum for type/state) models.
     *
     * @param transaction The domain Transaction object.
     * @return The corresponding TransactionRecord entity.
     */
    private TransactionRecord toTransactionRecord(Transaction transaction) {
        TransactionType transactionType = TransactionType.COMPRA;
        if (transaction.getType() != null) {
            try {
                transactionType = TransactionType.valueOf(transaction.getType());
            } catch (IllegalArgumentException e) {
                // Log error or handle as per business logic, using default
                System.err.println("Invalid TransactionType string: "
                        + transaction.getType() + ". Using default PURCHASE.");
            }
        }

        TransactionState transactionState = TransactionState.PENDIENTE;
        if (transaction.getStatus() != null) {
            try {
                transactionState = TransactionState.valueOf(transaction.getStatus());
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid TransactionStatus string: " + transaction.getStatus()
                        + ". Using default PENDING.");
            }
        }

        return new TransactionRecord.Builder()
                .withRecordId(transaction.getId())
                .withCardNumber(transaction.getCardId() != null ? transaction.getCardId().toString() : null)
                .withDate(transaction.getTimestamp())
                .withAmount(transaction.getAmount())
                .withSourceName(transaction.getCommercialName())
                .withType(transactionType)
                .withState(transactionState)
                .build();
    }

    /**
     * Maps a {@link TransactionRecord} JPA entity back to a domain {@link Transaction} object.
     * This method reconstructs the domain {@link Transaction} from the persistence entity,
     * handling necessary type conversions (enum for type/state to String for type/status).
     *
     * @param record The TransactionRecord entity.
     * @return The corresponding domain Transaction object.
     */
    private Transaction convertToDomain(TransactionRecord record) {
        Transaction transaction = new Transaction();
        transaction.setId(record.getId());
        transaction.setCardId(record.getCardNumber() != null ? UUID.fromString(record.getCardNumber()) : null);
        transaction.setUserId(null); // Assuming Transaction does not have userId or it's set elsewhere
        transaction.setType(record.getType() != null ? record.getType().name() : null);
        // Corrected: record.getAmount() now returns BigDecimal, and Transaction.setAmount() should accept BigDecimal
        transaction.setAmount(record.getAmount());
        transaction.setCommercialName(record.getSourceName());
        transaction.setConcept(null); // Assuming Transaction does not have concept or it's set elsewhere
        transaction.setTimestamp(record.getDate());
        transaction.setStatus(record.getState() != null ? record.getState().name() : null);
        return transaction;
    }
}
