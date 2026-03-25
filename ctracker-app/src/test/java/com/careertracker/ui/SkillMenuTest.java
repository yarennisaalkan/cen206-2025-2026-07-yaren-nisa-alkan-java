package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.model.BaseEntity;
import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import com.careertracker.service.ServiceException;
import com.careertracker.service.SkillService;
import com.careertracker.service.UserService;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link SkillMenu}.
 *
 * <p>Uses injectable {@link ConsoleHelper} and in-memory repositories to achieve
 * 100 % instruction and branch coverage without touching the file system.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class SkillMenuTest {

  // ── in-memory repository ───────────────────────────────────────────────────

  private static class InMemoryRepository<T extends BaseEntity> implements IRepository<T> {
    private final List<T> data = new ArrayList<>();
    private int nextId = 1;

    @Override
    public void save(T entity) {
      entity.setId(nextId++);
      data.add(entity);
    }

    @Override
    public T findById(int id) {
      return data.stream().filter(e -> e.getId() == id).findFirst().orElse(null);
    }

    @Override
    public List<T> findAll() {
      return new ArrayList<>(data);
    }

    @Override
    public void update(T entity) {
      for (int i = 0; i < data.size(); i++) {
        if (data.get(i).getId() == entity.getId()) {
          data.set(i, entity);
          return;
        }
      }
    }

    @Override
    public void delete(int id) {
      data.removeIf(e -> e.getId() == id);
    }
  }

  private static class FailingRepository<T extends BaseEntity> implements IRepository<T> {
    @Override
    public void save(T e) throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public T findById(int id) throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public List<T> findAll() throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public void update(T e) throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public void delete(int id) throws RepositoryException {
      throw new RepositoryException("fail");
    }
  }

  // ── fixtures ───────────────────────────────────────────────────────────────

  private InMemoryRepository<Skill> skillRepo;
  private InMemoryRepository<User> userRepo;
  private SkillService skillService;
  private UserService userService;

  /**
   * Prepares fresh in-memory services with a guest user before each test.
   */
  @BeforeEach
  void setUp() {
    skillRepo = new InMemoryRepository<>();
    userRepo = new InMemoryRepository<>();
    skillService = new SkillService(skillRepo);
    userService = new UserService(userRepo);
    userService.loginAsGuest();
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  private SkillMenu menu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new SkillMenu(helper, skillService, userService);
  }

  private SkillMenu menu(String input) {
    return menu(input, new ByteArrayOutputStream());
  }

  private SkillMenu failingMenu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new SkillMenu(helper, new SkillService(new FailingRepository<>()), userService);
  }

  // ── show() ─────────────────────────────────────────────────────────────────

  /**
   * Tests show() with all 5 menu branches exercised in sequence.
   */
  @Test
  void show_allOptions_exitBack() {
    // Add: name=Java, level=1 (BEGINNER), goal=empty
    // View: shows the Java skill
    // Update: id=1, new level=2 (INTERMEDIATE)
    // Delete: id=1
    // Back: choice=5
    String input =
        "1\nJava\n1\n\n"   // Add
        + "2\n"             // View
        + "3\n1\n2\n"      // Update: id=1, level=INTERMEDIATE
        + "4\n1\n"         // Delete
        + "5\n";            // Back
    menu(input).show();
    // success if no exception
  }

  // ── handleAdd() ────────────────────────────────────────────────────────────

  /**
   * Tests handleAdd with a valid skill name and level.
   */
  @Test
  void handleAdd_success() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // name=Java, level=1 (BEGINNER), goal=blank
    menu("Java\n1\n\n", out).handleAdd();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd when the service throws ServiceException.
   */
  @Test
  void handleAdd_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("Java\n1\n\n", out).handleAdd();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleList() ───────────────────────────────────────────────────────────

  /**
   * Tests handleList shows info when no skills exist.
   */
  @Test
  void handleList_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleList displays skills when the list is non-empty.
   */
  @Test
  void handleList_nonEmpty_displaysSkills() throws ServiceException {
    skillService.add(new Skill("Python", SkillLevel.EXPERT, "master it", 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("Python"));
  }

  /**
   * Tests handleList when the repository fails.
   */
  @Test
  void handleList_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("", out).handleList();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleUpdate() ─────────────────────────────────────────────────────────

  /**
   * Tests handleUpdate shows info when no skills exist.
   */
  @Test
  void handleUpdate_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleUpdate();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleUpdate updates the skill level when found.
   */
  @Test
  void handleUpdate_found_updatesLevel() throws ServiceException {
    skillService.add(new Skill("Java", SkillLevel.BEGINNER, "", 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // id=1, new level=3 (EXPERT)
    menu("1\n3\n", out).handleUpdate();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleUpdate shows error when skill ID is not found.
   */
  @Test
  void handleUpdate_notFound_showsError() throws ServiceException {
    skillService.add(new Skill("Java", SkillLevel.BEGINNER, "", 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // id=999 does not exist
    menu("999\n", out).handleUpdate();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  /**
   * Tests handleUpdate when the repository fails.
   */
  @Test
  void handleUpdate_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // FailingRepository.findAll() throws, triggering the catch
    failingMenu("1\n1\n", out).handleUpdate();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleDelete() ─────────────────────────────────────────────────────────

  /**
   * Tests handleDelete removes an existing skill.
   */
  @Test
  void handleDelete_success() throws ServiceException {
    skillService.add(new Skill("Go", SkillLevel.INTERMEDIATE, "", 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("1\n", out).handleDelete();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleDelete when the repository fails.
   */
  @Test
  void handleDelete_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("1\n", out).handleDelete();
    assertTrue(out.toString().contains("[ERROR]"));
  }
}
