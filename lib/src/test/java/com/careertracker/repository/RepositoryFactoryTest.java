package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.careertracker.config.StorageBackend;
import com.careertracker.config.StorageConfig;
import com.careertracker.model.Skill;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link RepositoryFactory}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class RepositoryFactoryTest {

  /** Original backend to restore after tests. */
  private StorageBackend originalBackend;

  /**
   * Saves the current backend before each test.
   */
  @BeforeEach
  void setUp() {
    originalBackend = StorageConfig.getActiveBackend();
  }

  /**
   * Restores the original backend after each test.
   */
  @AfterEach
  void tearDown() {
    StorageConfig.setActiveBackend(originalBackend);
  }

  /**
   * Tests that BINARY backend returns a BinaryRepository.
   *
   * @throws RepositoryException if creation fails
   */
  @Test
  void create_binaryBackend_returnsBinaryRepository() throws RepositoryException {
    StorageConfig.setActiveBackend(StorageBackend.BINARY);
    IRepository<Skill> repo = RepositoryFactory.create(Skill.class);
    assertNotNull(repo);
    assertInstanceOf(BinaryRepository.class, repo);
  }

  /**
   * Tests that SQLITE backend returns a SqliteRepository.
   *
   * @throws RepositoryException if creation fails
   */
  @Test
  void create_sqliteBackend_returnsSqliteRepository() throws RepositoryException {
    StorageConfig.setActiveBackend(StorageBackend.SQLITE);
    IRepository<Skill> repo = RepositoryFactory.create(Skill.class);
    assertNotNull(repo);
    assertInstanceOf(SqliteRepository.class, repo);
  }

  /**
   * Tests that MYSQL backend returns a non-null repository
   * (falls back to BinaryRepository if Docker is unavailable).
   *
   * @throws RepositoryException if creation fails
   */
  @Test
  void create_mysqlBackend_returnsNonNull() throws RepositoryException {
    StorageConfig.setActiveBackend(StorageBackend.MYSQL);
    IRepository<Skill> repo = RepositoryFactory.create(Skill.class);
    assertNotNull(repo);
  }
}
