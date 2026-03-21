package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.model.BaseEntity;
import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.service.CareerMilestoneService;
import com.careertracker.service.InterviewNoteService;
import com.careertracker.service.JobApplicationService;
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
 * Unit tests for {@link MainMenu}.
 *
 * <p>Uses a shared injectable {@link ConsoleHelper} that is propagated to all
 * sub-menus, allowing the input stream to drive the entire menu tree.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class MainMenuTest {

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

  // ── fixtures ───────────────────────────────────────────────────────────────

  private UserService userService;
  private JobApplicationService jobService;
  private SkillService skillService;
  private InterviewNoteService noteService;
  private CareerMilestoneService milestoneService;
  private User guestUser;

  /**
   * Sets up all in-memory services and logs in as guest before each test.
   */
  @BeforeEach
  void setUp() {
    userService = new UserService(new InMemoryRepository<>());
    jobService = new JobApplicationService(new InMemoryRepository<>());
    skillService = new SkillService(new InMemoryRepository<>());
    noteService = new InterviewNoteService(new InMemoryRepository<>());
    milestoneService = new CareerMilestoneService(new InMemoryRepository<>());
    userService.loginAsGuest();
    guestUser = userService.getCurrentUser();
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  private MainMenu mainMenu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new MainMenu(helper, guestUser, userService,
        jobService, skillService, noteService, milestoneService);
  }

  // ── show() ─────────────────────────────────────────────────────────────────

  /**
   * Tests show() exercises all 6 branches then exits via Logout.
   *
   * <p>Each sub-menu's "Back" option (5) is chosen immediately after entering
   * the sub-menu, then the main menu proceeds to the next option.</p>
   */
  @Test
  void show_allOptions_logoutAtEnd() {
    // 1=Job Apps → Back(5) | 2=Skills → Back(5) | 3=Notes → Back(5)
    // | 4=Milestones → Back(5) | 5=Settings → Back(5) | 6=Logout
    String input = "1\n5\n"    // Job Applications → Back
        + "2\n5\n"              // Skill Development → Back
        + "3\n5\n"              // Interview Notes → Back
        + "4\n5\n"              // Career Milestones → Back
        + "5\n5\n"              // Settings → Back
        + "6\n";                // Logout
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    mainMenu(input, out).show();
    assertTrue(out.toString().contains("[OK]")); // "Logged out successfully"
  }

  /**
   * Tests show() with immediate logout (choice=6).
   */
  @Test
  void show_immediateLogout_returnsSuccessMessage() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    mainMenu("6\n", out).show();
    assertTrue(out.toString().contains("Logged out"));
  }
}
