/**
 * @file BaseEntity.java
 * @brief Abstract base entity for all domain objects.
 */
package com.careertracker.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Abstract base entity for all domain objects.
 *
 * <p>Provides common fields: id, createdAt, updatedAt, userId.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public abstract class BaseEntity implements Serializable {

  /** Serial version UID for serialization compatibility. */
  private static final long serialVersionUID = 1L;

  /** Unique identifier. */
  private int id;

  /** Timestamp when entity was created. */
  private LocalDateTime createdAt;

  /** Timestamp when entity was last updated. */
  private LocalDateTime updatedAt;

  /** Owning user identifier. */
  private int userId;

  /**
   * Default constructor. Sets createdAt and updatedAt to now.
   */
  protected BaseEntity() {
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  /**
   * Returns the unique identifier.
   *
   * @return entity id
   */
  public int getId() {
    return id;
  }

  /**
   * Sets the unique identifier.
   *
   * @param id entity id
   */
  public void setId(int id) {
    this.id = id;
  }

  /**
   * Returns the creation timestamp.
   *
   * @return creation time
   */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /**
   * Sets the creation timestamp.
   *
   * @param createdAt creation time
   */
  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  /**
   * Returns the last-updated timestamp.
   *
   * @return update time
   */
  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  /**
   * Sets the last-updated timestamp.
   *
   * @param updatedAt update time
   */
  public void setUpdatedAt(LocalDateTime updatedAt) {
    this.updatedAt = updatedAt;
  }

  /**
   * Returns the owning user id.
   *
   * @return user id
   */
  public int getUserId() {
    return userId;
  }

  /**
   * Sets the owning user id.
   *
   * @param userId user id
   */
  public void setUserId(int userId) {
    this.userId = userId;
  }

  /**
   * Returns a string representation including id and userId.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "BaseEntity{id=" + id + ", userId=" + userId + "}";
  }

  /**
   * Checks equality based on id.
   *
   * @param obj the object to compare
   * @return true if same id
   */
  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null || getClass() != obj.getClass()) {
      return false;
    }
    BaseEntity other = (BaseEntity) obj;
    return this.id == other.id;
  }

  /**
   * Returns hash code based on id.
   *
   * @return hash code
   */
  @Override
  public int hashCode() {
    return Integer.hashCode(id);
  }
}
