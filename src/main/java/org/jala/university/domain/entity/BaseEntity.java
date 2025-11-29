package org.jala.university.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Base class for all entities, providing common fields like ID, creation timestamp,
 * and update timestamp. This class is mapped as a superclass, meaning its fields
 * will be inherited by subclasses and mapped to their respective tables.
 */
@MappedSuperclass
public abstract class BaseEntity extends org.jala.university.commons.domain.entity.BaseEntity {

    /**
     * The unique identifier for the entity.
     */
    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    /**
     * The timestamp when the entity was created.
     * This field is automatically set upon persistence and cannot be updated.
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * The timestamp when the entity was last updated.
     * This field is automatically updated before each update operation.
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Generates a new UUID for the ID and sets the creation timestamp before the
     * entity is persisted.
     */
    @PrePersist
    protected void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Sets the update timestamp before the entity is updated.
     */
    @PreUpdate
    protected void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Returns the unique identifier of the entity.
     *
     * @return The entity's ID.
     */
    // Removed @Override
    public UUID getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the entity.
     * This method is typically used by JPA and should not be called directly.
     *
     * @param id The new ID for the entity.
     */
    public void setId(final UUID id) {
        this.id = id;
    }

    /**
     * Returns the creation timestamp of the entity.
     *
     * @return The creation timestamp.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp of the entity.
     * This method is typically managed by JPA's @PrePersist lifecycle callback.
     *
     * @param createdAt The creation timestamp.
     */
    public void setCreatedAt(final LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns the last update timestamp of the entity.
     *
     * @return The last update timestamp.
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the last update timestamp of the entity.
     * This method is typically managed by JPA's @PreUpdate lifecycle callback.
     *
     * @param updatedAt The last update timestamp.
     */
    public void setUpdatedAt(final LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Compares this entity to the specified object. The result is true if and only if
     * the argument is not null and is an Entity object that has the same ID value as
     * this object.
     *
     * @param o The object to compare this Entity against.
     * @return true if the given object represents an Entity equivalent to this entity,
     *         false otherwise.
     */
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        BaseEntity that = (BaseEntity) o;
        return id != null && Objects.equals(id, that.id);
    }

    /**
     * Returns a hash code value for the entity.
     * The hash code is based on the entity's ID.
     *
     * @return A hash code value for this object.
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a string representation of the entity.
     *
     * @return A string representation of the object.
     */
    @Override
    public String toString() {
        return "BaseEntity{"
                + "id=" + id
                + ", createdAt=" + createdAt
                + ", updatedAt=" + updatedAt
                + '}';
    }
}
