/**
 * @file IRepository.java
 * @brief Generic repository interface defining CRUD operations.
 */
package com.careertracker.repository;

import java.util.List;

/**
 * Generic repository interface defining CRUD operations.
 *
 * <p>All storage implementations must implement this interface (Strategy pattern).
 * High-level service classes depend on this abstraction, not on concrete classes
 * (Dependency Inversion Principle).</p>
 *
 * @param <T> the entity type managed by this repository
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public interface IRepository<T> {

  /**
   * Saves a new entity to the storage backend.
   *
   * @param entity the entity to save
   * @throws RepositoryException if a storage error occurs
   */
  void save(T entity) throws RepositoryException;

  /**
   * Retrieves an entity by its unique identifier.
   *
   * @param id the entity id
   * @return the found entity, or null if not found
   * @throws RepositoryException if a storage error occurs
   */
  T findById(int id) throws RepositoryException;

  /**
   * Returns all entities stored in the backend.
   *
   * @return immutable list of all entities
   * @throws RepositoryException if a storage error occurs
   */
  List<T> findAll() throws RepositoryException;

  /**
   * Updates an existing entity.
   *
   * @param entity the entity with updated values
   * @throws RepositoryException if a storage error occurs
   */
  void update(T entity) throws RepositoryException;

  /**
   * Deletes an entity by its unique identifier.
   *
   * @param id the entity id to delete
   * @throws RepositoryException if a storage error occurs
   */
  void delete(int id) throws RepositoryException;
}
