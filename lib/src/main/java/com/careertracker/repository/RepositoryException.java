/**
 * @file RepositoryException.java
 * @brief Checked exception thrown by repository operations.
 */
package com.careertracker.repository;

/**
 * Checked exception thrown by repository operations.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class RepositoryException extends Exception {

  /** Serial version UID. */
  private static final long serialVersionUID = 1L;

  /**
   * Constructs a RepositoryException with a message.
   *
   * @param message descriptive error message
   */
  public RepositoryException(String message) {
    super(message);
  }

  /**
   * Constructs a RepositoryException with a message and cause.
   *
   * @param message descriptive error message
   * @param cause   the underlying exception
   */
  public RepositoryException(String message, Throwable cause) {
    super(message, cause);
  }
}
