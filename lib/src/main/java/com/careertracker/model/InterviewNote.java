/**
 * @file InterviewNote.java
 * @brief Represents interview preparation notes linked to a job application.
 */
package com.careertracker.model;


/**
 * Represents interview preparation notes linked to a job application.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class InterviewNote extends BaseEntity {

  /** Serial version UID for serialization compatibility. */
  private static final long serialVersionUID = 1L;

  /** Company for which the interview note was created. */
  private String company;

  /** Common interview questions noted by the user. */
  private String questions;

  /** Personal notes and answers recorded by the user. */
  private String notes;

  /** Id of the associated job application. */
  private int applicationId;

  /** Type of the interview (e.g., Technical, HR). */
  private String interviewType;

  /**
   * Default constructor.
   */
  public InterviewNote() {
    super();
  }

  /**
   * Convenience constructor.
   *
   * @param company       the company name
   * @param questions     interview questions
   * @param notes         personal notes
   * @param applicationId the related job application id
   * @param userId        the owning user's id
   */
  public InterviewNote(String company, String questions, String notes,
      int applicationId, int userId) {
    super();
    this.company = company;
    this.questions = questions;
    this.notes = notes;
    this.applicationId = applicationId;
    setUserId(userId);
  }

  /**
   * Returns the company name.
   *
   * @return company name
   */
  public String getCompany() {
    return company;
  }

  /**
   * Sets the company name.
   *
   * @param company the company name
   */
  public void setCompany(String company) {
    this.company = company;
  }

  /**
   * Returns the interview questions.
   *
   * @return questions
   */
  public String getQuestions() {
    return questions;
  }

  /**
   * Sets the interview questions.
   *
   * @param questions the interview questions
   */
  public void setQuestions(String questions) {
    this.questions = questions;
  }

  /**
   * Returns personal notes.
   *
   * @return notes
   */
  public String getNotes() {
    return notes;
  }

  /**
   * Sets personal notes.
   *
   * @param notes the personal notes
   */
  public void setNotes(String notes) {
    this.notes = notes;
  }

  /**
   * Returns the associated job application id.
   *
   * @return applicationId
   */
  public int getApplicationId() {
    return applicationId;
  }

  /**
   * Sets the associated job application id.
   *
   * @param applicationId the job application id
   */
  public void setApplicationId(int applicationId) {
    this.applicationId = applicationId;
  }

  /**
   * Returns the interview type.
   *
   * @return interviewType
   */
  public String getInterviewType() {
    return interviewType;
  }

  /**
   * Sets the interview type.
   *
   * @param interviewType the interview type
   */
  public void setInterviewType(String interviewType) {
    this.interviewType = interviewType;
  }

  /**
   * Returns string representation.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "InterviewNote{id=" + getId() 
        + ", company='" + company 
        + "', type='" + interviewType + "'}";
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
