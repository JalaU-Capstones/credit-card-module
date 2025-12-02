package org.jala.university.domain.repository;

import java.util.List;
import java.util.UUID;
import org.jala.university.domain.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for managing {@link Notification} entities.
 * Provides standard CRUD operations and custom queries for notifications.
 * This interface can be extended by subclasses if customization is required.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    /**
     * Finds all notifications for a specific user ID.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param userId The UUID of the user.
     * @return A list of notifications for the given user.
     */
    List<Notification> findByUserId(UUID userId);
}
