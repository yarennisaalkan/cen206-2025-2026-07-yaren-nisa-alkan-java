/**
 * @file ServiceException.java
 * @brief Checked exception thrown by service layer operations.
 */
package com.careertracker.service;

/**
 * Checked exception thrown by service layer operations.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class ServiceException extends Exception {

  /** Serial version UID. */
  private static final long serialVersionUID = 1L;

  /**
   * Constructs a ServiceException with a message.
   *
   * @param message descriptive error message
   */
  public ServiceException(String message) {
    super(message);
  }

  /**
   * Constructs a ServiceException with a message and cause.
   *
   * @param message descriptive error message
   * @param cause   the underlying exception
   */
  public ServiceException(String message, Throwable cause) {
    super(message, cause);
  }
}
