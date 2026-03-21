/**
 * @file ApplicationStatus.java
 * @brief Represents the status of a job application.
 */
package com.careertracker.model;

/**
 * Represents the status of a job application.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public enum ApplicationStatus {

  /** Application submitted but awaiting response. */
  PENDING,

  /** An interview has been scheduled with the company. */
  INTERVIEW_SCHEDULED,

  /** Application was rejected by the company. */
  REJECTED,

  /** Application was accepted; job offer received. */
  ACCEPTED
}
