/**
 * @file RepositoryFactory.java
 * @brief Factory that returns the correct IRepository implementation based on the active StorageBackend from StorageConfig.
 */
package com.careertracker.repository;

import com.careertracker.config.StorageBackend;
import com.careertracker.config.StorageConfig;
import com.careertracker.model.BaseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Factory that returns the correct {@link IRepository} implementation
 * based on the active {@link StorageBackend} from {@link StorageConfig}.
 *
 * <p>This implements the Factory Method pattern (Creational).
 * Switching storage at runtime requires only a {@link StorageConfig} change —
 * no modification of this class for existing backends (Open/Closed Principle).</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public final class RepositoryFactory {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(RepositoryFactory.class);

  /** Default SQLite database file path. */
  private static final String SQLITE_URL = "jdbc:sqlite:data/careertracker.db";

  /** MySQL JDBC URL (points to Docker Compose MySQL). */
  private static final String MYSQL_URL = MySqlRepository.DEFAULT_URL;

  /** MySQL username. */
  private static final String MYSQL_USER = "root";

  /** MySQL password (matches docker-compose.yml). */
  private static final String MYSQL_PASSWORD = "careertracker";

  /**
   * Private constructor — utility class.
   */
  private RepositoryFactory() {
  }

  /**
   * Creates and returns an {@link IRepository} for the given entity class,
   * using the currently active storage backend.
   *
   * @param entityClass the entity class (generic type T extends BaseEntity)
   * @return the correct IRepository implementation
   * @throws RepositoryException if backend initialisation fails
   */
  public static <T extends BaseEntity> IRepository<T> create(Class<T> entityClass)
      throws RepositoryException {
    StorageBackend backend = StorageConfig.getActiveBackend();
    LOGGER.info("Creating repository for {} using backend={}", entityClass.getSimpleName(), backend);
    switch (backend) {
      case BINARY:
        return new BinaryRepository<>(entityClass);
      case SQLITE:
        return new SqliteRepository<>(entityClass, SQLITE_URL);
      case MYSQL:
        return createMysqlRepository(entityClass);
      default:
        throw new RepositoryException("Unknown storage backend: " + backend);
    }
  }

  /**
   * Creates a MySQL repository, falling back to BINARY if MySQL is unreachable.
   *
   * @param entityClass entity class (generic type T extends BaseEntity)
   * @return MySQL or fallback Binary repository
   * @throws RepositoryException if both MySQL and fallback fail
   */
  private static <T extends BaseEntity> IRepository<T> createMysqlRepository(
      Class<T> entityClass) throws RepositoryException {
    try {
      return new MySqlRepository<>(entityClass, MYSQL_URL, MYSQL_USER, MYSQL_PASSWORD);
    } catch (RepositoryException e) {
      LOGGER.error("MySQL unreachable: {}. Falling back to BINARY.", e.getMessage());
      return new BinaryRepository<>(entityClass);
    }
  }
}
