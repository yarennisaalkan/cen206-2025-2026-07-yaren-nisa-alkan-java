package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.model.BaseEntity;
import com.careertracker.model.CareerMilestone;
import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import com.careertracker.service.CareerMilestoneService;
import com.careertracker.service.ServiceException;
import com.careertracker.service.UserService;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link CareerMilestoneMenu}.
 *
 * <p>Uses injectable {@link ConsoleHelper} and in-memory repositories to achieve
 * 100 % instruction and branch coverage without touching the file system.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class CareerMilestoneMenuTest {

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

  private InMemoryRepository<CareerMilestone> milestoneRepo;
  private InMemoryRepository<User> userRepo;
  private CareerMilestoneService milestoneService;
  private UserService userService;

  /**
   * Sets up fresh in-memory services with a guest user before each test.
   */
  @BeforeEach
  void setUp() {
    milestoneRepo = new InMemoryRepository<>();
    userRepo = new InMemoryRepository<>();
    milestoneService = new CareerMilestoneService(milestoneRepo);
    userService = new UserService(userRepo);
    userService.loginAsGuest();
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  private CareerMilestoneMenu menu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new CareerMilestoneMenu(helper, milestoneService, userService);
  }

  private CareerMilestoneMenu menu(String input) {
    return menu(input, new ByteArrayOutputStream());
  }

  private CareerMilestoneMenu failingMenu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new CareerMilestoneMenu(helper,
        new CareerMilestoneService(new FailingRepository<>()), userService);
  }

  // ── show() ─────────────────────────────────────────────────────────────────

  /**
   * Tests show() with all 5 menu branches exercised in sequence.
   */
  @Test
  void show_allOptions_exitBack() {
    // Add: title=Promotion, date=blank, description=blank
    // View: lists milestones
    // Update: id=1, new description
    // Delete: id=1
    // Back: choice=5
    String input =
        "1\nPromotion\n\n\n"   // Add: title + blank date + blank desc
        + "2\n"                 // View
        + "3\n1\nNew desc\n"   // Update
        + "4\n1\n"             // Delete
        + "5\n";                // Back
    menu(input).show();
    // success if no exception
  }

  // ── handleAdd() ────────────────────────────────────────────────────────────

  /**
   * Tests handleAdd with a blank date (defaults to today).
   */
  @Test
  void handleAdd_blankDate_usesToday() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("First Job\n\nGot hired!\n", out).handleAdd();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd with a valid date string.
   */
  @Test
  void handleAdd_validDate_usesDate() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("Promotion\n2024-03-15\nSenior role\n", out).handleAdd();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd with an invalid date string (falls back to today).
   */
  @Test
  void handleAdd_invalidDate_usesToday() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("Award\nbaddate\nWon award\n", out).handleAdd();
    assertTrue(out.toString().contains("[INFO]")); // "Invalid date"
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd when the service throws ServiceException.
   */
  @Test
  void handleAdd_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("Title\n\ndesc\n", out).handleAdd();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleList() ───────────────────────────────────────────────────────────

  /**
   * Tests handleList shows info when no milestones exist.
   */
  @Test
  void handleList_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleList displays milestones when the list is non-empty.
   */
  @Test
  void handleList_nonEmpty_displaysMilestones() throws ServiceException {
    milestoneService.add(new CareerMilestone("First Job", LocalDate.now(), "hired", 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("First Job"));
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
   * Tests handleUpdate shows info when no milestones exist.
   */
  @Test
  void handleUpdate_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleUpdate();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleUpdate updates the milestone when found.
   */
  @Test
  void handleUpdate_found_updatesMilestone() throws ServiceException {
    milestoneService.add(new CareerMilestone("Cert", LocalDate.now(), "old desc", 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // id=1, new description
    menu("1\nUpdated description\n", out).handleUpdate();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleUpdate shows error when milestone ID is not found.
   */
  @Test
  void handleUpdate_notFound_showsError() throws ServiceException {
    milestoneService.add(new CareerMilestone("Cert", LocalDate.now(), "desc", 0));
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
    failingMenu("1\ndesc\n", out).handleUpdate();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleDelete() ─────────────────────────────────────────────────────────

  /**
   * Tests handleDelete removes an existing milestone.
   */
  @Test
  void handleDelete_success() throws ServiceException {
    milestoneService.add(new CareerMilestone("MBA", LocalDate.now(), "degree", 0));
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

  // ── parseDate() ────────────────────────────────────────────────────────────

  /**
   * Tests parseDate with an empty string returns today.
   */
  @Test
  void parseDate_emptyString_returnsToday() {
    LocalDate today = LocalDate.now();
    LocalDate result = menu("").parseDate("");
    assertEquals(today, result);
  }

  /**
   * Tests parseDate with a valid ISO date string.
   */
  @Test
  void parseDate_validDate_returnsParsedDate() {
    LocalDate result = menu("").parseDate("2024-12-01");
    assertEquals(LocalDate.of(2024, 12, 1), result);
  }

  /**
   * Tests parseDate with an invalid date string returns today.
   */
  @Test
  void parseDate_invalidDate_returnsToday() {
    LocalDate today = LocalDate.now();
    LocalDate result = menu("").parseDate("not-valid");
    assertEquals(today, result);
    assertNotNull(result);
  }
}
