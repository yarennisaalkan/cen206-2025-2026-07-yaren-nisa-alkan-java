/**
 * @file InterviewNote.java
 * @brief Entity class representing a note recorded during or after an interview.
 */
package com.yaren.ctracker.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @class InterviewNote
 * @brief Represents an interview note linked to a job application.
 * @details Each note captures a single interview question, the user's answer,
 *          and the perceived difficulty of the question.
 *          Valid difficulty values are: {@code "easy"}, {@code "medium"},
 *          and {@code "hard"}.
 * @author yarennisaalkan
 */
public class InterviewNote extends BaseEntity implements Serializable {

    /** Serialisation version identifier. */
    private static final long serialVersionUID = 1L;

    /** Foreign key referencing the associated {@link JobApplication}. */
    private Long jobApplicationId;

    /** The interview question that was asked. */
    private String question;

    /** The user's answer to the interview question. */
    private String answer;

    /**
     * The perceived difficulty of the question.
     * Allowed values: {@code "easy"}, {@code "medium"}, {@code "hard"}.
     */
    private String difficulty;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * @brief Default constructor.
     */
    public InterviewNote() {
        super();
    }

    /**
     * @brief Parametrised constructor.
     * @param id               The entity identifier.
     * @param createdAt        The creation timestamp.
     * @param updatedAt        The last-update timestamp.
     * @param jobApplicationId The id of the related job application.
     * @param question         The interview question.
     * @param answer           The user's answer.
     * @param difficulty       The difficulty level of the question.
     */
    public InterviewNote(Long id, LocalDateTime createdAt, LocalDateTime updatedAt,
                         Long jobApplicationId, String question, String answer,
                         String difficulty) {
        super(id, createdAt, updatedAt);
        this.jobApplicationId = jobApplicationId;
        this.question = question;
        this.answer = answer;
        this.difficulty = difficulty;
    }

    // -----------------------------------------------------------------------
    // Abstract-method implementations
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the interview note's unique identifier.
     * @return The id of this interview note.
     */
    @Override
    public Long getId() {
        return id;
    }

    /**
     * @brief Sets the interview note's unique identifier.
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
     * @brief Returns the id of the associated job application.
     * @return The job application id (foreign key).
     */
    public Long getJobApplicationId() {
        return jobApplicationId;
    }

    /**
     * @brief Sets the id of the associated job application.
     * @param jobApplicationId The job application id to set.
     */
    public void setJobApplicationId(Long jobApplicationId) {
        this.jobApplicationId = jobApplicationId;
    }

    /**
     * @brief Returns the interview question.
     * @return The question string.
     */
    public String getQuestion() {
        return question;
    }

    /**
     * @brief Sets the interview question.
     * @param question The question to set.
     */
    public void setQuestion(String question) {
        this.question = question;
    }

    /**
     * @brief Returns the user's answer.
     * @return The answer string.
     */
    public String getAnswer() {
        return answer;
    }

    /**
     * @brief Sets the user's answer.
     * @param answer The answer to set.
     */
    public void setAnswer(String answer) {
        this.answer = answer;
    }

    /**
     * @brief Returns the difficulty level of the question.
     * @return One of {@code "easy"}, {@code "medium"}, or {@code "hard"}.
     */
    public String getDifficulty() {
        return difficulty;
    }

    /**
     * @brief Sets the difficulty level of the question.
     * @param difficulty The difficulty value to set; must be one of
     *                   {@code "easy"}, {@code "medium"}, or {@code "hard"}.
     * @throws IllegalArgumentException if the value is not a recognised difficulty.
     */
    public void setDifficulty(String difficulty) {
        if (difficulty != null && !difficulty.equals("easy")
                && !difficulty.equals("medium")
                && !difficulty.equals("hard")) {
            throw new IllegalArgumentException(
                    "Invalid difficulty '" + difficulty + "'. Must be 'easy', 'medium', or 'hard'.");
        }
        this.difficulty = difficulty;
    }

    // -----------------------------------------------------------------------
    // Object overrides
    // -----------------------------------------------------------------------

    /**
     * @brief Returns a human-readable representation of this interview note.
     * @return A string with id, jobApplicationId, question, difficulty, and createdAt.
     */
    @Override
    public String toString() {
        return "InterviewNote{" +
                "id=" + id +
                ", jobApplicationId=" + jobApplicationId +
                ", question='" + question + '\'' +
                ", answer='" + answer + '\'' +
                ", difficulty='" + difficulty + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
