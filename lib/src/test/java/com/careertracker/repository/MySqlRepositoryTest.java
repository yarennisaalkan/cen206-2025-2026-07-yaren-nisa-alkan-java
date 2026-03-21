package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.CareerMilestone;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link MySqlRepository} using H2 in MySQL-compatibility mode.
 *
 * <p>No Docker or real MySQL server is required for these tests.
 * The table is dropped and re-created before each test for isolation.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class MySqlRepositoryTest {

  /** H2 in-memory URL with MySQL compatibility mode. DB_CLOSE_DELAY=-1 keeps it alive. */
  private static final String H2_URL =
      "jdbc:h2:mem:mymilestonetest;MODE=MySQL;DB_CLOSE_DELAY=-1";

  /** H2 user. */
  private static final String H2_USER = "sa";

  /** H2 password (empty). */
  private static final String H2_PASS = "";

  /** Repository under test. */
  private MySqlRepository<CareerMilestone> repo;

  /**
   * Drops and recreates the table before each test for isolation,
   * then creates a fresh repository instance.
   *
   * @throws RepositoryException if initialisation fails
   * @throws SQLException        if table drop fails
   */
  @BeforeEach
  void setUp() throws RepositoryException, SQLException {
    try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("DROP TABLE IF EXISTS careermilestone");
    }
    repo = new MySqlRepository<>(CareerMilestone.class, H2_URL, H2_USER, H2_PASS);
  }

  /**
   * Drops the table after each test.
   *
   * @throws SQLException if table drop fails
   */
  @AfterEach
  void tearDown() throws SQLException {
    try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("DROP TABLE IF EXISTS careermilestone");
    }
  }

  /**
   * Tests that save assigns an id.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void save_validEntity_assignsId() throws RepositoryException {
    CareerMilestone m = new CareerMilestone("Promoted", LocalDate.now(),
        "First promo", 1);
    repo.save(m);
    assertEquals(1, m.getId());
  }

  /**
   * Tests that findById returns the saved entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findById_existing_returnsEntity() throws RepositoryException {
    CareerMilestone m = new CareerMilestone("Cert", LocalDate.now(), "AWS cert", 1);
    repo.save(m);
    CareerMilestone found = repo.findById(m.getId());
    assertNotNull(found);
  }

  /**
   * Tests that findById returns null for unknown id.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findById_unknown_returnsNull() throws RepositoryException {
    assertNull(repo.findById(999));
  }

  /**
   * Tests that findAll returns all stored entities.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findAll_multiple_returnsAll() throws RepositoryException {
    repo.save(new CareerMilestone("M1", LocalDate.now(), "", 1));
    repo.save(new CareerMilestone("M2", LocalDate.now(), "", 1));
    List<CareerMilestone> all = repo.findAll();
    assertEquals(2, all.size());
  }

  /**
   * Tests that update modifies the entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void update_existing_modifiesEntity() throws RepositoryException {
    CareerMilestone m = new CareerMilestone("Old", LocalDate.now(), "desc", 1);
    repo.save(m);
    m.setTitle("New");
    repo.update(m);
    CareerMilestone updated = repo.findById(m.getId());
    assertNotNull(updated);
  }

  /**
   * Tests that update throws for non-existent entity.
   */
  @Test
  void update_nonExistent_throwsException() {
    CareerMilestone m = new CareerMilestone("X", LocalDate.now(), "", 1);
    m.setId(999);
    assertThrows(RepositoryException.class, () -> repo.update(m));
  }

  /**
   * Tests that delete removes the entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void delete_existing_removesEntity() throws RepositoryException {
    CareerMilestone m = new CareerMilestone("Del", LocalDate.now(), "", 1);
    repo.save(m);
    repo.delete(m.getId());
    assertNull(repo.findById(m.getId()));
  }

  /**
   * Tests that delete throws for non-existent entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void delete_nonExistent_throwsException() throws RepositoryException {
    assertThrows(RepositoryException.class, () -> repo.delete(999));
  }

  /**
   * Tests that findAll returns empty list initially.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findAll_empty_returnsEmptyList() throws RepositoryException {
    assertEquals(0, repo.findAll().size());
  }
}
