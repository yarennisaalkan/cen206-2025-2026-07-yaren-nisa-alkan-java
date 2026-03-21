/**
 * @file SkillService.java
 * @brief Service for managing skill development CRUD operations.
 */
package com.careertracker.service;

import com.careertracker.model.Skill;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for managing skill development CRUD operations.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class SkillService {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(SkillService.class);

  /** Repository for Skill entities. */
  private final IRepository<Skill> repository;

  /**
   * Constructs a SkillService.
   *
   * @param repository the IRepository implementation to use
   */
  public SkillService(IRepository<Skill> repository) {
    this.repository = repository;
  }

  /**
   * Adds a new skill.
   *
   * @param skill the skill to add
   * @return saved skill with assigned id
   * @throws ServiceException if validation fails or storage error occurs
   */
  public Skill add(Skill skill) throws ServiceException {
    if (skill == null || skill.getName() == null || skill.getName().trim().isEmpty()) {
      throw new ServiceException("Skill name is required.");
    }
    try {
      repository.save(skill);
      LOGGER.info("Added skill: {}", skill.getName());
      return skill;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to add skill: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all skills for the given user.
   *
   * @param userId the user's id
   * @return filtered list of skills
   * @throws ServiceException if storage error occurs
   */
  public List<Skill> findByUser(int userId) throws ServiceException {
    try {
      List<Skill> result = new ArrayList<>();
      for (Skill s : repository.findAll()) {
        if (s.getUserId() == userId) {
          result.add(s);
        }
      }
      return result;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to retrieve skills: " + e.getMessage(), e);
    }
  }

  /**
   * Finds a skill by id.
   *
   * @param id the skill id
   * @return found skill or null
   * @throws ServiceException if storage error occurs
   */
  public Skill findById(int id) throws ServiceException {
    try {
      return repository.findById(id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to find skill: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing skill.
   *
   * @param skill the skill with updated values
   * @throws ServiceException if not found or storage error occurs
   */
  public void update(Skill skill) throws ServiceException {
    try {
      repository.update(skill);
      LOGGER.info("Updated skill id={}", skill.getId());
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to update skill: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes a skill by id.
   *
   * @param id the skill id to delete
   * @throws ServiceException if not found or storage error occurs
   */
  public void delete(int id) throws ServiceException {
    try {
      repository.delete(id);
      LOGGER.info("Deleted skill id={}", id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to delete skill: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all skills across all users.
   *
   * @return list of all skills
   * @throws ServiceException if storage error occurs
   */
  public List<Skill> findAll() throws ServiceException {
    try {
      return repository.findAll();
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to list skills: " + e.getMessage(), e);
    }
  }
}
