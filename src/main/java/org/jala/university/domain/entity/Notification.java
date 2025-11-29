package org.jala.university.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Represents a notification entity in the domain layer.
 * This class is designed for extension and is not final.
 */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Notification extends BaseEntity {

    private static final int COLUMN_LENGTH = 512;

    /**
     * The ID of the user who should receive the notification.
     * This method can be overridden by subclasses if customization is required.
     */
    @Column(nullable = false)
    private UUID userId;

    /**
     * The content of the notification message.
     * This method can be overridden by subclasses if customization is required.
     */
    @Column(nullable = false, length = COLUMN_LENGTH)
    private String message;

    /**
     * The ID of the entity related to this notification, such as a credit card application.
     * This method can be overridden by subclasses if customization is required.
     */
    @Column
    private UUID relatedEntityId;

    /**
     * Indicates whether the notification has been read by the user.
     * This method can be overridden by subclasses if customization is required.
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean isRead = false;
}
