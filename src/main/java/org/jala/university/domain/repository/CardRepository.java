package org.jala.university.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jala.university.domain.entity.Card;

public interface CardRepository {
    List<Card> findActiveByUserId(UUID userId);
    Optional<Card> findById(UUID id);
    Card save(Card card);
    Card update(Card card);
    List<Card> findAll();
    Optional<Card> findByUserId(UUID userId);

    /**
     * Deletes a card by its unique identifier.
     *
     * @param id The UUID of the card to delete.
     */
    void deleteById(UUID id);
}
