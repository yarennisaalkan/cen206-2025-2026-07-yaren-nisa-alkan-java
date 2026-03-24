/**
 * @file App.java
 * @brief Application entry point for the Personal Career Tracker console application.
 */
package com.careertracker;

import com.careertracker.config.StorageConfig;
import com.careertracker.model.BaseEntity;
import com.careertracker.model.CareerMilestone;
import com.careertracker.model.InterviewNote;
import com.careertracker.model.JobApplication;
import com.careertracker.model.Skill;
import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import com.careertracker.repository.RepositoryFactory;
import com.careertracker.service.CareerMilestoneService;
import com.careertracker.service.InterviewNoteService;
import com.careertracker.service.JobApplicationService;
import com.careertracker.service.SkillService;
import com.careertracker.service.UserService;
import com.careertracker.ui.AuthMenu;
import com.careertracker.ui.ConsoleHelper;
import com.careertracker.ui.JLineMenuNavigator;
import com.careertracker.ui.MainMenu;
import com.careertracker.ui.MenuNavigator;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application entry point for Personal Career Tracker.
 *
 * <p>Bootstraps all services using the active storage backend
 * and launches the authentication and main console menus.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public final class App {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(App.class);

  /**
   * Functional interface for creating entity repositories.
   *
   * <p>Package-private to allow injection of a failing factory in unit tests,
   * enabling coverage of the {@link RepositoryException} error path.</p>
   */
  @FunctionalInterface
  interface RepoFactory {
    /**
     * Creates a repository for the given entity class.
     *
     * @param <T>         entity type extending {@link BaseEntity}
     * @param entityClass the entity class
     * @return the created {@link IRepository}
     * @throws RepositoryException if repository initialisation fails
     */
    <T extends BaseEntity> IRepository<T> create(Class<T> entityClass)
        throws RepositoryException;
  }

  /**
   * Functional interface for building a JLine3 {@link Terminal}.
   *
   * <p>Package-private so unit tests can inject a dumb terminal (or a failing
   * factory) without touching real system I/O.</p>
   */
  @FunctionalInterface
  interface TerminalFactory {
    /**
     * Creates and returns a JLine3 terminal.
     *
     * @return the constructed terminal
     * @throws IOException if terminal initialisation fails
     */
    Terminal create() throws IOException;
  }

  /**
   * Active repository factory — package-private so unit tests can inject a failing one.
   */
  static RepoFactory repoFactory = RepositoryFactory::create;

  /**
   * Active terminal factory — package-private so unit tests can inject a controlled terminal.
   *
   * <p>Defaults to a system terminal; falls back to {@code null} (numbered menus)
   * when the factory throws or when the terminal reports itself as dumb.</p>
   */
  static TerminalFactory terminalFactory =
      () -> TerminalBuilder.builder().system(true).build();

  /**
   * Private constructor — utility class, not instantiable.
   */
  private App() {
  }

  /**
   * Application entry point.
   *
   * <p>Attempts to create a JLine3 system terminal for arrow-key navigation.
   * Falls back to numbered-input menus when the terminal is unavailable
   * (e.g. in CI environments or when {@code TERM=dumb}).</p>
   *
   * @param args command-line arguments (unused)
   */
  public static void main(String[] args) {
    Terminal terminal = null;
    try {
      terminal = terminalFactory.create();
    } catch (IOException e) {
      LOGGER.warn("JLine3 terminal unavailable, using plain navigation: {}", e.getMessage());
    }

    MenuNavigator navigator = buildNavigator(terminal, System.out);
    try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
      run(new ConsoleHelper(scanner, System.out, navigator), System.in, System.out);
    } finally {
      closeTerminalQuietly(terminal);
    }
  }

  /**
   * Wraps an open JLine3 terminal in a {@link JLineMenuNavigator}.
   *
   * <p>Returns a {@link JLineMenuNavigator} when {@code terminal} is non-null.
   * Returns {@code null} when {@code terminal} is {@code null}, causing callers
   * to fall back to numbered-input menus.</p>
   *
   * <p>Package-private for unit testing.</p>
   *
   * @param terminal the open terminal, or {@code null}
   * @param out      output stream passed to the navigator when created
   * @return a new {@link JLineMenuNavigator}, or {@code null} when terminal is null
   */
  static MenuNavigator buildNavigator(Terminal terminal, PrintStream out) {
    if (terminal == null) {
      return null;
    }
    return new JLineMenuNavigator(terminal, out);
  }

  /**
   * Closes a JLine3 terminal, silently ignoring any {@link IOException}.
   *
   * @param terminal the terminal to close, or {@code null} (no-op)
   */
  static void closeTerminalQuietly(Terminal terminal) {
    if (terminal != null) {
      try {
        terminal.close();
      } catch (IOException e) {
        LOGGER.debug("Error closing terminal: {}", e.getMessage());
      }
    }
  }

  /**
   * Runs the application with the given console helper.
   *
   * <p>Package-private for unit testing — callers inject a {@link ConsoleHelper}
   * backed by {@link java.io.ByteArrayInputStream} and {@link java.io.ByteArrayOutputStream}.</p>
   *
   * @param helper the console helper to use for all I/O
   * @param in     the input stream (unused here, kept for signature clarity)
   * @param out    the output stream (unused here, kept for signature clarity)
   */
  static void run(ConsoleHelper helper, InputStream in, PrintStream out) {
    LOGGER.info("Starting Personal Career Tracker v1.0.0");
    helper.println(ConsoleHelper.BOLD + ConsoleHelper.CYAN
        + "╔══════════════════════════════════════╗" + ConsoleHelper.RESET);
    helper.println(ConsoleHelper.BOLD + ConsoleHelper.CYAN
        + "║   Personal Career Tracker v1.0.0    ║" + ConsoleHelper.RESET);
    helper.println(ConsoleHelper.BOLD + ConsoleHelper.CYAN
        + "║   CEN206 — OOP Term Project          ║" + ConsoleHelper.RESET);
    helper.println(ConsoleHelper.BOLD + ConsoleHelper.CYAN
        + "╚══════════════════════════════════════╝" + ConsoleHelper.RESET);
    helper.println("Active storage: " + ConsoleHelper.GREEN
        + StorageConfig.getActiveBackend() + ConsoleHelper.RESET);

    try {
      IRepository<User> userRepo = repoFactory.create(User.class);
      IRepository<JobApplication> jobRepo = repoFactory.create(JobApplication.class);
      IRepository<Skill> skillRepo = repoFactory.create(Skill.class);
      IRepository<InterviewNote> noteRepo = repoFactory.create(InterviewNote.class);
      IRepository<CareerMilestone> milestoneRepo = repoFactory.create(CareerMilestone.class);

      UserService userService = new UserService(userRepo);
      JobApplicationService jobService = new JobApplicationService(jobRepo);
      SkillService skillService = new SkillService(skillRepo);
      InterviewNoteService noteService = new InterviewNoteService(noteRepo);
      CareerMilestoneService milestoneService = new CareerMilestoneService(milestoneRepo);

      AuthMenu authMenu = new AuthMenu(helper, userService);
      boolean authenticated = authMenu.show();

      if (authenticated) {
        User user = userService.getCurrentUser();
        MainMenu mainMenu = new MainMenu(helper, user, userService,
            jobService, skillService, noteService, milestoneService);
        mainMenu.show();
      }
    } catch (RepositoryException e) {
      helper.printError("Failed to initialize storage: " + e.getMessage());
      LOGGER.error("Fatal startup error", e);
    }

    helper.println(ConsoleHelper.CYAN + "\nGoodbye!" + ConsoleHelper.RESET);
  }
}
