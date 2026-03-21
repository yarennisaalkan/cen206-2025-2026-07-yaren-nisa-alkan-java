package com.careertracker.repository;

import com.careertracker.model.BaseEntity;

/**
 * Test-only entity whose no-arg constructor always throws.
 *
 * <p>Used to exercise the {@code catch (ReflectiveOperationException)} block in
 * {@code SqliteRepository.deserializeFromText()} and
 * {@code MySqlRepository.deserializeFromText()}: when {@code newInstance()} wraps
 * the constructor exception in {@link java.lang.reflect.InvocationTargetException}
 * (a {@link ReflectiveOperationException}), the catch block re-throws a
 * {@link RepositoryException}.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class BadConstructorEntity extends BaseEntity {

  /** Serial version UID. */
  private static final long serialVersionUID = 1L;

  /** A simple String field so serialization produces valid key=value text. */
  private String label;

  /**
   * Default constructor that always throws to trigger InvocationTargetException.
   *
   * @throws UnsupportedOperationException always
   */
  public BadConstructorEntity() {
    throw new UnsupportedOperationException("intentional constructor failure");
  }

  /**
   * Returns label.
   *
   * @return label
   */
  public String getLabel() {
    return label;
  }

  /**
   * Sets label.
   *
   * @param label string value
   */
  public void setLabel(String label) {
    this.label = label;
  }

  /**
   * Delegates equality to BaseEntity.
   *
   * @param obj object to compare
   * @return true if same id
   */
  @Override
  public boolean equals(Object obj) {
    return super.equals(obj);
  }

  /**
   * Delegates hash code to BaseEntity.
   *
   * @return hash code
   */
  @Override
  public int hashCode() {
    return super.hashCode();
  }
}
