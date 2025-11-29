package org.jala.university.domain.repository;

import org.jala.university.domain.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for {@link Card} entities.
 */
@Repository
public interface CardRepository extends JpaRepository<Card, UUID> {

    /**
     * Finds a card by the user's ID.
     *
     * @param userId The UUID of the user.
     * @return The card associated with the user, or null if not found.
     */
    Card findByUserId(UUID userId);

    /**
     * Retrieves all cards in the system.
     *
     * @return A list of all cards.
     */
    @Override
    List<Card> findAll();
}
