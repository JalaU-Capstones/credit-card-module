package org.jala.university.domain.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import jakarta.persistence.EntityListeners;

/**
 * Base entity class providing common fields for JPA entities.
 * This class includes an auto-generated UUID as the primary key.
 * This class is designed for extension and is not final.
 */
@MappedSuperclass
@Getter
@Setter
@SuperBuilder // Added @SuperBuilder
@NoArgsConstructor()
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class) // Add AuditingEntityListener
public abstract class BaseEntity {

    /**
     * The unique identifier for the entity.
     * This method can be overridden by subclasses if customization is required.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @CreatedDate // Add CreatedDate annotation
    private LocalDateTime createdAt; // Add createdAt field

    @LastModifiedDate // Add LastModifiedDate annotation
    private LocalDateTime updatedAt; // Add updatedAt field

    /**
     * Returns the unique identifier of the entity.
     * This method can be overridden by subclasses if customization is required.
     *
     * @return The UUID of the entity.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the entity.
     * This method can be overridden by subclasses if customization is required.
     *
     * @param id The UUID to set for the entity.
     */
    public void setId(final UUID id) {
        this.id = id;
    }

    /**
     * Returns the creation timestamp of the entity.
     * This method is intended to be safely overridden by subclasses if specific
     * behavior is required, following standard Java overriding rules.
     *
     * @return The creation timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp of the entity.
     * This method is intended to be safely overridden by subclasses if specific
     * behavior is required, following standard Java overriding rules.
     *
     * @param createdAt The creation timestamp to set.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns the last update timestamp of the entity.
     * This method is intended to be safely overridden by subclasses if specific
     * behavior is required, following standard Java overriding rules.
     *
     * @return The last update timestamp.
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last update timestamp of the entity.
     * This method is intended to be safely overridden by subclasses if specific
     * behavior is required, following standard Java overriding rules.
     *
     * @param updatedAt The last update timestamp to set.
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
