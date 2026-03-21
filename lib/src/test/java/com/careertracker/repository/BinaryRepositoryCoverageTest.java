package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import java.io.File;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Targeted coverage tests for {@link BinaryRepository} — exercises lambda branch
 * conditions that require multiple entities stored at once.
 *
 * <p>Covers:
 * <ul>
 *   <li>L80 — {@code filter(e -> e.getId() == id)} false branch in {@code findById()}</li>
 *   <li>L104 — {@code i++} execution (loop continues past non-matching entity) in
 *       {@code update()}</li>
 *   <li>L105 — {@code all.get(i).getId() == entity.getId()} false branch in
 *       {@code update()}</li>
 *   <li>L126 — {@code removeIf(e -> e.getId() == id)} false branch in
 *       {@code delete()}</li>
 * </ul>
 * </p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class BinaryRepositoryCoverageTest {

  /** Repository under test — uses Skill entities with a dedicated .bin file. */
  private BinaryRepository<Skill> repo;

  /**
   * Creates a fresh BinaryRepository before each test.
   */
  @BeforeEach
  void setUp() {
    repo = new BinaryRepository<>(Skill.class);
    // Ensure the file is absent so tests start clean
    File f = new File(repo.getFilePath());
    if (f.exists()) {
      f.delete();
    }
  }

  /**
   * Deletes the binary data file after each test.
   */
  @AfterEach
  void tearDown() {
    File f = new File(repo.getFilePath());
    if (f.exists()) {
      f.delete();
    }
  }

  /**
   * Saves two entities and retrieves the SECOND one.
   *
   * <p>With two entities [{@code id=1}, {@code id=2}], searching by id=2 forces
   * the stream lambda {@code e.getId() == id} to evaluate {@code false} for the
   * first entity before evaluating {@code true} for the second. Both lambda branches
   * are covered.</p>
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_secondOfTwo_coversLambdaFalseBranch() throws RepositoryException {
    repo.save(new Skill("Java", SkillLevel.BEGINNER, "", 1));
    repo.save(new Skill("Python", SkillLevel.EXPERT, "", 1));
    // id=1 and id=2 after two saves
    Skill found = repo.findById(2);
    assertNotNull(found);
    assertEquals("Python", found.getName());
    // Also verify id=1 returns correct (lambda true on first element)
    Skill first = repo.findById(1);
    assertNotNull(first);
    assertEquals("Java", first.getName());
  }

  /**
   * Saves two entities and finds a non-existent id.
   * Both entities' lambdas evaluate to {@code false} → {@code orElse(null)} path.
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_notFound_withTwoEntities_returnsNull() throws RepositoryException {
    repo.save(new Skill("A", SkillLevel.BEGINNER, "", 1));
    repo.save(new Skill("B", SkillLevel.BEGINNER, "", 1));
    assertNull(repo.findById(999));
  }

  /**
   * Saves two entities and updates the SECOND one.
   *
   * <p>The for-loop in {@code update()} must iterate past the first entity
   * ({@code getId() == entity.getId()} = false → covers L105 false branch + L104 i++)
   * before finding the second ({@code getId() == entity.getId()} = true).</p>
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void update_secondOfTwo_coversLoopContinueBranch() throws RepositoryException {
    Skill first = new Skill("Java", SkillLevel.BEGINNER, "", 1);
    Skill second = new Skill("Python", SkillLevel.EXPERT, "", 1);
    repo.save(first);
    repo.save(second);
    second.setName("Python3");
    repo.update(second);
    Skill retrieved = repo.findById(second.getId());
    assertNotNull(retrieved);
    assertEquals("Python3", retrieved.getName());
    // First entity is unchanged
    assertEquals("Java", repo.findById(first.getId()).getName());
  }

  /**
   * Saves two entities and deletes the SECOND one.
   *
   * <p>The {@code removeIf} lambda evaluates to {@code false} for the first entity
   * (id doesn't match) and {@code true} for the second — covers both lambda branches
   * at L126.</p>
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void delete_secondOfTwo_coversRemoveIfLambdaFalseBranch() throws RepositoryException {
    Skill first = new Skill("Java", SkillLevel.BEGINNER, "", 1);
    Skill second = new Skill("Python", SkillLevel.EXPERT, "", 1);
    repo.save(first);
    repo.save(second);
    repo.delete(second.getId());
    assertNull(repo.findById(second.getId()));
    assertNotNull(repo.findById(first.getId()));
    assertEquals(1, repo.findAll().size());
  }
}
