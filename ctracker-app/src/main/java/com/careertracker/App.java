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
import com.careertracker.ui.RawInputMenuNavigator;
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
   * Functional interface for building a {@link RawInputMenuNavigator}.
   *
   * <p>Package-private so unit tests can inject a mock navigator without
   * requiring a real Windows console handle.</p>
   */
  @FunctionalInterface
  interface RawNavFactory {
    /**
     * Creates and returns a raw-input menu navigator.
     *
     * @param in  input stream for raw keystrokes
     * @param out output stream for menu rendering
     * @return the constructed navigator
     * @throws IOException if a raw console is not available
     */
    MenuNavigator create(InputStream in, PrintStream out) throws IOException;
  }

  /**
   * Active repository factory — package-private so unit tests can inject a failing one.
   */
  static RepoFactory repoFactory = RepositoryFactory::create;

  /**
   * Active terminal factory — package-private so unit tests can inject a controlled terminal.
   *
   * <p>Defaults to a system terminal built with JANSI enabled ({@code jansi(true)}) for
   * proper raw-mode and ANSI-escape handling on Windows.  If terminal creation fails
   * (e.g. in headless CI), an {@link IOException} is thrown and caught in {@link #main},
   * causing the application to fall back to plain numbered-input menus.  If the created
   * terminal is a dumb (line-buffered) terminal, {@link #buildNavigator} detects this and
   * returns {@code null}, triggering the same numbered-menu fallback path.</p>
   */
  static TerminalFactory terminalFactory =
      () -> TerminalBuilder.builder().system(true).jansi(true).build();

  /**
   * Active raw-console navigator factory — package-private so unit tests can inject a
   * mock navigator without a real Windows console.
   *
   * <p>Defaults to {@link RawInputMenuNavigator#forSystem} which uses the Windows
   * Console API via JNA.  If the factory throws {@link IOException} (non-Windows,
   * JNA unavailable, or input is a pipe), {@link #buildRawNavigator} catches it
   * and returns {@code null}, triggering the plain numbered-menu fallback.</p>
   */
  static RawNavFactory rawNavFactory = RawInputMenuNavigator::forSystem;

  /**
   * Private constructor — utility class, not instantiable.
   */
  private App() {
  }

  /**
   * Application entry point.
   *
   * <p>Navigation priority:</p>
   * <ol>
   *   <li>Windows raw console via JNA — arrow-key navigation via
   *       {@link RawInputMenuNavigator} (preferred on Windows cmd.exe; JLine3+JANSI
   *       creates a non-dumb terminal there but still cannot deliver per-keystroke
   *       reads reliably)</li>
   *   <li>JLine3 system terminal — arrow-key navigation via {@link JLineMenuNavigator}
   *       (used when JNA raw mode is unavailable, e.g. non-Windows or piped stdin)</li>
   *   <li>Plain numbered-input menus — when neither raw-mode approach is available</li>
   * </ol>
   *
   * <p>Both {@link IOException} (provider-level failure) and
   * {@link IllegalStateException} (thrown by JLine3 when no real terminal
   * provider is available) are caught and treated as a signal to try the next
   * fallback.</p>
   *
   * @param args command-line arguments (unused)
   */
  public static void main(String[] args) {
    Terminal terminal = null;
    try {
      terminal = terminalFactory.create();
    } catch (IOException | IllegalStateException e) {
      LOGGER.warn("JLine3 terminal unavailable, using plain navigation: {}", e.getMessage());
    }

    MenuNavigator navigator = buildRawNavigator(System.in, System.out);
    if (navigator == null) {
      navigator = buildNavigator(terminal, System.out);
    }
    try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
      run(new ConsoleHelper(scanner, System.out, navigator), System.in, System.out);
    } finally {
      closeTerminalQuietly(terminal);
    }
  }

  /**
   * Wraps an open JLine3 terminal in a {@link JLineMenuNavigator}, or returns
   * {@code null} when the terminal cannot support raw-mode key reading.
   *
   * <p>Returns {@code null} in any of the following situations, causing callers
   * to fall back to plain numbered-input menus via
   * {@link ConsoleHelper#readChoice}:</p>
   * <ul>
   *   <li>{@code terminal} is {@code null} — creation failed earlier</li>
   *   <li>terminal type is {@link Terminal#TYPE_DUMB} ({@code "dumb"}) — line-buffered
   *       I/O, no raw-mode support (typical for Windows cmd.exe when JNA is
   *       unavailable)</li>
   *   <li>terminal type is {@link Terminal#TYPE_DUMB_COLOR} ({@code "dumb-color"}) —
   *       same limitation, ANSI colours only</li>
   * </ul>
   *
   * <p>Package-private for unit testing.</p>
   *
   * @param terminal the open terminal, or {@code null}
   * @param out      output stream passed to the navigator when created
   * @return a new {@link JLineMenuNavigator}, or {@code null} when the terminal
   *         is absent or operates in dumb (line-buffered) mode
   */
  static MenuNavigator buildNavigator(Terminal terminal, PrintStream out) {
    if (terminal == null) {
      return null;
    }
    // Dumb terminals use line-buffered I/O and cannot support per-keystroke
    // raw reads.  Fall back to plain numbered menus so arrow-key sequences
    // are never left half-read in the input buffer.
    String type = terminal.getType();
    if (Terminal.TYPE_DUMB.equals(type) || Terminal.TYPE_DUMB_COLOR.equals(type)) {
      return null;
    }
    return new JLineMenuNavigator(terminal, out);
  }

  /**
   * Attempts to create a {@link RawInputMenuNavigator} backed by the Windows
   * Console API via JNA.
   *
   * <p>Returns {@code null} when raw console input is not available — for
   * example, when running on a non-Windows OS, when JNA's {@code kernel32.dll}
   * binding cannot be loaded, or when {@link System#in} is not connected to a
   * real console (e.g. a pipe or redirected file).  In all such cases the
   * caller falls back to plain numbered-input menus.</p>
   *
   * <p>Package-private for unit testing.</p>
   *
   * @param in  input stream passed to the navigator (typically {@link System#in})
   * @param out output stream passed to the navigator (typically {@link System#out})
   * @return a new {@link RawInputMenuNavigator}, or {@code null} if unavailable
   */
  static MenuNavigator buildRawNavigator(InputStream in, PrintStream out) {
    try {
      return rawNavFactory.create(in, out);
    } catch (IOException e) {
      LOGGER.debug("Raw console input not available: {}", e.getMessage());
      return null;
    }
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
