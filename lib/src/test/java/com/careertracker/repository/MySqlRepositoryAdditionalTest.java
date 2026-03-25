package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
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
 * Additional tests for {@link MySqlRepository} targeting uncovered type branches.
 *
 * <p>Uses H2 in MySQL-compatibility mode (no Docker required).
 * Covers: enum fields (Skill/SkillLevel), null-value deserialization,
 * long/double/boolean fields (ExtraTypeEntity), and constructor failure.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class MySqlRepositoryAdditionalTest {

  /** H2 in-memory URL with MySQL compatibility. Uses different DB name from MySqlRepositoryTest. */
  private static final String H2_URL =
      "jdbc:h2:mem:myaddltest;MODE=MySQL;DB_CLOSE_DELAY=-1";

  /** H2 URL for bad-constructor tests (separate in-memory DB to avoid table conflicts). */
  private static final String H2_BAD_URL =
      "jdbc:h2:mem:myaddltest_bad;MODE=MySQL;DB_CLOSE_DELAY=-1";

  /** H2 user. */
  private static final String H2_USER = "sa";

  /** H2 password. */
  private static final String H2_PASS = "";

  /** Skill repository under test (exercises enum branch). */
  private MySqlRepository<Skill> skillRepo;

  /** ExtraTypeEntity repository under test (exercises long/double/boolean branches). */
  private MySqlRepository<ExtraTypeEntity> extraRepo;

  /**
   * Drops and recreates tables, then creates fresh repositories.
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @BeforeEach
  void setUp() throws RepositoryException, SQLException {
    try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("DROP TABLE IF EXISTS skill");
      stmt.execute("DROP TABLE IF EXISTS extratypeentity");
      stmt.execute("DROP TABLE IF EXISTS wrappertypeentity");
    }
    dropIfExists(H2_BAD_URL, "badconstructorentity");
    skillRepo = new MySqlRepository<>(Skill.class, H2_URL, H2_USER, H2_PASS);
    extraRepo = new MySqlRepository<>(ExtraTypeEntity.class, H2_URL, H2_USER, H2_PASS);
  }

  /**
   * Drops tables after each test.
   *
   * @throws SQLException if table drop fails
   */
  @AfterEach
  void tearDown() throws SQLException {
    try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("DROP TABLE IF EXISTS skill");
      stmt.execute("DROP TABLE IF EXISTS extratypeentity");
      stmt.execute("DROP TABLE IF EXISTS wrappertypeentity");
    }
    dropIfExists(H2_BAD_URL, "badconstructorentity");
  }

  /**
   * Tests that Skill (with SkillLevel enum field) round-trips correctly via MySQL/H2.
   * This exercises the {@code isEnum()} branch in setTypedValue.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_skillWithEnum_roundTrip() throws RepositoryException {
    Skill skill = new Skill("Kotlin", SkillLevel.EXPERT, "master coroutines", 1);
    skillRepo.save(skill);
    Skill found = skillRepo.findById(skill.getId());
    assertNotNull(found);
    assertEquals(SkillLevel.EXPERT, found.getLevel());
  }

  /**
   * Tests null field values are deserialized as null in the MySQL repository.
   * This exercises the {@code "null".equals(value)} branch in setTypedValue.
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
   * Tests that ExtraTypeEntity (long/double/boolean) round-trips correctly via MySQL/H2.
   * This exercises long, double, and boolean branches in setTypedValue.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_extraTypeEntity_longDoubleBoolean_roundTrip() throws RepositoryException {
    ExtraTypeEntity entity = new ExtraTypeEntity();
    entity.setLongField(987654321L);
    entity.setDoubleField(2.718);
    entity.setBoolField(true);
    extraRepo.save(entity);
    ExtraTypeEntity found = extraRepo.findById(entity.getId());
    assertNotNull(found);
    assertEquals(987654321L, found.getLongField());
    assertEquals(2.718, found.getDoubleField(), 0.001);
    assertEquals(true, found.isBoolField());
  }

  /**
   * Tests that findAll returns all saved ExtraTypeEntity items.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findAll_multipleEntities_returnsAll() throws RepositoryException {
    ExtraTypeEntity e1 = new ExtraTypeEntity();
    ExtraTypeEntity e2 = new ExtraTypeEntity();
    e2.setLongField(42L);
    extraRepo.save(e1);
    extraRepo.save(e2);
    assertEquals(2, extraRepo.findAll().size());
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
        new MySqlRepository<>(Skill.class, "invalid-jdbc-url", "user", "pass"));
  }

  /**
   * Tests that save() throws RepositoryException when the table has been dropped (SQLException).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void save_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    MySqlRepository<Skill> repo =
        new MySqlRepository<>(Skill.class, H2_URL, H2_USER, H2_PASS);
    dropTable("skill");
    assertThrows(RepositoryException.class,
        () -> repo.save(new Skill("X", SkillLevel.BEGINNER, "", 1)));
  }

  /**
   * Tests that findById() throws RepositoryException when the table has been dropped (SQLException).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void findById_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    MySqlRepository<Skill> repo =
        new MySqlRepository<>(Skill.class, H2_URL, H2_USER, H2_PASS);
    dropTable("skill");
    assertThrows(RepositoryException.class, () -> repo.findById(1));
  }

  /**
   * Tests that findAll() throws RepositoryException when the table has been dropped (SQLException).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void findAll_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    MySqlRepository<Skill> repo =
        new MySqlRepository<>(Skill.class, H2_URL, H2_USER, H2_PASS);
    dropTable("skill");
    assertThrows(RepositoryException.class, () -> repo.findAll());
  }

  /**
   * Tests that update() throws RepositoryException when the table has been dropped (SQLException).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void update_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    MySqlRepository<Skill> repo =
        new MySqlRepository<>(Skill.class, H2_URL, H2_USER, H2_PASS);
    Skill skill = new Skill("Y", SkillLevel.EXPERT, "", 1);
    dropTable("skill");
    assertThrows(RepositoryException.class, () -> repo.update(skill));
  }

  /**
   * Tests that delete() throws RepositoryException when the table has been dropped (SQLException).
   *
   * @throws RepositoryException if setup fails
   * @throws SQLException        if table drop fails
   */
  @Test
  void delete_tableDropped_throwsRepositoryException() throws RepositoryException, SQLException {
    MySqlRepository<Skill> repo =
        new MySqlRepository<>(Skill.class, H2_URL, H2_USER, H2_PASS);
    dropTable("skill");
    assertThrows(RepositoryException.class, () -> repo.delete(1));
  }

  // ── WrapperTypeEntity tests ──────────────────────────────────────────────

  /**
   * Saves and retrieves a {@link WrapperTypeEntity} with Java wrapper-class fields
   * (Integer, Long, Double, Boolean) and a LocalDateTime field.
   * Covers the corresponding type branches in {@code setTypedValue()}.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_wrapperTypeEntity_wrapperAndDateTimeFields_roundTrip() throws RepositoryException {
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
   * Saves a {@link WrapperTypeEntity} with all-null wrapper fields.
   * Covers the {@code "null".equals(value)} branch in {@code setTypedValue()}.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void save_wrapperTypeEntity_nullWrapperFields_deserializesNull() throws RepositoryException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    WrapperTypeEntity entity = new WrapperTypeEntity();
    repo.save(entity);
    WrapperTypeEntity found = repo.findById(entity.getId());
    assertNotNull(found);
    assertNull(found.getIntWrap());
    assertNull(found.getLongWrap());
  }

  /**
   * Inserts a row containing {@code ;;} (double semicolon) so that
   * {@code split(";")} produces an empty part.
   * Covers the {@code if (part.isEmpty())} true branch in {@code deserializeFromText()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void findAll_dataWithEmptyPart_skipsEmptyPart() throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "intWrap=5;;longWrap=7;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with a token without {@code '='} to trigger the
   * {@code if (eq < 0)} skip branch in {@code deserializeFromText()}.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void findAll_dataWithTokenMissingEquals_skipsToken() throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "intWrap=3;noequals;longWrap=4;");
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
  void findAll_dataWithInvalidIntValue_skipsInvalidField()
      throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "id=notanumber;longWrap=1;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Inserts a row with a field name that does not exist in {@link WrapperTypeEntity}.
   * Verifies the field-not-found path terminates without error.
   *
   * @throws RepositoryException if the repository fails
   * @throws SQLException        if the JDBC insert fails
   */
  @Test
  void findAll_dataWithUnknownField_ignoresUnknownField()
      throws RepositoryException, SQLException {
    MySqlRepository<WrapperTypeEntity> repo =
        new MySqlRepository<>(WrapperTypeEntity.class, H2_URL, H2_USER, H2_PASS);
    insertRawData(H2_URL, "wrappertypeentity", "unknownXyzField=somevalue;longWrap=2;");
    assertEquals(1, repo.findAll().size());
  }

  /**
   * Saves two {@link WrapperTypeEntity} records and retrieves the second by id.
   * Covers the {@code rs.next()} true branch in {@code findById()}.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_secondOfTwoWrapperEntities_returnsSecond() throws RepositoryException {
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
   * Verifies that {@link RepositoryException} is thrown when the entity constructor
   * throws during deserialization, covering the {@code ReflectiveOperationException}
   * catch block.
   *
   * @throws SQLException if the JDBC setup fails
   */
  @Test
  void findAll_badConstructorEntity_throwsRepositoryException() throws SQLException {
    try (Connection conn = DriverManager.getConnection(H2_BAD_URL, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("CREATE TABLE IF NOT EXISTS badconstructorentity "
          + "(id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, data TEXT NOT NULL)");
      stmt.execute("INSERT INTO badconstructorentity (data) VALUES ('label=test;')");
    }
    assertThrows(RepositoryException.class, () -> {
      MySqlRepository<BadConstructorEntity> repo =
          new MySqlRepository<>(BadConstructorEntity.class, H2_BAD_URL, H2_USER, H2_PASS);
      repo.findAll();
    });
  }

  // ── helpers ──────────────────────────────────────────────────────────────

  /**
   * Helper to drop a table in the H2 test database.
   *
   * @param tableName the table to drop
   * @throws SQLException if the operation fails
   */
  private void dropTable(String tableName) throws SQLException {
    try (Connection conn = DriverManager.getConnection(H2_URL, H2_USER, H2_PASS);
        Statement stmt = conn.createStatement()) {
      stmt.execute("DROP TABLE IF EXISTS " + tableName);
    }
  }

  /**
   * Drops a table in the specified H2 database if it exists.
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

  /**
   * Directly inserts a raw data string into the given H2 table.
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
   * closeQuietly with null — does not throw.
   */
  @Test
  void closeQuietly_nullConnection_doesNotThrow() {
    MySqlRepository.closeQuietly(null);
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
    MySqlRepository.closeQuietly(mockConn);
    verify(mockConn).close();
  }
}
