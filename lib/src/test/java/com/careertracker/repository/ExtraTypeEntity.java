package com.careertracker.repository;

import com.careertracker.model.BaseEntity;

/**
 * Test-only entity class that includes long, double, and boolean fields.
 *
 * <p>Used to exercise the type-dispatch branches in {@code SqliteRepository.setTypedValue()}
 * that are not reachable via the standard domain model classes.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class ExtraTypeEntity extends BaseEntity {

  /** Serial version UID. */
  private static final long serialVersionUID = 1L;

  /** A long-typed field. */
  private long longField;

  /** A double-typed field. */
  private double doubleField;

  /** A boolean-typed field. */
  private boolean boolField;

  /**
   * Default constructor required for reflection-based instantiation.
   */
  public ExtraTypeEntity() {
    super();
  }

  /**
   * Returns the long field value.
   *
   * @return longField
   */
  public long getLongField() {
    return longField;
  }

  /**
   * Sets the long field value.
   *
   * @param longField the long value
   */
  public void setLongField(long longField) {
    this.longField = longField;
  }

  /**
   * Returns the double field value.
   *
   * @return doubleField
   */
  public double getDoubleField() {
    return doubleField;
  }

  /**
   * Sets the double field value.
   *
   * @param doubleField the double value
   */
  public void setDoubleField(double doubleField) {
    this.doubleField = doubleField;
  }

  /**
   * Returns the boolean field value.
   *
   * @return boolField
   */
  public boolean isBoolField() {
    return boolField;
  }

  /**
   * Sets the boolean field value.
   *
   * @param boolField the boolean value
   */
  public void setBoolField(boolean boolField) {
    this.boolField = boolField;
  }

  /**
   * Returns string representation.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "ExtraTypeEntity{longField=" + longField
        + ", doubleField=" + doubleField
        + ", boolField=" + boolField + "}";
  }

  /**
   * Delegates equality check to BaseEntity.
   *
   * @param obj the object to compare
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
