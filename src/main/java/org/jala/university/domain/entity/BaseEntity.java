package org.jala.university.domain.entity;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@MappedSuperclass
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /**
     * Sets the creation and update timestamps before the entity is persisted.
     * Subclasses can override this method to add custom logic before creation.
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Sets the update timestamp before the entity is updated.
     * Subclasses can override this method to add custom logic before an update.
     */
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Gets the unique identifier of the entity.
     * Subclasses can override this method to provide custom ID retrieval logic.
     * @return The unique identifier.
     */
    public UUID getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the entity.
     * Subclasses can override this method to add custom logic before setting the ID.
     * @param id The unique identifier.
     */
    public void setId(final UUID id) {
        this.id = id;
    }

    /**
     * Gets the creation timestamp of the entity.
     * Subclasses can override this method to provide custom logic for retrieving the creation timestamp.
     * @return The creation timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp of the entity.
     * Subclasses can override this method to add custom logic before setting the creation timestamp.
     * @param createdAt The creation timestamp.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Gets the last update timestamp of the entity.
     * Subclasses can override this method to provide custom logic for retrieving the update timestamp.
     * @return The last update timestamp.
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last update timestamp of the entity.
     * Subclasses can override this method to add custom logic before setting the update timestamp.
     * @param updatedAt The last update timestamp.
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
