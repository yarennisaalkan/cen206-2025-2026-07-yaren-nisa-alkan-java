/**
 * @file Skill.java
 * @brief Entity class representing a skill owned by a user.
 */
package com.yaren.ctracker.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @class Skill
 * @brief Represents a professional skill associated with a user.
 * @details Stores the skill name, proficiency level (1–5 scale), and the
 *          number of years of experience the user has with that skill.
 * @author yarennisaalkan
 */
public class Skill extends BaseEntity implements Serializable {

    /** Serialisation version identifier. */
    private static final long serialVersionUID = 1L;

    /** Foreign key referencing the owning {@link User}. */
    private Long userId;

    /** Name of the skill (e.g. "Java", "Python"). */
    private String skillName;

    /** Proficiency level on a 1–5 scale (1 = beginner, 5 = expert). */
    private int proficiency;

    /** Number of years the user has been using this skill. */
    private int yearsOfExperience;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * @brief Default constructor.
     */
    public Skill() {
        super();
    }

    /**
     * @brief Parametrised constructor.
     * @param id                The entity identifier.
     * @param createdAt         The creation timestamp.
     * @param updatedAt         The last-update timestamp.
     * @param userId            The id of the owning user.
     * @param skillName         The name of the skill.
     * @param proficiency       The proficiency level (1–5).
     * @param yearsOfExperience The number of years of experience.
     */
    public Skill(Long id, LocalDateTime createdAt, LocalDateTime updatedAt,
                 Long userId, String skillName, int proficiency, int yearsOfExperience) {
        super(id, createdAt, updatedAt);
        this.userId = userId;
        this.skillName = skillName;
        this.proficiency = proficiency;
        this.yearsOfExperience = yearsOfExperience;
    }

    // -----------------------------------------------------------------------
    // Abstract-method implementations
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the skill's unique identifier.
     * @return The id of this skill.
     */
    @Override
    public Long getId() {
        return id;
    }

    /**
     * @brief Sets the skill's unique identifier.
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
     * @brief Returns the skill name.
     * @return The skill name string.
     */
    public String getSkillName() {
        return skillName;
    }

    /**
     * @brief Sets the skill name.
     * @param skillName The skill name to set.
     */
    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    /**
     * @brief Returns the proficiency level.
     * @return An integer between 1 (beginner) and 5 (expert).
     */
    public int getProficiency() {
        return proficiency;
    }

    /**
     * @brief Sets the proficiency level.
     * @param proficiency The proficiency level to set (1–5).
     * @throws IllegalArgumentException if the value is outside the 1–5 range.
     */
    public void setProficiency(int proficiency) {
        if (proficiency < 1 || proficiency > 5) {
            throw new IllegalArgumentException("Proficiency must be between 1 and 5, got: " + proficiency);
        }
        this.proficiency = proficiency;
    }

    /**
     * @brief Returns the number of years of experience.
     * @return The years of experience.
     */
    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    /**
     * @brief Sets the number of years of experience.
     * @param yearsOfExperience The years of experience to set.
     */
    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    // -----------------------------------------------------------------------
    // Object overrides
    // -----------------------------------------------------------------------

    /**
     * @brief Returns a human-readable representation of this skill.
     * @return A string with id, userId, skillName, proficiency, and yearsOfExperience.
     */
    @Override
    public String toString() {
        return "Skill{" +
                "id=" + id +
                ", userId=" + userId +
                ", skillName='" + skillName + '\'' +
                ", proficiency=" + proficiency +
                ", yearsOfExperience=" + yearsOfExperience +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
