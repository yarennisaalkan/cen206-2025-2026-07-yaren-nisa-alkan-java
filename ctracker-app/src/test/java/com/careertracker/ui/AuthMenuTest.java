package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.model.BaseEntity;
import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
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
 * Unit tests for {@link AuthMenu}.
 *
 * <p>Uses injectable {@link ConsoleHelper} backed by byte streams to simulate
 * user input and capture output, achieving 100 % instruction and branch coverage.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class AuthMenuTest {

  // ── in-memory repository ────────────────────────────────────────────────────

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

  // ── fixtures ────────────────────────────────────────────────────────────────

  private InMemoryRepository<User> repo;
  private UserService userService;

  /**
   * Prepares a fresh in-memory user service before each test.
   */
  @BeforeEach
  void setUp() {
    repo = new InMemoryRepository<>();
    userService = new UserService(repo);
  }

  // ── helpers ─────────────────────────────────────────────────────────────────

  private AuthMenu authMenu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new AuthMenu(helper, userService);
  }

  private AuthMenu authMenu(String input) {
    return authMenu(input, new ByteArrayOutputStream());
  }

  // ── show() ──────────────────────────────────────────────────────────────────

  /**
   * Tests that choosing Exit (option 4) returns false.
   */
  @Test
  void show_exit_returnsFalse() {
    assertFalse(authMenu("4\n").show());
  }

  /**
   * Tests that choosing Guest (option 3) returns true.
   */
  @Test
  void show_guestMode_returnsTrue() {
    assertTrue(authMenu("3\n").show());
  }

  /**
   * Tests login success: register first, then login succeeds → returns true.
   */
  @Test
  void show_loginSuccess_returnsTrue() throws Exception {
    // pre-register a user in the repo
    userService.register("alice", "pass123", "alice@test.com");
    // input: choice=1 (Login), username=alice, password=pass123
    boolean result = authMenu("1\nalice\npass123\n").show();
    assertTrue(result);
  }

  /**
   * Tests login failure: bad credentials → error shown, then Exit.
   */
  @Test
  void show_loginFailure_showsErrorThenExit() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // input: choice=1 (Login), bad credentials, then choice=4 (Exit)
    boolean result = authMenu("1\nnobody\nwrong\n4\n", out).show();
    assertFalse(result);
    assertTrue(out.toString().contains("[ERROR]"));
  }

  /**
   * Tests register flow: registers successfully, then exits.
   * Covers the doRegister success path.
   */
  @Test
  void show_register_successThenExit() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // choice=2 (Register): username, password, email → then choice=4 (Exit)
    boolean result = authMenu("2\nbob\nsecret\nbob@test.com\n4\n", out).show();
    assertFalse(result);
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests register failure (duplicate username) → error shown, then Exit.
   * Covers the doRegister exception path.
   */
  @Test
  void show_registerDuplicate_showsError() throws Exception {
    userService.register("alice", "pass", "");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // choice=2 (Register): same username → ServiceException → then choice=4 (Exit)
    boolean result = authMenu("2\nalice\npass\n\n4\n", out).show();
    assertFalse(result);
    assertTrue(out.toString().contains("[ERROR]"));
  }

  /**
   * Tests login with a repository that always fails.
   * Covers the ServiceException path from RepositoryException propagation.
   */
  @Test
  void show_loginRepoFail_showsError() {
    UserService failingService = new UserService(new FailingRepository<>());
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream("1\nuser\npass\n4\n".getBytes())),
        new PrintStream(out));
    AuthMenu menu = new AuthMenu(helper, failingService);
    boolean result = menu.show();
    assertFalse(result);
    assertTrue(out.toString().contains("[ERROR]"));
  }
}
