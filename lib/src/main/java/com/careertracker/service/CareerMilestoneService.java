/**
 * @file CareerMilestoneService.java
 * @brief Service for managing career milestone CRUD operations.
 */
package com.careertracker.service;

import com.careertracker.model.CareerMilestone;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for managing career milestone CRUD operations.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class CareerMilestoneService {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(CareerMilestoneService.class);

  /** Repository for CareerMilestone entities. */
  private final IRepository<CareerMilestone> repository;

  /**
   * Constructs a CareerMilestoneService.
   *
   * @param repository the IRepository implementation to use
   */
  public CareerMilestoneService(IRepository<CareerMilestone> repository) {
    this.repository = repository;
  }

  /**
   * Adds a new career milestone.
   *
   * @param milestone the career milestone to add
   * @return saved milestone with assigned id
   * @throws ServiceException if validation fails or storage error occurs
   */
  public CareerMilestone add(CareerMilestone milestone) throws ServiceException {
    if (milestone == null || milestone.getTitle() == null
        || milestone.getTitle().trim().isEmpty()) {
      throw new ServiceException("Milestone title is required.");
    }
    try {
      repository.save(milestone);
      LOGGER.info("Added career milestone: {}", milestone.getTitle());
      return milestone;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to add milestone: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all milestones for the given user.
   *
   * @param userId the user's id
   * @return filtered list of milestones
   * @throws ServiceException if storage error occurs
   */
  public List<CareerMilestone> findByUser(int userId) throws ServiceException {
    try {
      List<CareerMilestone> result = new ArrayList<>();
      for (CareerMilestone m : repository.findAll()) {
        if (m.getUserId() == userId) {
          result.add(m);
        }
      }
      return result;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to retrieve milestones: " + e.getMessage(), e);
    }
  }

  /**
   * Finds a milestone by id.
   *
   * @param id the milestone id
   * @return found milestone or null
   * @throws ServiceException if storage error occurs
   */
  public CareerMilestone findById(int id) throws ServiceException {
    try {
      return repository.findById(id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to find milestone: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing milestone.
   *
   * @param milestone the milestone with updated values
   * @throws ServiceException if not found or storage error occurs
   */
  public void update(CareerMilestone milestone) throws ServiceException {
    try {
      repository.update(milestone);
      LOGGER.info("Updated milestone id={}", milestone.getId());
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to update milestone: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes a milestone by id.
   *
   * @param id the milestone id to delete
   * @throws ServiceException if not found or storage error occurs
   */
  public void delete(int id) throws ServiceException {
    try {
      repository.delete(id);
      LOGGER.info("Deleted milestone id={}", id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to delete milestone: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all milestones across all users.
   *
   * @return list of all milestones
   * @throws ServiceException if storage error occurs
   */
  public List<CareerMilestone> findAll() throws ServiceException {
    try {
      return repository.findAll();
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to list milestones: " + e.getMessage(), e);
    }
  }
}
