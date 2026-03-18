/**
 * @file JobApplication.java
 * @brief Entity class representing a job application submitted by a user.
 */
package com.yaren.ctracker.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @class JobApplication
 * @brief Represents a job application made by a user.
 * @details Tracks the company, position, application date, current status,
 *          and any free-form notes the user wants to store about the application.
 *          Valid status values are: {@code "pending"}, {@code "rejected"},
 *          and {@code "interview_scheduled"}.
 * @author yarennisaalkan
 */
public class JobApplication extends BaseEntity implements Serializable {

    /** Serialisation version identifier. */
    private static final long serialVersionUID = 1L;

    /** Foreign key referencing the applying {@link User}. */
    private Long userId;

    /** Name of the company the user applied to. */
    private String company;

    /** Position / job title applied for. */
    private String position;

    /** Date the application was submitted. */
    private LocalDate applicationDate;

    /**
     * Current status of the application.
     * Allowed values: {@code "pending"}, {@code "rejected"},
     * {@code "interview_scheduled"}.
     */
    private String status;

    /** Free-form notes about the application. */
    private String notes;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * @brief Default constructor.
     */
    public JobApplication() {
        super();
    }

    /**
     * @brief Parametrised constructor.
     * @param id              The entity identifier.
     * @param createdAt       The creation timestamp.
     * @param updatedAt       The last-update timestamp.
     * @param userId          The id of the applying user.
     * @param company         The company name.
     * @param position        The position applied for.
     * @param applicationDate The date the application was submitted.
     * @param status          The current status of the application.
     * @param notes           Free-form notes about the application.
     */
    public JobApplication(Long id, LocalDateTime createdAt, LocalDateTime updatedAt,
                          Long userId, String company, String position,
                          LocalDate applicationDate, String status, String notes) {
        super(id, createdAt, updatedAt);
        this.userId = userId;
        this.company = company;
        this.position = position;
        this.applicationDate = applicationDate;
        this.status = status;
        this.notes = notes;
    }

    // -----------------------------------------------------------------------
    // Abstract-method implementations
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the job application's unique identifier.
     * @return The id of this job application.
     */
    @Override
    public Long getId() {
        return id;
    }

    /**
     * @brief Sets the job application's unique identifier.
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
     * @brief Returns the id of the applying user.
     * @return The user id (foreign key).
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * @brief Sets the id of the applying user.
     * @param userId The user id to set.
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * @brief Returns the company name.
     * @return The company name string.
     */
    public String getCompany() {
        return company;
    }

    /**
     * @brief Sets the company name.
     * @param company The company name to set.
     */
    public void setCompany(String company) {
        this.company = company;
    }

    /**
     * @brief Returns the position applied for.
     * @return The position string.
     */
    public String getPosition() {
        return position;
    }

    /**
     * @brief Sets the position applied for.
     * @param position The position to set.
     */
    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * @brief Returns the application date.
     * @return The {@link LocalDate} on which the application was submitted.
     */
    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    /**
     * @brief Sets the application date.
     * @param applicationDate The application date to set.
     */
    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    /**
     * @brief Returns the current status of the application.
     * @return One of {@code "pending"}, {@code "rejected"}, or
     *         {@code "interview_scheduled"}.
     */
    public String getStatus() {
        return status;
    }

    /**
     * @brief Sets the current status of the application.
     * @param status The status value to set; must be one of {@code "pending"},
     *               {@code "rejected"}, or {@code "interview_scheduled"}.
     * @throws IllegalArgumentException if the value is not a recognised status.
     */
    public void setStatus(String status) {
        if (status != null && !status.equals("pending")
                && !status.equals("rejected")
                && !status.equals("interview_scheduled")) {
            throw new IllegalArgumentException(
                    "Invalid status '" + status + "'. Must be 'pending', 'rejected', or 'interview_scheduled'.");
        }
        this.status = status;
    }

    /**
     * @brief Returns the notes about the application.
     * @return The notes string.
     */
    public String getNotes() {
        return notes;
    }

    /**
     * @brief Sets the notes about the application.
     * @param notes The notes to set.
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // -----------------------------------------------------------------------
    // Object overrides
    // -----------------------------------------------------------------------

    /**
     * @brief Returns a human-readable representation of this job application.
     * @return A string with id, userId, company, position, applicationDate, and status.
     */
    @Override
    public String toString() {
        return "JobApplication{" +
                "id=" + id +
                ", userId=" + userId +
                ", company='" + company + '\'' +
                ", position='" + position + '\'' +
                ", applicationDate=" + applicationDate +
                ", status='" + status + '\'' +
                ", notes='" + notes + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
