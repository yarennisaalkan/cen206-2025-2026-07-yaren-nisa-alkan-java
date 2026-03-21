package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.JobApplication;
import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Additional tests for {@link SqliteRepository} targeting uncovered type branches.
 *
 * <p>Covers: null-value deserialization, LocalDate fields, long/double/boolean fields,
 * invalid JDBC URL exception path, and empty result from findById.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class SqliteRepositoryAdditionalTest {

  /** DB file for Skill null-field tests. */
  private static final String SKILL_DB = "target/test-sqlite-null-skill.db";

  /** DB file for JobApplication (LocalDate) tests. */
  private static final String JOB_DB = "target/test-sqlite-job.db";

  /** DB file for ExtraTypeEntity (long/double/boolean) tests. */
  private static final String EXTRA_DB = "target/test-sqlite-extra.db";

  /** Repository for null-field Skill tests. */
  private SqliteRepository<Skill> skillRepo;

  /** Repository for JobApplication tests. */
  private SqliteRepository<JobApplication> jobRepo;

  /** Repository for ExtraTypeEntity tests. */
  private SqliteRepository<ExtraTypeEntity> extraRepo;

  /**
   * Sets up repositories before each test.
   *
   * @throws RepositoryException if setup fails
   */
  @BeforeEach
  void setUp() throws RepositoryException {
    deleteIfExists(SKILL_DB);
    deleteIfExists(JOB_DB);
    deleteIfExists(EXTRA_DB);
    skillRepo = new SqliteRepository<>(Skill.class, "jdbc:sqlite:" + SKILL_DB);
    jobRepo = new SqliteRepository<>(JobApplication.class, "jdbc:sqlite:" + JOB_DB);
    extraRepo = new SqliteRepository<>(ExtraTypeEntity.class, "jdbc:sqlite:" + EXTRA_DB);
  }

  /**
   * Deletes all test DB files after each test.
   */
  @AfterEach
  void tearDown() {
    deleteIfExists(SKILL_DB);
    deleteIfExists(JOB_DB);
    deleteIfExists(EXTRA_DB);
  }

  /**
   * Saves a Skill with null name and goal to trigger the null-value deserialization branch.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_skillWithNullFields_deserializesNullValues() throws RepositoryException {
    Skill skill = new Skill(); // name=null, goal=null, level=BEGINNER
    skillRepo.save(skill);
    Skill found = skillRepo.findById(skill.getId());
    assertNotNull(found);
    assertNull(found.getName());
  }

  /**
   * Tests that SqliteRepository correctly handles a LocalDate field (JobApplication).
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_jobApplication_localDateRoundTrip() throws RepositoryException {
    LocalDate date = LocalDate.of(2026, 3, 20);
    JobApplication app = new JobApplication("Acme", "Dev", date, 1);
    jobRepo.save(app);
    JobApplication found = jobRepo.findById(app.getId());
    assertNotNull(found);
    assertEquals(date, found.getApplicationDate());
  }

  /**
   * Tests that SqliteRepository correctly handles long, double, and boolean fields.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_extraTypeEntity_longDoubleBoolean_roundTrip() throws RepositoryException {
    ExtraTypeEntity entity = new ExtraTypeEntity();
    entity.setLongField(123456789L);
    entity.setDoubleField(3.14);
    entity.setBoolField(true);
    extraRepo.save(entity);
    ExtraTypeEntity found = extraRepo.findById(entity.getId());
    assertNotNull(found);
    assertEquals(123456789L, found.getLongField());
    assertEquals(3.14, found.getDoubleField(), 0.001);
    assertEquals(true, found.isBoolField());
  }

  /**
   * Tests that findById returns null for a non-existent id (empty ResultSet branch).
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_nonExistent_returnsNull() throws RepositoryException {
    assertNull(extraRepo.findById(9999));
  }

  /**
   * Tests that an invalid JDBC URL throws RepositoryException during construction.
   */
  @Test
  void constructor_invalidJdbcUrl_throwsRepositoryException() {
    assertThrows(RepositoryException.class, () ->
        new SqliteRepository<>(Skill.class, "not-a-valid-jdbc-url"));
  }

  /**
   * Tests save with multiple entities of ExtraTypeEntity.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findAll_multipleExtraTypeEntities_returnsAll() throws RepositoryException {
    ExtraTypeEntity e1 = new ExtraTypeEntity();
    e1.setLongField(1L);
    ExtraTypeEntity e2 = new ExtraTypeEntity();
    e2.setBoolField(false);
    extraRepo.save(e1);
    extraRepo.save(e2);
    assertEquals(2, extraRepo.findAll().size());
  }

  /**
   * Tests that save() throws RepositoryException when the table does not exist (SQLException path).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void save_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    SqliteRepository<Skill> repo =
        new SqliteRepository<>(Skill.class, "jdbc:sqlite:" + SKILL_DB);
    dropTable("jdbc:sqlite:" + SKILL_DB, "skill");
    assertThrows(RepositoryException.class,
        () -> repo.save(new Skill("X", SkillLevel.BEGINNER, "", 1)));
  }

  /**
   * Tests that findById() throws RepositoryException when table does not exist (SQLException path).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void findById_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    SqliteRepository<Skill> repo =
        new SqliteRepository<>(Skill.class, "jdbc:sqlite:" + SKILL_DB);
    dropTable("jdbc:sqlite:" + SKILL_DB, "skill");
    assertThrows(RepositoryException.class, () -> repo.findById(1));
  }

  /**
   * Tests that findAll() throws RepositoryException when table does not exist (SQLException path).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void findAll_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    SqliteRepository<Skill> repo =
        new SqliteRepository<>(Skill.class, "jdbc:sqlite:" + SKILL_DB);
    dropTable("jdbc:sqlite:" + SKILL_DB, "skill");
    assertThrows(RepositoryException.class, () -> repo.findAll());
  }

  /**
   * Tests that update() throws RepositoryException when table does not exist (SQLException path).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void update_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    SqliteRepository<Skill> repo =
        new SqliteRepository<>(Skill.class, "jdbc:sqlite:" + SKILL_DB);
    Skill skill = new Skill("Y", SkillLevel.EXPERT, "", 1);
    dropTable("jdbc:sqlite:" + SKILL_DB, "skill");
    assertThrows(RepositoryException.class, () -> repo.update(skill));
  }

  /**
   * Tests that delete() throws RepositoryException when table does not exist (SQLException path).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void delete_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    SqliteRepository<Skill> repo =
        new SqliteRepository<>(Skill.class, "jdbc:sqlite:" + SKILL_DB);
    dropTable("jdbc:sqlite:" + SKILL_DB, "skill");
    assertThrows(RepositoryException.class, () -> repo.delete(1));
  }

  /**
   * Helper to delete a file if it exists.
   *
   * @param path the file path to delete
   */
  private void deleteIfExists(String path) {
    File f = new File(path);
    if (f.exists()) {
      f.delete();
    }
  }

  /**
   * Helper to drop a table via a direct JDBC connection.
   *
   * @param jdbcUrl   the JDBC URL
   * @param tableName the table to drop
   * @throws SQLException if the operation fails
   */
  private void dropTable(String jdbcUrl, String tableName) throws SQLException {
    try (Connection conn = DriverManager.getConnection(jdbcUrl);
        Statement stmt = conn.createStatement()) {
      stmt.execute("DROP TABLE IF EXISTS " + tableName);
    }
  }
}
