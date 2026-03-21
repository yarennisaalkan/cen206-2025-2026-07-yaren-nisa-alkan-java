package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Targeted coverage tests for {@link MySqlRepository} using H2 in MySQL-compatibility mode.
 *
 * <p>Mirrors {@link SqliteRepositoryCoverageTest}: covers wrapper-type branches,
 * deserialization edge cases, the {@code ReflectiveOperationException} catch block,
 * and the {@code findById} result-set branch.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class MySqlRepositoryCoverageTest {

  /** H2 in-memory URL (MySQL-compatibility mode, shared across connections). */
  private static final String H2_URL =
      "jdbc:h2:mem:mysql_cov_test;MODE=MySQL;DB_CLOSE_DELAY=-1";

  /** H2 URL for bad-constructor tests (separate DB to avoid table conflicts). */
  private static final String H2_BAD_URL =
      "jdbc:h2:mem:mysql_bad_test;MODE=MySQL;DB_CLOSE_DELAY=-1";

  /** H2 username (H2 default). */
  private static final String H2_USER = "sa";

  /** H2 password (H2 default empty). */
  private static final String H2_PASS = "";

  /**
   * Drops all test tables before each test to ensure isolation.
   *
   * @throws SQLException if cleanup fails
   */
  @BeforeEach
  void setUp() throws SQLException {
    dropIfExists(H2_URL, "wrappertypeentity");
    dropIfExists(H2_BAD_URL, "badconstructorentity");
  }

  /**
   * Drops all test tables after each test.
   *
   * @throws SQLException if cleanup fails
   */
  @AfterEach
  void tearDown() throws SQLException {
    dropIfExists(H2_URL, "wrappertypeentity");
    dropIfExists(H2_BAD_URL, "badconstructorentity");
  }

  // ── wrapper type branches ────────────────────────────────────────────────

  /**
   * Saves and retrieves a {@link WrapperTypeEntity} with Java wrapper-class fields.
   * Covers {@code Integer.class}, {@code Long.class}, {@code Double.class},
   * and {@code Boolean.class} branches in MySqlRepository's {@code setTypedValue()}.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void wrapperTypeEntity_roundTrip_coversWrapperBranches() throws RepositoryException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    WrapperTypeEntity entity = new WrapperTypeEntity();
    entity.setIntWrap(10);
    entity.setLongWrap(20L);
    entity.setDoubleWrap(1.5);
    entity.setBoolWrap(false);
    entity.setLocalDateTimeField(LocalDateTime.of(2025, 1, 15, 12, 0));
    repo.save(entity);
    WrapperTypeEntity found = repo.findById(entity.getId());
    assertNotNull(found);
    assertEquals(10, found.getIntWrap());
    assertEquals(20L, found.getLongWrap());
    assertEquals(1.5, found.getDoubleWrap(), 0.001);
    assertEquals(false, found.getBoolWrap());
    assertEquals(LocalDateTime.of(2025, 1, 15, 12, 0), found.getLocalDateTimeField());
  }

  /**
   * Saves a WrapperTypeEntity with all-null wrapper fields.
   * Covers the {@code "null".equals(value)} branch in MySqlRepository's
   * {@code setTypedValue()}.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void wrapperTypeEntity_nullFields_roundTrip() throws RepositoryException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    WrapperTypeEntity entity = new WrapperTypeEntity();
    repo.save(entity);
    WrapperTypeEntity found = repo.findById(entity.getId());
    assertNotNull(found);
    assertNull(found.getIntWrap());
    assertNull(found.getLongWrap());
  }

  // ── deserializeFromText edge cases via direct JDBC insert ────────────────

  /**
   * Inserts a row with {@code ;;} in the data to produce an empty part after split.
   * Covers the {@code if (part.isEmpty())} true branch in MySqlRepository's
   * {@code deserializeFromText()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_emptyPartInData_coversIsEmptyBranch() throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "intWrap=5;;longWrap=7;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with a token without '=' to trigger the {@code if (eq < 0)} branch.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_noEqualSignInPart_coversEqLtZeroBranch() throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "intWrap=3;noequals;longWrap=4;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with an unparseable int value to trigger the
   * {@code catch (IllegalAccessException | IllegalArgumentException)} in
   * MySqlRepository's {@code setFieldValue()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_invalidIntValue_coversIllegalArgumentExceptionCatch()
      throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "id=notanumber;longWrap=1;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with an unknown field name, triggering the outer for loop to
   * terminate with cls==null (field not found in any superclass) and the method's
   * normal return.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_unknownFieldName_coversFieldNotFoundPath()
      throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "unknownXyzField=somevalue;longWrap=2;");
    assertEquals(1, repo.findAll().size());
  }

  // ── ReflectiveOperationException in deserializeFromText ─────────────────

  /**
   * Verifies that {@link RepositoryException} is thrown when the entity constructor
   * throws, wrapping the exception in {@link java.lang.reflect.InvocationTargetException}
   * ({@code ReflectiveOperationException}).
   * Covers the {@code catch (ReflectiveOperationException)} block in
   * MySqlRepository's {@code deserializeFromText()}.
   *
   * @throws SQLException if the JDBC setup fails
   */
  @Test
  void deserialize_badConstructor_throwsRepositoryException() throws SQLException {
    try (Connection conn = DriverManager.getConnection(H2_BAD_URL, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("CREATE TABLE IF NOT EXISTS badconstructorentity "
          + "(id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, data TEXT NOT NULL)");
      stmt.execute("INSERT INTO badconstructorentity (data) VALUES ('label=test;')");
    }
    assertThrows(RepositoryException.class, () -> {
      MySqlRepository<BadConstructorEntity> repo =
          new MySqlRepository<>(BadConstructorEntity.class, H2_BAD_URL, H2_USER, H2_PASS);
      repo.findAll(); // triggers deserializeFromText → newInstance() → throws
    });
  }

  // ── findById branches ────────────────────────────────────────────────────

  /**
   * Saves two entities and retrieves the second. The first record's id check is false,
   * the second is true — covers both branches of the ResultSet {@code rs.next()} and
   * the entity-found code path.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_secondEntity_coversResultSetNextTrueBranch() throws RepositoryException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    WrapperTypeEntity first = new WrapperTypeEntity();
    first.setIntWrap(1);
    repo.save(first);
    WrapperTypeEntity second = new WrapperTypeEntity();
    second.setIntWrap(2);
    repo.save(second);
    WrapperTypeEntity found = repo.findById(second.getId());
    assertNotNull(found);
    assertEquals(2, found.getIntWrap());
  }

  /**
   * Tests that findById returns null for a non-existent id.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_nonExistent_returnsNull() throws RepositoryException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    assertNull(repo.findById(9999));
  }

  // ── helpers ──────────────────────────────────────────────────────────────

  /**
   * Directly inserts a data string into the given H2 table.
   *
   * @param url       JDBC URL
   * @param tableName the table name
   * @param data      the raw data string
   * @throws SQLException if the insert fails
   */
  private void insertRawData(String url, String tableName, String data) throws SQLException {
    String sql = "INSERT INTO " + tableName + " (data) VALUES (?)";
    try (Connection conn = DriverManager.getConnection(url, H2_USER, H2_PASS);
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.setString(1, data);
      ps.executeUpdate();
    }
  }

  /**
   * Drops a table if it exists.
   *
   * @param url       JDBC URL
   * @param tableName the table to drop
   * @throws SQLException if the operation fails
   */
  private void dropIfExists(String url, String tableName) throws SQLException {
    try (Connection conn = DriverManager.getConnection(url, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("DROP TABLE IF EXISTS " + tableName);
    }
  }
}
