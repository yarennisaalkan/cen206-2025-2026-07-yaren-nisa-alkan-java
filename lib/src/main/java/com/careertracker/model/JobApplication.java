/**
 * @file JobApplication.java
 * @brief Represents a job application submitted by the user.
 */
package com.careertracker.model;

import java.time.LocalDate;

/**
 * Represents a job application submitted by the user.
 *
 * @author Yaren Nisa ALKAN, Sudenaz ORHAN
 * @version 1.0.0
 */
public class JobApplication extends BaseEntity {

  /** Serial version UID for serialization compatibility. */
  private static final long serialVersionUID = 1L;

  /** Name of the company applied to. */
  private String companyName;

  /** Job position title. */
  private String position;

  /** Date the application was submitted. */
  private LocalDate applicationDate;

  /** Current status of the application. */
  private ApplicationStatus status;

  /** Platform where the application was submitted (e.g., LinkedIn, Indeed). */
  private String applicationPlatform;

  /**
   * Default constructor with PENDING status.
   */
  public JobApplication() {
    super();
    this.status = ApplicationStatus.PENDING;
  }

  /**
   * Convenience constructor.
   *
   * @param companyName     the company name
   * @param position        the job position
   * @param applicationDate the date applied
   * @param userId          the owning user's id
   */
  public JobApplication(String companyName, String position,
      LocalDate applicationDate, int userId) {
    super();
    this.companyName = companyName;
    this.position = position;
    this.applicationDate = applicationDate;
    this.status = ApplicationStatus.PENDING;
    setUserId(userId);
  }

  /**
   * Returns the company name.
   *
   * @return company name
   */
  public String getCompanyName() {
    return companyName;
  }

  /**
   * Sets the company name.
   *
   * @param companyName the company name
   * @throws IllegalArgumentException if companyName is null or empty
   */
  public void setCompanyName(String companyName) {
    if (companyName == null || companyName.trim().isEmpty()) {
      throw new IllegalArgumentException("Company name cannot be null or empty");
    }
    this.companyName = companyName;
  }

  /**
   * Returns the job position.
   *
   * @return position
   */
  public String getPosition() {
    return position;
  }

  /**
   * Sets the job position.
   *
   * @param position the job position
   */
  public void setPosition(String position) {
    this.position = position;
  }

  /**
   * Returns the application date.
   *
   * @return application date
   */
  public LocalDate getApplicationDate() {
    return applicationDate;
  }

  /**
   * Sets the application date.
   *
   * @param applicationDate the date applied
   */
  public void setApplicationDate(LocalDate applicationDate) {
    this.applicationDate = applicationDate;
  }

  /**
   * Returns the current application status.
   *
   * @return status
   */
  public ApplicationStatus getStatus() {
    return status;
  }

  /**
   * Sets the application status.
   *
   * @param status the new status
   * @throws IllegalArgumentException if status is null
   */
  public void setStatus(ApplicationStatus status) {
    if (status == null) {
      throw new IllegalArgumentException("Status cannot be null");
    }
    this.status = status;
  }

  /**
   * Returns the application platform.
   *
   * @return applicationPlatform
   */
  public String getApplicationPlatform() {
    return applicationPlatform;
  }

  /**
   * Sets the application platform.
   *
   * @param applicationPlatform the platform
   */
  public void setApplicationPlatform(String applicationPlatform) {
    this.applicationPlatform = applicationPlatform;
  }

  /**
   * Returns string representation of this job application.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "JobApplication{id=" + getId()
        + ", company='" + companyName
        + "', position='" + position
        + "', status=" + status
        + ", platform='" + applicationPlatform + "'}";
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
