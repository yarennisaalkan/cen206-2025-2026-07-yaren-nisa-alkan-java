/**
 * @file CareerMilestone.java
 * @brief Represents a career milestone such as a promotion, certification, or completed project.
 */
package com.careertracker.model;

import java.time.LocalDate;

/**
 * Represents a career milestone such as a promotion, certification, or completed project.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class CareerMilestone extends BaseEntity {

  /** Serial version UID for serialization compatibility. */
  private static final long serialVersionUID = 1L;

  /** Short title describing the milestone. */
  private String title;

  /** Date the milestone was achieved. */
  private LocalDate milestoneDate;

  /** Detailed description of the milestone. */
  private String description;

  /**
   * Default constructor.
   */
  public CareerMilestone() {
    super();
  }

  /**
   * Convenience constructor.
   *
   * @param title         the milestone title
   * @param milestoneDate the achievement date
   * @param description   the description
   * @param userId        the owning user's id
   */
  public CareerMilestone(String title, LocalDate milestoneDate,
      String description, int userId) {
    super();
    this.title = title;
    this.milestoneDate = milestoneDate;
    this.description = description;
    setUserId(userId);
  }

  /**
   * Returns the milestone title.
   *
   * @return title
   */
  public String getTitle() {
    return title;
  }

  /**
   * Sets the milestone title.
   *
   * @param title the milestone title
   */
  public void setTitle(String title) {
    this.title = title;
  }

  /**
   * Returns the achievement date.
   *
   * @return milestoneDate
   */
  public LocalDate getMilestoneDate() {
    return milestoneDate;
  }

  /**
   * Sets the achievement date.
   *
   * @param milestoneDate the achievement date
   */
  public void setMilestoneDate(LocalDate milestoneDate) {
    this.milestoneDate = milestoneDate;
  }

  /**
   * Returns the description.
   *
   * @return description
   */
  public String getDescription() {
    return description;
  }

  /**
   * Sets the description.
   *
   * @param description the description
   */
  public void setDescription(String description) {
    this.description = description;
  }

  /**
   * Returns string representation.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "CareerMilestone{id=" + getId() + ", title='" + title
        + "', date=" + milestoneDate + "}";
  }

  /**
   * Checks equality based on id.
   *
   * @param obj the object to compare
   * @return true if same id
   */
  @Override
  public boolean equals(Object obj) {
    return super.equals(obj);
  }

  /**
   * Returns hash code based on id.
   *
   * @return hash code
   */
  @Override
  public int hashCode() {
    return super.hashCode();
  }
}
