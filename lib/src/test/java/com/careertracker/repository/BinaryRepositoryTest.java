package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.JobApplication;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link BinaryRepository}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class BinaryRepositoryTest {

  /** Repository under test. */
  private BinaryRepository<JobApplication> repo;

  /**
   * Initialises the repository before each test.
   */
  @BeforeEach
  void setUp() {
    repo = new BinaryRepository<>(JobApplication.class);
  }

  /**
   * Deletes the .bin file after each test to keep tests isolated.
   */
  @AfterEach
  void tearDown() {
    File f = new File(repo.getFilePath());
    if (f.exists()) {
      f.delete();
    }
  }

  /**
   * Tests that save assigns an id and the entity can be retrieved.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void save_validEntity_assignsId() throws RepositoryException {
    JobApplication app = new JobApplication("Acme Corp", "Developer",
        LocalDate.now(), 1);
    repo.save(app);
    assertEquals(1, app.getId());
  }

  /**
   * Tests that findById returns the saved entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findById_existing_returnsEntity() throws RepositoryException {
    JobApplication app = new JobApplication("Google", "SWE", LocalDate.now(), 1);
    repo.save(app);
    JobApplication found = repo.findById(app.getId());
    assertNotNull(found);
    assertEquals("Google", found.getCompanyName());
  }

  /**
   * Tests that findById returns null for a non-existent id.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findById_nonExistent_returnsNull() throws RepositoryException {
    assertNull(repo.findById(999));
  }

  /**
   * Tests that findAll returns all saved entities.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findAll_multipleSaved_returnsAll() throws RepositoryException {
    repo.save(new JobApplication("A", "Dev", LocalDate.now(), 1));
    repo.save(new JobApplication("B", "PM", LocalDate.now(), 1));
    List<JobApplication> all = repo.findAll();
    assertEquals(2, all.size());
  }

  /**
   * Tests that update modifies the stored entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void update_existing_modifiesEntity() throws RepositoryException {
    JobApplication app = new JobApplication("Old", "Role", LocalDate.now(), 1);
    repo.save(app);
    app.setCompanyName("New");
    repo.update(app);
    assertEquals("New", repo.findById(app.getId()).getCompanyName());
  }

  /**
   * Tests that update throws for a non-existent entity.
   */
  @Test
  void update_nonExistent_throwsException() {
    JobApplication app = new JobApplication("X", "Y", LocalDate.now(), 1);
    app.setId(999);
    assertThrows(RepositoryException.class, () -> repo.update(app));
  }

  /**
   * Tests that delete removes the entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void delete_existing_removesEntity() throws RepositoryException {
    JobApplication app = new JobApplication("Del", "Role", LocalDate.now(), 1);
    repo.save(app);
    repo.delete(app.getId());
    assertNull(repo.findById(app.getId()));
  }

  /**
   * Tests that delete throws for a non-existent entity.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void delete_nonExistent_throwsException() throws RepositoryException {
    assertThrows(RepositoryException.class, () -> repo.delete(999));
  }

  /**
   * Tests that findAll returns an empty list when no data exists.
   *
   * @throws RepositoryException if storage fails
   */
  @Test
  void findAll_empty_returnsEmptyList() throws RepositoryException {
    List<JobApplication> all = repo.findAll();
    assertEquals(0, all.size());
  }

  /**
   * Saves two entities and retrieves the second by id.
   *
   * <p>Forces the stream lambda {@code e.getId() == id} to evaluate {@code false}
   * for the first entity before evaluating {@code true} for the second,
   * covering both branches of the filter predicate.</p>
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_secondOfTwoEntities_returnsCorrect() throws RepositoryException {
    JobApplication first = new JobApplication("Acme", "Dev", LocalDate.now(), 1);
    JobApplication second = new JobApplication("Beta", "PM", LocalDate.now(), 1);
    repo.save(first);
    repo.save(second);
    JobApplication found = repo.findById(second.getId());
    assertNotNull(found);
    assertEquals("Beta", found.getCompanyName());
    assertEquals("Acme", repo.findById(first.getId()).getCompanyName());
  }

  /**
   * Saves two entities and attempts to find a non-existent id.
   *
   * <p>Both entities' lambda checks evaluate to {@code false}, exercising the
   * {@code orElse(null)} path after the stream filter finds nothing.</p>
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void findById_notFoundWithTwoEntities_returnsNull() throws RepositoryException {
    repo.save(new JobApplication("A", "Dev", LocalDate.now(), 1));
    repo.save(new JobApplication("B", "PM", LocalDate.now(), 1));
    assertNull(repo.findById(999));
  }

  /**
   * Saves two entities and updates the second one.
   *
   * <p>The for-loop in {@code update()} must iterate past the first entity
   * ({@code getId() == entity.getId()} = false) before finding the second
   * ({@code getId() == entity.getId()} = true), covering the loop-continue path.</p>
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void update_secondOfTwoEntities_updatesCorrectly() throws RepositoryException {
    JobApplication first = new JobApplication("Old1", "Role1", LocalDate.now(), 1);
    JobApplication second = new JobApplication("Old2", "Role2", LocalDate.now(), 1);
    repo.save(first);
    repo.save(second);
    second.setCompanyName("New2");
    repo.update(second);
    assertEquals("New2", repo.findById(second.getId()).getCompanyName());
    assertEquals("Old1", repo.findById(first.getId()).getCompanyName());
  }

  /**
   * Saves two entities and deletes the second one.
   *
   * <p>The {@code removeIf} lambda evaluates to {@code false} for the first entity
   * (id does not match) and {@code true} for the second, covering both lambda branches.</p>
   *
   * @throws RepositoryException if the operation fails
   */
  @Test
  void delete_secondOfTwoEntities_removesCorrectly() throws RepositoryException {
    JobApplication first = new JobApplication("Keep", "Role", LocalDate.now(), 1);
    JobApplication second = new JobApplication("Remove", "Role", LocalDate.now(), 1);
    repo.save(first);
    repo.save(second);
    repo.delete(second.getId());
    assertNull(repo.findById(second.getId()));
    assertNotNull(repo.findById(first.getId()));
    assertEquals(1, repo.findAll().size());
  }
}
