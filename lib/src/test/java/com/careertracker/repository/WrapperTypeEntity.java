package com.careertracker.repository;

import com.careertracker.model.BaseEntity;
import java.time.LocalDateTime;

/**
 * Test-only entity with Java wrapper types and LocalDateTime field.
 *
 * <p>Covers the {@code Integer.class}, {@code Long.class}, {@code Double.class},
 * and {@code Boolean.class} branches in {@code setTypedValue()}, and the
 * {@code LocalDateTime.class} branch if not already covered by BaseEntity fields.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class WrapperTypeEntity extends BaseEntity {

  /** Serial version UID. */
  private static final long serialVersionUID = 1L;

  /** Integer wrapper field (not int primitive). */
  private Integer intWrap;

  /** Long wrapper field (not long primitive). */
  private Long longWrap;

  /** Double wrapper field (not double primitive). */
  private Double doubleWrap;

  /** Boolean wrapper field (not boolean primitive). */
  private Boolean boolWrap;

  /** LocalDateTime field (covered through BaseEntity but added explicitly). */
  private LocalDateTime localDateTimeField;

  /**
   * Default no-arg constructor required for reflection-based instantiation.
   */
  public WrapperTypeEntity() {
    super();
  }

  /**
   * Returns intWrap.
   *
   * @return intWrap
   */
  public Integer getIntWrap() {
    return intWrap;
  }

  /**
   * Sets intWrap.
   *
   * @param intWrap integer wrapper value
   */
  public void setIntWrap(Integer intWrap) {
    this.intWrap = intWrap;
  }

  /**
   * Returns longWrap.
   *
   * @return longWrap
   */
  public Long getLongWrap() {
    return longWrap;
  }

  /**
   * Sets longWrap.
   *
   * @param longWrap long wrapper value
   */
  public void setLongWrap(Long longWrap) {
    this.longWrap = longWrap;
  }

  /**
   * Returns doubleWrap.
   *
   * @return doubleWrap
   */
  public Double getDoubleWrap() {
    return doubleWrap;
  }

  /**
   * Sets doubleWrap.
   *
   * @param doubleWrap double wrapper value
   */
  public void setDoubleWrap(Double doubleWrap) {
    this.doubleWrap = doubleWrap;
  }

  /**
   * Returns boolWrap.
   *
   * @return boolWrap
   */
  public Boolean getBoolWrap() {
    return boolWrap;
  }

  /**
   * Sets boolWrap.
   *
   * @param boolWrap boolean wrapper value
   */
  public void setBoolWrap(Boolean boolWrap) {
    this.boolWrap = boolWrap;
  }

  /**
   * Returns localDateTimeField.
   *
   * @return localDateTimeField
   */
  public LocalDateTime getLocalDateTimeField() {
    return localDateTimeField;
  }

  /**
   * Sets localDateTimeField.
   *
   * @param localDateTimeField LocalDateTime value
   */
  public void setLocalDateTimeField(LocalDateTime localDateTimeField) {
    this.localDateTimeField = localDateTimeField;
  }

  /**
   * Returns string representation.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "WrapperTypeEntity{"
        + "intWrap=" + intWrap
        + ", longWrap=" + longWrap
        + ", doubleWrap=" + doubleWrap
        + ", boolWrap=" + boolWrap
        + ", localDateTimeField=" + localDateTimeField
        + '}';
  }

  /**
   * Delegates equality to BaseEntity.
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
