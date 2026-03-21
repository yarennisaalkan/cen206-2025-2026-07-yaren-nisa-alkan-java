/**
 * @file JobApplicationService.java
 * @brief Service for managing job application CRUD operations.
 */
package com.careertracker.service;

import com.careertracker.model.ApplicationStatus;
import com.careertracker.model.JobApplication;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for managing job application CRUD operations.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class JobApplicationService {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(JobApplicationService.class);

  /** Repository for JobApplication entities. */
  private final IRepository<JobApplication> repository;

  /**
   * Constructs a JobApplicationService.
   *
   * @param repository the IRepository implementation to use
   */
  public JobApplicationService(IRepository<JobApplication> repository) {
    this.repository = repository;
  }

  /**
   * Adds a new job application.
   *
   * @param application the job application to add
   * @return saved application (with assigned id)
   * @throws ServiceException if validation fails or storage error occurs
   */
  public JobApplication add(JobApplication application) throws ServiceException {
    if (application == null || application.getCompanyName() == null
        || application.getCompanyName().trim().isEmpty()) {
      throw new ServiceException("Company name is required.");
    }
    try {
      repository.save(application);
      LOGGER.info("Added job application for: {}", application.getCompanyName());
      return application;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to add job application: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all job applications for the given user.
   *
   * @param userId the user's id
   * @return list of job applications belonging to that user
   * @throws ServiceException if storage error occurs
   */
  public List<JobApplication> findByUser(int userId) throws ServiceException {
    try {
      List<JobApplication> result = new ArrayList<>();
      for (JobApplication ja : repository.findAll()) {
        if (ja.getUserId() == userId) {
          result.add(ja);
        }
      }
      return result;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to retrieve job applications: " + e.getMessage(), e);
    }
  }

  /**
   * Finds a single job application by id.
   *
   * @param id the application id
   * @return the found application or null
   * @throws ServiceException if storage error occurs
   */
  public JobApplication findById(int id) throws ServiceException {
    try {
      return repository.findById(id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to find job application: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing job application.
   *
   * @param application the application with updated values
   * @throws ServiceException if not found or storage error occurs
   */
  public void update(JobApplication application) throws ServiceException {
    try {
      repository.update(application);
      LOGGER.info("Updated job application id={}", application.getId());
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to update job application: " + e.getMessage(), e);
    }
  }

  /**
   * Updates the status of a job application.
   *
   * @param id     the application id
   * @param status the new status
   * @throws ServiceException if not found or storage error occurs
   */
  public void updateStatus(int id, ApplicationStatus status) throws ServiceException {
    JobApplication app = findById(id);
    if (app == null) {
      throw new ServiceException("Job application not found: id=" + id);
    }
    app.setStatus(status);
    update(app);
  }

  /**
   * Deletes a job application by id.
   *
   * @param id the application id to delete
   * @throws ServiceException if not found or storage error occurs
   */
  public void delete(int id) throws ServiceException {
    try {
      repository.delete(id);
      LOGGER.info("Deleted job application id={}", id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to delete job application: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all job applications (all users).
   *
   * @return list of all applications
   * @throws ServiceException if storage error occurs
   */
  public List<JobApplication> findAll() throws ServiceException {
    try {
      return repository.findAll();
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to list applications: " + e.getMessage(), e);
    }
  }
}
