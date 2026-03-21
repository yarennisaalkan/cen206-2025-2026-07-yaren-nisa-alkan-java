/**
 * @file BinaryRepository.java
 * @brief Binary file storage repository using Java serialization.
 */
package com.careertracker.repository;

import com.careertracker.model.BaseEntity;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Binary file storage repository using Java serialization.
 *
 * <p>Stores entities in a .bin file using {@link java.io.ObjectOutputStream}.
 * The entire list is loaded, modified in memory, and rewritten on every mutation.</p>
 *
 * @param <T> the entity type (must extend BaseEntity and be Serializable)
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class BinaryRepository<T extends BaseEntity> implements IRepository<T> {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(BinaryRepository.class);

  /** Directory where .bin files are stored. */
  private static final String DATA_DIR = "data";

  /** Path to the binary data file. */
  private final String filePath;

  /**
   * Constructs a BinaryRepository for the given entity class.
   *
   * @param entityClass the class of entity stored in this repository
   */
  public BinaryRepository(Class<T> entityClass) {
    new File(DATA_DIR).mkdirs(); // NOPMD: result intentionally ignored; dir may already exist
    this.filePath = DATA_DIR + File.separator + entityClass.getSimpleName() + ".bin";
  }

  /**
   * Returns the file path used by this repository (useful for tests).
   *
   * @return absolute or relative file path
   */
  public String getFilePath() {
    return filePath;
  }

  /**
   * Saves a new entity. Assigns an auto-incremented id.
   *
   * @param entity the entity to save
   * @throws RepositoryException if writing fails
   */
  @Override
  public void save(T entity) throws RepositoryException {
    List<T> all = loadAll();
    int nextId = all.stream().mapToInt(e -> e.getId()).max().orElse(0) + 1;
    entity.setId(nextId);
    all.add(entity);
    writeAll(all);
    LOGGER.debug("Saved entity id={} to {}", nextId, filePath);
  }

  /**
   * Finds an entity by id.
   *
   * @param id the entity id
   * @return found entity or null
   * @throws RepositoryException if reading fails
   */
  @Override
  public T findById(int id) throws RepositoryException {
    return loadAll().stream().filter(e -> e.getId() == id).findFirst().orElse(null);
  }

  /**
   * Returns all stored entities.
   *
   * @return list of all entities
   * @throws RepositoryException if reading fails
   */
  @Override
  public List<T> findAll() throws RepositoryException {
    return loadAll();
  }

  /**
   * Updates an existing entity by replacing it based on id.
   *
   * @param entity the entity with updated values
   * @throws RepositoryException if entity not found or writing fails
   */
  @Override
  public void update(T entity) throws RepositoryException {
    List<T> all = loadAll();
    boolean found = false;
    for (int i = 0; i < all.size(); i++) {
      if (all.get(i).getId() == entity.getId()) {
        all.set(i, entity);
        found = true;
        break;
      }
    }
    if (!found) {
      throw new RepositoryException("Entity not found for update: id=" + entity.getId());
    }
    writeAll(all);
  }

  /**
   * Deletes an entity by id.
   *
   * @param id the entity id to delete
   * @throws RepositoryException if entity not found or writing fails
   */
  @Override
  public void delete(int id) throws RepositoryException {
    List<T> all = loadAll();
    boolean removed = all.removeIf(e -> e.getId() == id);
    if (!removed) {
      throw new RepositoryException("Entity not found for delete: id=" + id);
    }
    writeAll(all);
  }

  /**
   * Loads all entities from the binary file.
   *
   * @return list of entities (empty if file not found)
   * @throws RepositoryException if deserialization fails
   */
  @SuppressWarnings("unchecked")
  private List<T> loadAll() throws RepositoryException {
    File file = new File(filePath);
    if (!file.exists()) {
      return new ArrayList<>();
    }
    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
      return (List<T>) ois.readObject();
    } catch (IOException | ClassNotFoundException e) {
      throw new RepositoryException("Failed to load binary data from " + filePath, e);
    }
  }

  /**
   * Writes all entities to the binary file.
   *
   * @param entities the list to persist
   * @throws RepositoryException if serialization fails
   */
  private void writeAll(List<T> entities) throws RepositoryException {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
      oos.writeObject(entities);
    } catch (IOException e) {
      throw new RepositoryException("Failed to write binary data to " + filePath, e);
    }
  }
}
