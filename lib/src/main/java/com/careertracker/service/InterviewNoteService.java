/**
 * @file InterviewNoteService.java
 * @brief Service for managing interview preparation notes.
 */
package com.careertracker.service;

import com.careertracker.model.InterviewNote;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for managing interview preparation notes.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class InterviewNoteService {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(InterviewNoteService.class);

  /** Repository for InterviewNote entities. */
  private final IRepository<InterviewNote> repository;

  /**
   * Constructs an InterviewNoteService.
   *
   * @param repository the IRepository implementation to use
   */
  public InterviewNoteService(IRepository<InterviewNote> repository) {
    this.repository = repository;
  }

  /**
   * Adds a new interview note.
   *
   * @param note the interview note to add
   * @return saved note with assigned id
   * @throws ServiceException if validation fails or storage error occurs
   */
  public InterviewNote add(InterviewNote note) throws ServiceException {
    if (note == null || note.getCompany() == null || note.getCompany().trim().isEmpty()) {
      throw new ServiceException("Company name is required for interview note.");
    }
    try {
      repository.save(note);
      LOGGER.info("Added interview note for: {}", note.getCompany());
      return note;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to add interview note: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all interview notes for the given user.
   *
   * @param userId the user's id
   * @return filtered list of notes
   * @throws ServiceException if storage error occurs
   */
  public List<InterviewNote> findByUser(int userId) throws ServiceException {
    try {
      List<InterviewNote> result = new ArrayList<>();
      for (InterviewNote n : repository.findAll()) {
        if (n.getUserId() == userId) {
          result.add(n);
        }
      }
      return result;
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to retrieve interview notes: " + e.getMessage(), e);
    }
  }

  /**
   * Finds an interview note by id.
   *
   * @param id the note id
   * @return found note or null
   * @throws ServiceException if storage error occurs
   */
  public InterviewNote findById(int id) throws ServiceException {
    try {
      return repository.findById(id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to find interview note: " + e.getMessage(), e);
    }
  }

  /**
   * Updates an existing interview note.
   *
   * @param note the note with updated values
   * @throws ServiceException if not found or storage error occurs
   */
  public void update(InterviewNote note) throws ServiceException {
    try {
      repository.update(note);
      LOGGER.info("Updated interview note id={}", note.getId());
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to update interview note: " + e.getMessage(), e);
    }
  }

  /**
   * Deletes an interview note by id.
   *
   * @param id the note id to delete
   * @throws ServiceException if not found or storage error occurs
   */
  public void delete(int id) throws ServiceException {
    try {
      repository.delete(id);
      LOGGER.info("Deleted interview note id={}", id);
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to delete interview note: " + e.getMessage(), e);
    }
  }

  /**
   * Returns all interview notes across all users.
   *
   * @return list of all notes
   * @throws ServiceException if storage error occurs
   */
  public List<InterviewNote> findAll() throws ServiceException {
    try {
      return repository.findAll();
    } catch (RepositoryException e) {
      throw new ServiceException("Failed to list interview notes: " + e.getMessage(), e);
    }
  }
}
