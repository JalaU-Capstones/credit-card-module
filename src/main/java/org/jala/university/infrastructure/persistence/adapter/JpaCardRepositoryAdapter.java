package org.jala.university.infrastructure.persistence.adapter;

import org.jala.university.domain.entity.Card;
import org.jala.university.domain.enums.CardStatus;
import org.jala.university.domain.repository.CardJpaRepository;
import org.jala.university.domain.repository.CardRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Adapter implementation for the {@link CardRepository} domain interface,
 * utilizing Spring Data JPA through {@link CardJpaRepository}.
 * This class bridges the domain's repository contract with the JPA persistence mechanism.
 */
@Repository
public class JpaCardRepositoryAdapter implements CardRepository {

    private final CardJpaRepository cardJpaRepository;

    /**
     * Constructs a new JpaCardRepositoryAdapter with the necessary JPA repository.
     *
     * @param cardJpaRepository The Spring Data JPA repository for Card entities.
     */
    public JpaCardRepositoryAdapter(CardJpaRepository cardJpaRepository) {
        this.cardJpaRepository = cardJpaRepository;
    }

    /**
     * Finds all active cards associated with a specific user ID.
     *
     * @param userId The UUID of the user.
     * @return A list of active cards belonging to the user.
     */
    @Override
    public List<Card> findActiveByUserId(UUID userId) {
        return cardJpaRepository.findByUserIdAndStatus(userId, CardStatus.ACTIVE);
    }

    /**
     * Finds a card by its unique identifier.
     *
     * @param id The UUID of the card.
     * @return An {@link Optional} containing the Card if found, or empty otherwise.
     */
    @Override
    public Optional<Card> findById(UUID id) {
        return cardJpaRepository.findById(id);
    }

    /**
     * Saves a new card or updates an existing one.
     *
     * @param card The Card entity to save.
     * @return The saved Card entity.
     */
    @Override
    public Card save(Card card) {
        return cardJpaRepository.save(card);
    }

    /**
     * Updates an existing card.
     *
     * @param card The Card entity to update.
     * @return The updated Card entity.
     */
    @Override
    public Card update(Card card) {
        return cardJpaRepository.save(card); // JpaRepository's save handles both insert and update
    }

    /**
     * Retrieves all card entities.
     *
     * @return A list of all Card entities.
     */
    @Override
    public List<Card> findAll() {
        return cardJpaRepository.findAll();
    }

    /**
     * Finds a card by its user ID.
     *
     * @param userId The UUID of the user.
     * @return An Optional containing the card if found, or empty otherwise.
     */
    @Override
    public Optional<Card> findByUserId(UUID userId) {
        return cardJpaRepository.findByUserId(userId);
    }

    /**
     * Deletes a card by its unique identifier.
     *
     * @param id The UUID of the card to delete.
     */
    @Override
    public void deleteById(UUID id) {
        cardJpaRepository.deleteById(id);
    }
}
