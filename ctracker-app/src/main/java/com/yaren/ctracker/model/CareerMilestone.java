/**
 * @file CareerMilestone.java
 * @brief Entity class representing a significant career milestone for a user.
 */
package com.yaren.ctracker.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @class CareerMilestone
 * @brief Represents an important career achievement or event for a user.
 * @details Milestones capture significant career events such as certifications,
 *          promotions, or completed projects.
 *          Valid type values are: {@code "certification"}, {@code "promotion"},
 *          and {@code "project"}.
 * @author yarennisaalkan
 */
public class CareerMilestone extends BaseEntity implements Serializable {

    /** Serialisation version identifier. */
    private static final long serialVersionUID = 1L;

    /** Foreign key referencing the owning {@link User}. */
    private Long userId;

    /** Short title describing the milestone. */
    private String title;

    /** Date on which the milestone occurred. */
    private LocalDate milestoneDate;

    /** Detailed description of the milestone. */
    private String description;

    /**
     * Category of the milestone.
     * Allowed values: {@code "certification"}, {@code "promotion"},
     * {@code "project"}.
     */
    private String type;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * @brief Default constructor.
     */
    public CareerMilestone() {
        super();
    }

    /**
     * @brief Parametrised constructor.
     * @param id            The entity identifier.
     * @param createdAt     The creation timestamp.
     * @param updatedAt     The last-update timestamp.
     * @param userId        The id of the owning user.
     * @param title         The milestone title.
     * @param milestoneDate The date the milestone occurred.
     * @param description   A detailed description.
     * @param type          The milestone type.
     */
    public CareerMilestone(Long id, LocalDateTime createdAt, LocalDateTime updatedAt,
                           Long userId, String title, LocalDate milestoneDate,
                           String description, String type) {
        super(id, createdAt, updatedAt);
        this.userId = userId;
        this.title = title;
        this.milestoneDate = milestoneDate;
        this.description = description;
        this.type = type;
    }

    // -----------------------------------------------------------------------
    // Abstract-method implementations
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the career milestone's unique identifier.
     * @return The id of this career milestone.
     */
    @Override
    public Long getId() {
        return id;
    }

    /**
     * @brief Sets the career milestone's unique identifier.
     * @param id The id to assign.
     */
    @Override
    public void setId(Long id) {
        this.id = id;
    }

    // -----------------------------------------------------------------------
    // Getters / Setters
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the id of the owning user.
     * @return The user id (foreign key).
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * @brief Sets the id of the owning user.
     * @param userId The user id to set.
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * @brief Returns the milestone title.
     * @return The title string.
     */
    public String getTitle() {
        return title;
    }

    /**
     * @brief Sets the milestone title.
     * @param title The title to set.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * @brief Returns the date of the milestone.
     * @return The {@link LocalDate} on which the milestone occurred.
     */
    public LocalDate getMilestoneDate() {
        return milestoneDate;
    }

    /**
     * @brief Sets the date of the milestone.
     * @param milestoneDate The milestone date to set.
     */
    public void setMilestoneDate(LocalDate milestoneDate) {
        this.milestoneDate = milestoneDate;
    }

    /**
     * @brief Returns the description of the milestone.
     * @return The description string.
     */
    public String getDescription() {
        return description;
    }

    /**
     * @brief Sets the description of the milestone.
     * @param description The description to set.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * @brief Returns the type of the milestone.
     * @return One of {@code "certification"}, {@code "promotion"}, or
     *         {@code "project"}.
     */
    public String getType() {
        return type;
    }

    /**
     * @brief Sets the type of the milestone.
     * @param type The type value to set; must be one of {@code "certification"},
     *             {@code "promotion"}, or {@code "project"}.
     * @throws IllegalArgumentException if the value is not a recognised type.
     */
    public void setType(String type) {
        if (type != null && !type.equals("certification")
                && !type.equals("promotion")
                && !type.equals("project")) {
            throw new IllegalArgumentException(
                    "Invalid type '" + type + "'. Must be 'certification', 'promotion', or 'project'.");
        }
        this.type = type;
    }

    // -----------------------------------------------------------------------
    // Object overrides
    // -----------------------------------------------------------------------

    /**
     * @brief Returns a human-readable representation of this career milestone.
     * @return A string with id, userId, title, milestoneDate, and type.
     */
    @Override
    public String toString() {
        return "CareerMilestone{" +
                "id=" + id +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", milestoneDate=" + milestoneDate +
                ", description='" + description + '\'' +
                ", type='" + type + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
