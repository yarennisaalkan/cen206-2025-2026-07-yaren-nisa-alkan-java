package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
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
 * Targeted coverage tests for {@link SqliteRepository} — covers all branches
 * that existing tests leave unexercised.
 *
 * <p>Uses in-memory SQLite ({@code :memory:}) so no file cleanup is needed,
 * except for tests that must use separate connections (which require file-based DBs).</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class SqliteRepositoryCoverageTest {

  /** File-based DB for tests that use multiple connections. */
  private static final String WRAPPER_DB = "target/test-sqlite-wrapper.db";

  /** File-based DB for edge-case deserialization tests. */
  private static final String EDGE_DB = "target/test-sqlite-edge.db";

  /** File-based DB for bad-constructor entity tests. */
  private static final String BAD_DB = "target/test-sqlite-bad.db";

  /**
   * Removes any leftover test DB files before each test.
   */
  @BeforeEach
  void setUp() {
    deleteIfExists(WRAPPER_DB);
    deleteIfExists(EDGE_DB);
    deleteIfExists(BAD_DB);
  }

  /**
   * Removes test DB files after each test.
   */
  @AfterEach
  void tearDown() {
    deleteIfExists(WRAPPER_DB);
    deleteIfExists(EDGE_DB);
    deleteIfExists(BAD_DB);
  }

  // ── wrapper type branches ────────────────────────────────────────────────

  /**
   * Saves and retrieves a {@link WrapperTypeEntity} whose fields use Java
   * wrapper classes (Integer, Long, Double, Boolean) and LocalDateTime.
   * Covers the {@code Integer.class}, {@code Long.class}, {@code Double.class},
   * and {@code Boolean.class} branches in {@code setTypedValue()}.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void wrapperTypeEntity_roundTrip_coversWrapperBranches() throws RepositoryException {
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, "jdbc:sqlite:" + WRAPPER_DB);
    WrapperTypeEntity entity = new WrapperTypeEntity();
    entity.setIntWrap(42);
    entity.setLongWrap(9_999_999_999L);
    entity.setDoubleWrap(3.14);
    entity.setBoolWrap(true);
    entity.setLocalDateTimeField(LocalDateTime.of(2026, 3, 20, 10, 0));
    repo.save(entity);
    WrapperTypeEntity found = repo.findById(entity.getId());
    assertNotNull(found);
    assertEquals(42, found.getIntWrap());
    assertEquals(9_999_999_999L, found.getLongWrap());
    assertEquals(3.14, found.getDoubleWrap(), 0.001);
    assertEquals(true, found.getBoolWrap());
    assertEquals(LocalDateTime.of(2026, 3, 20, 10, 0), found.getLocalDateTimeField());
  }

  /**
   * Saves a WrapperTypeEntity with all-null wrapper fields to trigger
   * the {@code "null".equals(value)} branch in {@code setTypedValue()}.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void wrapperTypeEntity_nullFields_roundTrip() throws RepositoryException {
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, "jdbc:sqlite:" + WRAPPER_DB);
    WrapperTypeEntity entity = new WrapperTypeEntity();
    repo.save(entity);
    WrapperTypeEntity found = repo.findById(entity.getId());
    assertNotNull(found);
    assertNull(found.getIntWrap());
    assertNull(found.getLongWrap());
    assertNull(found.getDoubleWrap());
    assertNull(found.getBoolWrap());
  }

  // ── deserializeFromText edge cases via direct JDBC insert ────────────────

  /**
   * Inserts a row whose {@code data} column contains a double semicolon ({@code ;;})
   * producing an empty part after {@code split(";")}.
   * Covers the {@code if (part.isEmpty())} true branch (continue) in
   * {@code deserializeFromText()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_emptyPartInData_coversIsEmptyBranch() throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    // Insert a row with an empty part between two ;; separators
    insertRawData(url, "wrappertypeentity", "intWrap=5;;longWrap=7;");
    // findAll deserializes the row — the empty part "" is skipped via continue
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row whose {@code data} column contains a token without '=' sign.
   * Covers the {@code if (eq < 0)} true branch (continue) in
   * {@code deserializeFromText()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_noEqualSignInPart_coversEqLtZeroBranch() throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    // "noequals" has no '=' so indexOf('=') == -1 → continue
    insertRawData(url, "wrappertypeentity", "intWrap=3;noequals;longWrap=4;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with an unparseable value for an int field.
   * When {@code Integer.parseInt("notanumber")} throws {@code NumberFormatException}
   * (which is an {@code IllegalArgumentException}), the
   * {@code catch (IllegalAccessException | IllegalArgumentException)} block in
   * {@code setFieldValue()} logs the warning and continues.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_invalidIntValue_coversIllegalArgumentExceptionCatch()
      throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    // "id" is an int field; "notanumber" will cause NumberFormatException → IllegalArgument
    insertRawData(url, "wrappertypeentity", "id=notanumber;longWrap=1;");
    // findAll should succeed (the bad field is skipped via the catch block)
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with a field name that does not exist in WrapperTypeEntity
   * or any of its superclasses.
   * Covers: the outer {@code for (Class<?> cls = entityClass; cls != null; ...)}
   * loop terminating normally (cls becomes null), and the method's implicit return
   * when the field is not found.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void deserialize_unknownFieldName_coversFieldNotFoundPath()
      throws RepositoryException, SQLException {
    String url = "jdbc:sqlite:" + EDGE_DB;
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, url);
    // "unknownXyzField" does not exist in WrapperTypeEntity or BaseEntity → field-not-found path
    insertRawData(url, "wrappertypeentity", "unknownXyzField=somevalue;longWrap=2;");
    assertEquals(1, repo.findAll().size());
  }

  // ── ReflectiveOperationException in deserializeFromText ─────────────────

  /**
   * Verifies that a {@link RepositoryException} is thrown when
   * {@code entityClass.getDeclaredConstructor().newInstance()} fails because the
   * entity constructor throws an exception.
   * Covers the {@code catch (ReflectiveOperationException)} block in
   * {@code deserializeFromText()}.
   *
   * @throws SQLException if the JDBC insert fails
   */
  @Test
  void deserialize_badConstructor_throwsRepositoryException() throws SQLException {
    String url = "jdbc:sqlite:" + BAD_DB;
    // Create the table manually (can't use SqliteRepository because createTable runs fine)
    try (Connection conn = DriverManager.getConnection(url);
        Statement stmt = conn.createStatement()) {
      stmt.execute("CREATE TABLE IF NOT EXISTS badconstructorentity "
          + "(id INTEGER PRIMARY KEY AUTOINCREMENT, data TEXT NOT NULL)");
      stmt.execute("INSERT INTO badconstructorentity (data) VALUES ('label=test;')");
    }
    // Now try to create the repo and call findAll → newInstance() throws → RepositoryException
    // We use a special approach: pass the URL to a pre-existing table
    assertThrows(RepositoryException.class, () -> {
      // Use reflection to bypass the constructor for the SqliteRepository itself
      SqliteRepository<BadConstructorEntity> repo =
          new SqliteRepository<>(BadConstructorEntity.class, url);
      repo.findAll(); // triggers deserializeFromText → newInstance() → throws
    });
  }

  // ── findById branches ────────────────────────────────────────────────────

  /**
   * Saves two WrapperTypeEntity records and retrieves the second one.
   * The first entity's lambda check ({@code e.getId() == secondId}) returns
   * false before the second's check returns true — covers both branches.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_secondEntity_coversResultSetNextTrueBranch() throws RepositoryException {
    SqliteRepository<WrapperTypeEntity> repo =
        new SqliteRepository<>(WrapperTypeEntity.class, "jdbc:sqlite:" + WRAPPER_DB);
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

  // ── helpers ──────────────────────────────────────────────────────────────

  /**
   * Directly inserts a data string into the given SQLite table.
   *
   * @param url       JDBC URL
   * @param tableName the table name
   * @param data      the data string to insert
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
   * Deletes a file if it exists.
   *
   * @param path file path to delete
   */
  private void deleteIfExists(String path) {
    File f = new File(path);
    if (f.exists()) {
      f.delete();
    }
  }
}
