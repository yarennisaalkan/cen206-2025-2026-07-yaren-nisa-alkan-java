package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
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
    }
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
    }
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
}
