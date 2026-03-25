package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.careertracker.model.JobApplication;
import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

  /** DB file for WrapperTypeEntity (Integer/Long/Double/Boolean/LocalDateTime) tests. */
  private static final String WRAPPER_DB = "target/test-sqlite-wrapper-addl.db";

  /** DB file for deserialization edge-case tests. */
  private static final String EDGE_DB = "target/test-sqlite-edge-addl.db";

  /** DB file for bad-constructor entity tests. */
  private static final String BAD_DB = "target/test-sqlite-bad-addl.db";

  /** Repository for null-field Skill tests. */
  private SqliteRepository<Skill> skillRepo;

  /** Repository for JobApplication tests. */
  private SqliteRepository<JobApplication> jobRepo;

  /** Repository for ExtraTypeEntity tests. */
  private SqliteRepository<ExtraTypeEntity> extraRepo;

  /** Repository for WrapperTypeEntity tests. */
  private SqliteRepository<WrapperTypeEntity> wrapperRepo;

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
    deleteIfExists(WRAPPER_DB);
    deleteIfExists(EDGE_DB);
    deleteIfExists(BAD_DB);
    skillRepo = new SqliteRepository<>(Skill.class, "jdbc:sqlite:" + SKILL_DB);
    jobRepo = new SqliteRepository<>(JobApplication.class, "jdbc:sqlite:" + JOB_DB);
    extraRepo = new SqliteRepository<>(ExtraTypeEntity.class, "jdbc:sqlite:" + EXTRA_DB);
    wrapperRepo = new SqliteRepository<>(WrapperTypeEntity.class, "jdbc:sqlite:" + WRAPPER_DB);
  }

  /**
   * Deletes all test DB files after each test.
   */
  @AfterEach
  void tearDown() {
    deleteIfExists(SKILL_DB);
    deleteIfExists(JOB_DB);
    deleteIfExists(EXTRA_DB);
    deleteIfExists(WRAPPER_DB);
    deleteIfExists(EDGE_DB);
    deleteIfExists(BAD_DB);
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

  // ── WrapperTypeEntity tests ──────────────────────────────────────────────

  /**
   * Saves and retrieves a {@link WrapperTypeEntity} with Java wrapper-class fields
   * (Integer, Long, Double, Boolean) and a LocalDateTime field.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_wrapperTypeEntity_wrapperAndDateTimeFields_roundTrip() throws RepositoryException {
    WrapperTypeEntity entity = new WrapperTypeEntity();
    entity.setIntWrap(42);
    entity.setLongWrap(9_999_999_999L);
    entity.setDoubleWrap(3.14);
    entity.setBoolWrap(true);
    entity.setLocalDateTimeField(LocalDateTime.of(2026, 3, 20, 10, 0));
    wrapperRepo.save(entity);
    WrapperTypeEntity found = wrapperRepo.findById(entity.getId());
    assertNotNull(found);
    assertEquals(42, found.getIntWrap());
    assertEquals(9_999_999_999L, found.getLongWrap());
    assertEquals(3.14, found.getDoubleWrap(), 0.001);
    assertEquals(true, found.getBoolWrap());
    assertEquals(LocalDateTime.of(2026, 3, 20, 10, 0), found.getLocalDateTimeField());
  }

  /**
   * Saves a {@link WrapperTypeEntity} with all null wrapper fields to verify
   * null values round-trip correctly.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_wrapperTypeEntity_nullWrapperFields_deserializesNull() throws RepositoryException {
    WrapperTypeEntity entity = new WrapperTypeEntity();
    wrapperRepo.save(entity);
    WrapperTypeEntity found = wrapperRepo.findById(entity.getId());
    assertNotNull(found);
    assertNull(found.getIntWrap());
    assertNull(found.getLongWrap());
    assertNull(found.getDoubleWrap());
    assertNull(found.getBoolWrap());
  }

  // ── deserialization edge cases (raw JDBC insert) ─────────────────────────

  /**
   * Inserts a row containing {@code ;;} (double semicolon) so that
   * {@code split(";")} produces an empty part.
   * Verifies the empty-part skip branch in {@code deserializeFromText()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void findAll_dataWithEmptyPart_skipsEmptyPart() throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    insertRawData(url, "wrappertypeentity", "intWrap=5;;longWrap=7;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row containing a token without {@code '='} (no equals sign).
   * Verifies the missing-equals skip branch in {@code deserializeFromText()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void findAll_dataWithTokenMissingEquals_skipsToken() throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    insertRawData(url, "wrappertypeentity", "intWrap=3;noequals;longWrap=4;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with an unparseable integer value to trigger the
   * {@code NumberFormatException} catch path in {@code setFieldValue()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void findAll_dataWithInvalidIntValue_skipsInvalidField() throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    insertRawData(url, "wrappertypeentity", "id=notanumber;longWrap=1;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with a field name that does not exist in
   * {@link WrapperTypeEntity} or any superclass.
   * Verifies the field-not-found path terminates without error.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void findAll_dataWithUnknownField_ignoresUnknownField() throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    insertRawData(url, "wrappertypeentity", "unknownXyzField=somevalue;longWrap=2;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Saves two {@link WrapperTypeEntity} records and retrieves the second by id.
   * Forces the filter predicate to evaluate {@code false} for the first entity
   * before evaluating {@code true} for the second.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_secondOfTwoWrapperEntities_returnsSecond() throws RepositoryException {
    WrapperTypeEntity first = new WrapperTypeEntity();
    first.setIntWrap(1);
    wrapperRepo.save(first);
    WrapperTypeEntity second = new WrapperTypeEntity();
    second.setIntWrap(2);
    wrapperRepo.save(second);
    WrapperTypeEntity found = wrapperRepo.findById(second.getId());
    assertNotNull(found);
    assertEquals(2, found.getIntWrap());
  }

  /**
   * Verifies that {@link RepositoryException} is thrown when the entity
   * constructor throws during deserialization.
   * Covers the {@code catch (ReflectiveOperationException)} block.
   *
   * @throws SQLException if the JDBC setup fails
   */
  @Test
  void findAll_badConstructorEntity_throwsRepositoryException() throws SQLException {
    try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + BAD_DB);
        Statement stmt = conn.createStatement()) {
      stmt.execute("CREATE TABLE IF NOT EXISTS badconstructorentity "
          + "(id INTEGER PRIMARY KEY AUTOINCREMENT, data TEXT NOT NULL)");
      stmt.execute("INSERT INTO badconstructorentity (data) VALUES ('label=test;')");
    }
    assertThrows(RepositoryException.class, () -> {
      SqliteRepository<BadConstructorEntity> repo =
          new SqliteRepository<>(BadConstructorEntity.class, "jdbc:sqlite:" + BAD_DB);
      repo.findAll();
    });
  }

  /**
   * Helper to insert a raw data string into the given SQLite table via direct JDBC.
   *
   * @param url       JDBC connection URL
   * @param tableName table to insert into
   * @param data      data string to store
   * @throws SQLException if the insert fails
   */
  private void insertRawData(String url, String tableName, String data) throws SQLException {
    String sql = "INSERT INTO " + tableName + " (data) VALUES (?)";
    try (Connection conn = DriverManager.getConnection(url);
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, data);
      ps.executeUpdate();
    }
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

  /**
   * closeQuietly with null — does not throw.
   */
  @Test
  void closeQuietly_nullConnection_doesNotThrow() {
    SqliteRepository.closeQuietly(null);
  }

  /**
   * closeQuietly when conn.close() throws SQLException — logs warning, does not propagate.
   *
   * @throws Exception if mock setup fails
   */
  @Test
  void closeQuietly_connectionThrowsOnClose_doesNotThrow() throws Exception {
    Connection mockConn = mock(Connection.class);
    doThrow(new SQLException("Mocked error")).when(mockConn).close();
    SqliteRepository.closeQuietly(mockConn);
    verify(mockConn).close();
  }
}
