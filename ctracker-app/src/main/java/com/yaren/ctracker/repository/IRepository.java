/**
 * @file IRepository.java
 * @brief Generic repository interface defining the standard CRUD operations.
 * @details All concrete repository classes must implement this interface,
 *          ensuring a consistent data-access API across the application.
 */
package com.yaren.ctracker.repository;

import java.util.List;
import java.util.Optional;

/**
 * @interface IRepository
 * @brief Generic data-access interface for CRUD operations.
 * @details Provides a standard contract for saving, retrieving, updating, and
 *          deleting entities of type {@code T} identified by a key of type
 *          {@code ID}.
 *
 * @param <T>  The entity type managed by this repository.
 * @param <ID> The type of the entity's primary key.
 * @author yarennisaalkan
 */
public interface IRepository<T, ID> {

    /**
     * @brief Persists a new entity or updates an existing one.
     * @param entity The entity to save.
     * @return The saved entity (may include generated id / updated timestamps).
     */
    T save(T entity);

    /**
     * @brief Retrieves an entity by its primary key.
     * @param id The primary key of the entity to find.
     * @return An {@link Optional} containing the entity if found, or empty.
     */
    Optional<T> findById(ID id);

    /**
     * @brief Retrieves all entities managed by this repository.
     * @return A {@link List} of all entities; never {@code null}.
     */
    List<T> findAll();

    /**
     * @brief Updates an existing entity in the data store.
     * @param entity The entity with updated field values.
     * @return The updated entity.
     */
    T update(T entity);

    /**
     * @brief Deletes an entity by its primary key.
     * @param id The primary key of the entity to delete.
     */
    void deleteById(ID id);

    /**
     * @brief Returns the total number of entities in the data store.
     * @return The count of persisted entities.
     */
    long count();
}
