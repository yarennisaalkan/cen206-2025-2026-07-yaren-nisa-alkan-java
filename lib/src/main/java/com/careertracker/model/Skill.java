/**
 * @file Skill.java
 * @brief Represents a professional skill tracked by the user.
 */
package com.careertracker.model;


/**
 * Represents a professional skill tracked by the user.
 *
 * @author Yaren Nisa ALKAN, Dilruba TAN
 * @version 1.0.0
 */
public class Skill extends BaseEntity {

  /** Serial version UID for serialization compatibility. */
  private static final long serialVersionUID = 1L;

  /** Name of the skill (e.g., "Java", "Machine Learning"). */
  private String name;

  /** Current proficiency level. */
  private SkillLevel level;

  /** Goal description for improving this skill. */
  private String goal;

  /**
   * Default constructor.
   */
  public Skill() {
    super();
    this.level = SkillLevel.BEGINNER;
  }

  /**
   * Convenience constructor.
   *
   * @param name   the skill name
   * @param level  the current level
   * @param goal   the improvement goal
   * @param userId the owning user's id
   */
  public Skill(String name, SkillLevel level, String goal, int userId) {
    super();
    this.name = name;
    this.level = level;
    this.goal = goal;
    setUserId(userId);
  }

  /**
   * Returns the skill name.
   *
   * @return name
   */
  public String getName() {
    return name;
  }

  /**
   * Sets the skill name.
   *
   * @param name the skill name
   */
  public void setName(String name) {
    this.name = name;
  }

  /**
   * Returns the proficiency level.
   *
   * @return level
   */
  public SkillLevel getLevel() {
    return level;
  }

  /**
   * Sets the proficiency level.
   *
   * @param level the new level
   */
  public void setLevel(SkillLevel level) {
    this.level = level;
  }

  /**
   * Returns the improvement goal.
   *
   * @return goal
   */
  public String getGoal() {
    return goal;
  }

  /**
   * Sets the improvement goal.
   *
   * @param goal the improvement goal
   */
  public void setGoal(String goal) {
    this.goal = goal;
  }

  /**
   * Returns string representation.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "Skill{id=" + getId() + ", name='" + name + "', level=" + level + "}";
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
