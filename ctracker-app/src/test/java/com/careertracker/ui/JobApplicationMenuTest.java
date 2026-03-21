package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.model.BaseEntity;
import com.careertracker.model.JobApplication;
import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import com.careertracker.service.JobApplicationService;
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
 * Unit tests for {@link JobApplicationMenu}.
 *
 * <p>Uses injectable {@link ConsoleHelper} and in-memory repositories to achieve
 * 100 % instruction and branch coverage without touching the file system.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class JobApplicationMenuTest {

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

  private InMemoryRepository<JobApplication> jobRepo;
  private InMemoryRepository<User> userRepo;
  private JobApplicationService jobService;
  private UserService userService;
  private User currentUser;

  /**
   * Sets up a fresh in-memory service and a logged-in user before each test.
   */
  @BeforeEach
  void setUp() {
    jobRepo = new InMemoryRepository<>();
    userRepo = new InMemoryRepository<>();
    jobService = new JobApplicationService(jobRepo);
    userService = new UserService(userRepo);
    userService.loginAsGuest();  // guest has id=0
    currentUser = userService.getCurrentUser();
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  private JobApplicationMenu menu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new JobApplicationMenu(helper, jobService, userService);
  }

  private JobApplicationMenu menu(String input) {
    return menu(input, new ByteArrayOutputStream());
  }

  private JobApplicationMenu failingMenu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new JobApplicationMenu(helper,
        new JobApplicationService(new FailingRepository<>()), userService);
  }

  // ── show() ─────────────────────────────────────────────────────────────────

  /**
   * Tests show() with input that exercises all 5 branches and exits via Back.
   */
  @Test
  void show_allOptions_exitBack() {
    // Add an app first so the list/updateStatus/delete options have data.
    // Options: 1=Add, 2=View, 3=UpdateStatus, 4=Delete, 5=Back
    // Add: company=ACME, position=Dev, date=blank (today), status choice skipped
    // View: just lists
    // UpdateStatus: pick existing app, choose status 1=PENDING
    // Delete: pick app
    // Back: choice=5
    String input =
        "1\nACME\nDev\n\n"          // Add: company, position, date=blank
        + "2\n"                       // View
        + "3\n1\n1\n"                // UpdateStatus: id=1, status=PENDING
        + "4\n1\n"                   // Delete: id=1
        + "5\n";                      // Back
    menu(input).show();
    // no assertion needed — success if no exception thrown
  }

  // ── handleAdd() ────────────────────────────────────────────────────────────

  /**
   * Tests handleAdd with a valid date string.
   */
  @Test
  void handleAdd_withValidDate_addsSuccessfully() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // company, position, date=2025-01-15
    menu("TechCorp\nEngineer\n2025-01-15\n", out).handleAdd();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd with a blank date (defaults to today).
   */
  @Test
  void handleAdd_withBlankDate_usesToday() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("Google\nSWE\n\n", out).handleAdd();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd with an invalid date string (defaults to today).
   */
  @Test
  void handleAdd_withInvalidDate_usesToday() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("Meta\nDev\nnotadate\n", out).handleAdd();
    assertTrue(out.toString().contains("[INFO]")); // "Invalid date"
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd when the service throws ServiceException.
   */
  @Test
  void handleAdd_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("BrokenCo\nDev\n\n", out).handleAdd();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleList() ───────────────────────────────────────────────────────────

  /**
   * Tests handleList shows "no applications" when the list is empty.
   */
  @Test
  void handleList_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleList displays applications when the list is non-empty.
   */
  @Test
  void handleList_nonEmpty_displaysApps() throws Exception {
    jobService.add(new JobApplication("ACME", "Dev", LocalDate.now(), currentUser.getId()));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("ACME"));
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

  // ── handleUpdateStatus() ───────────────────────────────────────────────────

  /**
   * Tests handleUpdateStatus shows "no applications" when the list is empty.
   */
  @Test
  void handleUpdateStatus_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleUpdateStatus();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleUpdateStatus updates status successfully when apps exist.
   */
  @Test
  void handleUpdateStatus_success() throws Exception {
    jobService.add(new JobApplication("ACME", "Dev", LocalDate.now(), currentUser.getId()));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // id=1, status choice=2 (INTERVIEW_SCHEDULED)
    menu("1\n2\n", out).handleUpdateStatus();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleUpdateStatus when the repository fails.
   */
  @Test
  void handleUpdateStatus_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("1\n1\n", out).handleUpdateStatus();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleDelete() ─────────────────────────────────────────────────────────

  /**
   * Tests handleDelete removes an existing application.
   */
  @Test
  void handleDelete_success() throws Exception {
    jobService.add(new JobApplication("ACME", "Dev", LocalDate.now(), currentUser.getId()));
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
    LocalDate result = menu("").parseDate("2025-06-15");
    assertEquals(LocalDate.of(2025, 6, 15), result);
  }

  /**
   * Tests parseDate with an invalid string returns today.
   */
  @Test
  void parseDate_invalidDate_returnsToday() {
    LocalDate today = LocalDate.now();
    LocalDate result = menu("").parseDate("not-a-date");
    assertEquals(today, result);
    assertNotNull(result);
  }
}
