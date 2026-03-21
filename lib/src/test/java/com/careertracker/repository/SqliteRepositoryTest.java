package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import java.io.File;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link SqliteRepository} using a temporary SQLite file.
 *
 * <p>Uses a file-based SQLite DB in the OS temp directory so each connection
 * sees the same data. The file is deleted after each test.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class SqliteRepositoryTest {

  /** Temp file path for the SQLite DB. */
  private static final String DB_FILE = "target/test-sqlite-skill.db";

  /** JDBC URL pointing to the temp file. */
  private static final String DB_URL = "jdbc:sqlite:" + DB_FILE;

  /** Repository under test. */
  private SqliteRepository<Skill> repo;

  /**
   * Creates a fresh SQLite database file before each test.
   *
   * @throws RepositoryException if table creation fails
   */
  @BeforeEach
  void setUp() throws RepositoryException {
    // Start fresh: delete any leftover DB file
    File f = new File(DB_FILE);
    if (f.exists()) {
      f.delete();
    }
    repo = new SqliteRepository<>(Skill.class, DB_URL);
  }

  /**
   * Deletes the SQLite file after each test.
   */
  @AfterEach
  void tearDown() {
    File f = new File(DB_FILE);
    if (f.exists()) {
      f.delete();
    }
  }

  /**
   * Tests that save assigns an auto-generated id.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void save_validEntity_assignsId() throws RepositoryException {
    Skill skill = new Skill("Java", SkillLevel.INTERMEDIATE, "Master streams", 1);
    repo.save(skill);
    assertEquals(1, skill.getId());
  }

  /**
   * Tests that findById returns the saved entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findById_existing_returnsEntity() throws RepositoryException {
    Skill skill = new Skill("Python", SkillLevel.BEGINNER, "Learn basics", 1);
    repo.save(skill);
    Skill found = repo.findById(skill.getId());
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
   * Tests that findAll returns all saved entities.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findAll_multiple_returnsAll() throws RepositoryException {
    repo.save(new Skill("A", SkillLevel.BEGINNER, "", 1));
    repo.save(new Skill("B", SkillLevel.EXPERT, "", 1));
    List<Skill> all = repo.findAll();
    assertEquals(2, all.size());
  }

  /**
   * Tests that update modifies the stored entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void update_existing_modifiesEntity() throws RepositoryException {
    Skill skill = new Skill("C++", SkillLevel.BEGINNER, "Old goal", 1);
    repo.save(skill);
    skill.setLevel(SkillLevel.EXPERT);
    repo.update(skill);
    Skill updated = repo.findById(skill.getId());
    assertNotNull(updated);
  }

  /**
   * Tests that update throws for non-existent entity.
   */
  @Test
  void update_nonExistent_throwsException() {
    Skill skill = new Skill("X", SkillLevel.BEGINNER, "", 1);
    skill.setId(999);
    assertThrows(RepositoryException.class, () -> repo.update(skill));
  }

  /**
   * Tests that delete removes the entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void delete_existing_removesEntity() throws RepositoryException {
    Skill skill = new Skill("Go", SkillLevel.BEGINNER, "", 1);
    repo.save(skill);
    repo.delete(skill.getId());
    assertNull(repo.findById(skill.getId()));
  }

  /**
   * Tests that delete throws for non-existent id.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void delete_nonExistent_throwsException() throws RepositoryException {
    assertThrows(RepositoryException.class, () -> repo.delete(999));
  }

  /**
   * Tests that findAll returns empty list when nothing is stored.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findAll_empty_returnsEmptyList() throws RepositoryException {
    assertEquals(0, repo.findAll().size());
  }
}
