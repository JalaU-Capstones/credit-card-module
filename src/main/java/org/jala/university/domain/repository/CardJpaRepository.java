package org.jala.university.domain.repository;

import org.jala.university.domain.entity.Card;
import org.jala.university.domain.enums.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA repository for the {@link Card} entity.
 * Provides standard CRUD operations and custom query methods for cards.
 */
public interface CardJpaRepository extends JpaRepository<Card, UUID> {
    /**
     * Finds all active cards associated with a specific user ID.
     *
     * @param userId The UUID of the user.
     * @param status The status of the cards to find (e.g., ACTIVE).
     * @return A list of cards belonging to the user with the specified status.
     */
    List<Card> findByUserIdAndStatus(UUID userId, CardStatus status);

    /**
     * Finds a card by its user ID.
     * Note: This assumes a user might have only one card or returns the first one found.
     * If a user can have multiple cards, consider using findByUserIdAndStatus or a List return type.
     *
     * @param userId The UUID of the user.
     * @return An Optional containing the card if found, or empty otherwise.
     */
    Optional<Card> findByUserId(UUID userId);
}
