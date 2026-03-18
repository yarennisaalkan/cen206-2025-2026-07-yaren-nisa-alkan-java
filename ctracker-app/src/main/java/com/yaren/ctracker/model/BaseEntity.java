/**
 * @file BaseEntity.java
 * @brief Abstract base class for all entity classes in the Personal Career Tracker.
 * @details Provides common fields and behaviour (id, createdAt, updatedAt) shared
 *          by every entity.  All concrete entity classes must extend this class.
 */
package com.yaren.ctracker.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @class BaseEntity
 * @brief Abstract parent entity providing common persistence fields.
 * @details Every entity stored in the system inherits <code>id</code>,
 *          <code>createdAt</code>, and <code>updatedAt</code> from this class.
 *          Sub-classes are required to implement {@link #getId()} and
 *          {@link #setId(Long)} so that the concrete type is always used.
 * @author yarennisaalkan
 */
public abstract class BaseEntity implements Serializable {

    /** Serialisation version identifier. */
    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier of the entity.
     */
    protected Long id;

    /**
     * Timestamp when the entity was first created.
     */
    protected LocalDateTime createdAt;

    /**
     * Timestamp when the entity was last updated.
     */
    protected LocalDateTime updatedAt;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * @brief Default constructor – sets both timestamps to the current time.
     */
    public BaseEntity() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * @brief Parametrised constructor.
     * @param id        The entity identifier.
     * @param createdAt The creation timestamp.
     * @param updatedAt The last-update timestamp.
     */
    public BaseEntity(Long id, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // -----------------------------------------------------------------------
    // Abstract methods
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the entity identifier.
     * @return The unique id of this entity.
     */
    public abstract Long getId();

    /**
     * @brief Sets the entity identifier.
     * @param id The new unique id for this entity.
     */
    public abstract void setId(Long id);

    // -----------------------------------------------------------------------
    // Getters / Setters for common fields
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the creation timestamp.
     * @return The {@link LocalDateTime} when this entity was created.
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * @brief Sets the creation timestamp.
     * @param createdAt The creation timestamp to set.
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * @brief Returns the last-update timestamp.
     * @return The {@link LocalDateTime} when this entity was last updated.
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * @brief Sets the last-update timestamp.
     * @param updatedAt The last-update timestamp to set.
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
