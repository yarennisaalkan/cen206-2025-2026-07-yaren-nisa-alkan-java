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

    /** H2 in MySQL-compatibility mode — replaces localhost MySQL in tests. */
  private static final String H2_MYSQL_URL =
      "jdbc:h2:mem:rf_mysql_success;MODE=MySQL;DB_CLOSE_DELAY=-1";

  /** Original backend to restore after tests. */
  private StorageBackend originalBackend;

  /** Saved MySQL URL to restore after injection tests. */
  private String savedMysqlUrl;

  /** Saved MySQL user to restore after injection tests. */
  private String savedMysqlUser;

  /** Saved MySQL password to restore after injection tests. */
  private String savedMysqlPassword;

  /**
   * Saves the current backend and MySQL credentials before each test.
   */
  @BeforeEach
  void setUp() {
    originalBackend = StorageConfig.getActiveBackend();
    savedMysqlUrl = RepositoryFactory.mysqlUrl;
    savedMysqlUser = RepositoryFactory.mysqlUser;
    savedMysqlPassword = RepositoryFactory.mysqlPassword;
  }

  /**
   * Restores the original backend and MySQL credentials after each test.
   */
  @AfterEach
  void tearDown() {
    StorageConfig.setActiveBackend(originalBackend);
    RepositoryFactory.mysqlUrl = savedMysqlUrl;
    RepositoryFactory.mysqlUser = savedMysqlUser;
    RepositoryFactory.mysqlPassword = savedMysqlPassword;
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

  /**
   * Tests that MYSQL backend with an H2 URL returns a MySqlRepository (success path).
   *
   * @throws RepositoryException if creation fails
   */
  @Test
  void create_mysqlBackend_h2Url_returnsMySqlRepository() throws RepositoryException {
    RepositoryFactory.mysqlUrl = H2_MYSQL_URL;
    RepositoryFactory.mysqlUser = "";
    RepositoryFactory.mysqlPassword = "";
    StorageConfig.setActiveBackend(StorageBackend.MYSQL);
    IRepository<Skill> repo = RepositoryFactory.create(Skill.class);
    assertNotNull(repo);
    assertInstanceOf(MySqlRepository.class, repo);
  }
}
