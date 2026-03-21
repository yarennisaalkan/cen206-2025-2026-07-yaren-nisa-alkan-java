package com.careertracker;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.careertracker.ui.MenuNavigator;
import org.jline.utils.NonBlockingReader;

import com.careertracker.model.BaseEntity;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import com.careertracker.ui.ConsoleHelper;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Scanner;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the {@link App} entry-point class.
 *
 * <p>Verifies structural properties and exercises all branches of the
 * {@link App#run(ConsoleHelper, java.io.InputStream, java.io.PrintStream)} method
 * including the {@link RepositoryException} error path.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class AppTest {

  /** Saved repo factory so tests can restore it after injection. */
  private App.RepoFactory originalFactory;

  /** Saved System.in so tests can restore it. */
  private InputStream originalIn;

  /** Saved System.out so tests can restore it. */
  private PrintStream originalOut;

  /** Saved terminal factory so tests can restore it after injection. */
  private App.TerminalFactory originalTerminalFactory;

  /**
   * Saves the active repo factory, terminal factory, and standard streams before each test.
   */
  @BeforeEach
  void saveFactory() {
    originalFactory = App.repoFactory;
    originalTerminalFactory = App.terminalFactory;
    originalIn = System.in;
    originalOut = System.out;
  }

  /**
   * Restores all saved state after each test.
   */
  @AfterEach
  void restoreFactory() {
    App.repoFactory = originalFactory;
    App.terminalFactory = originalTerminalFactory;
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  // ── structural tests ────────────────────────────────────────────────────────

  /**
   * Verifies that App has a private constructor (utility class pattern).
   *
   * @throws NoSuchMethodException if constructor not found
   */
  @Test
  void constructor_isPrivate() throws NoSuchMethodException {
    Constructor<App> ctor = App.class.getDeclaredConstructor();
    assertTrue(Modifier.isPrivate(ctor.getModifiers()),
        "App constructor should be private");
  }

  /**
   * Verifies that the main method is declared and public static.
   *
   * @throws NoSuchMethodException if main not found
   */
  @Test
  void main_methodExists() throws NoSuchMethodException {
    Method main = App.class.getDeclaredMethod("main", String[].class);
    assertNotNull(main);
    assertTrue(Modifier.isPublic(main.getModifiers()));
    assertTrue(Modifier.isStatic(main.getModifiers()));
  }

  /**
   * Verifies the class is declared as final.
   */
  @Test
  void class_isFinal() {
    assertTrue(Modifier.isFinal(App.class.getModifiers()),
        "App class should be final");
  }

  // ── run() functional tests ──────────────────────────────────────────────────

  /**
   * Tests that run() with Exit choice (4) from AuthMenu follows the
   * authenticated=false path (MainMenu is NOT shown).
   */
  @Test
  void run_exitAuth_noMainMenu() {
    ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    PrintStream out = new PrintStream(outBytes);
    // Auth menu: choice 4 = Exit → run() returns without entering MainMenu
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream("4\n".getBytes())),
        out);
    App.run(helper, System.in, out);
    assertTrue(outBytes.toString().contains("Goodbye"));
  }

  /**
   * Tests that run() with Guest login (3) then Logout (6) exercises
   * the authenticated=true path (MainMenu IS shown).
   */
  @Test
  void run_guestLoginThenLogout_showsMainMenu() {
    ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    PrintStream out = new PrintStream(outBytes);
    // Auth menu: 3=Guest → MainMenu: 6=Logout
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream("3\n6\n".getBytes())),
        out);
    App.run(helper, System.in, out);
    assertTrue(outBytes.toString().contains("Goodbye"));
  }

  /**
   * Tests that run() shows an error message when repository creation fails.
   * Covers the {@link RepositoryException} catch block.
   */
  @Test
  void run_repoException_showsError() {
    App.repoFactory = new App.RepoFactory() {
      @Override
      public <T extends BaseEntity> IRepository<T> create(Class<T> cls)
          throws RepositoryException {
        throw new RepositoryException("simulated storage failure");
      }
    };
    ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    PrintStream out = new PrintStream(outBytes);
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream("".getBytes())),
        out);
    App.run(helper, System.in, out);
    assertTrue(outBytes.toString().contains("[ERROR]"));
    assertTrue(outBytes.toString().contains("simulated storage failure"));
  }

  /**
   * Tests that {@code main()} can be invoked via redirected System.in/out.
   * The terminal factory throws so navigator is null (numbered menus).
   * Covers the IOException catch path in {@code main()}.
   */
  @Test
  void main_invocable_exitViaAuthMenu() {
    App.terminalFactory = () -> { throw new IOException("no terminal in test"); };
    System.setIn(new ByteArrayInputStream("4\n".getBytes()));
    ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
    System.setOut(new PrintStream(capturedOut));
    App.main(new String[0]);
    assertTrue(capturedOut.toString().contains("Goodbye"));
  }

  // ── buildNavigator() ────────────────────────────────────────────────────────

  /**
   * Tests {@code buildNavigator} with {@code null} returns {@code null}.
   * Covers the {@code terminal == null} true branch.
   */
  @Test
  void buildNavigator_null_returnsNull() {
    assertNull(App.buildNavigator(null, System.out));
  }

  /**
   * Tests {@code buildNavigator} with a real terminal returns a
   * {@link com.careertracker.ui.JLineMenuNavigator}.
   * Covers the {@code terminal != null} true branch.
   */
  @Test
  void buildNavigator_withTerminal_returnsJLineNavigator() throws IOException {
    // PipedInputStream with open write end: background reader blocks (not spins)
    // so terminal.close() → PipedInputStream.close() unblocks it quickly.
    PipedOutputStream pos = new PipedOutputStream();
    PipedInputStream pis = new PipedInputStream(pos);
    Terminal terminal = TerminalBuilder.builder()
        .dumb(true)
        .streams(pis, new ByteArrayOutputStream())
        .build();
    MenuNavigator nav = App.buildNavigator(terminal, System.out);
    assertTrue(nav instanceof com.careertracker.ui.JLineMenuNavigator);
    pos.close(); // unblock the background reader before closing terminal
    App.closeTerminalQuietly(terminal);
  }

  // ── closeTerminalQuietly() ──────────────────────────────────────────────────

  /**
   * Tests {@code closeTerminalQuietly} with a null argument is a no-op.
   * Covers the {@code terminal != null} false branch.
   */
  @Test
  void closeTerminalQuietly_null_isNoOp() {
    App.closeTerminalQuietly(null); // must not throw
  }

  /**
   * Tests {@code closeTerminalQuietly} closes an open terminal without throwing.
   * Covers the {@code terminal != null} true branch and the normal close path.
   */
  @Test
  void closeTerminalQuietly_openTerminal_closesIt() throws IOException {
    PipedOutputStream pos = new PipedOutputStream();
    PipedInputStream pis = new PipedInputStream(pos);
    Terminal terminal = TerminalBuilder.builder()
        .dumb(true)
        .streams(pis, new ByteArrayOutputStream())
        .build();
    pos.close(); // unblock the background reader before closing terminal
    App.closeTerminalQuietly(terminal); // must not throw
  }

  /**
   * Tests {@code closeTerminalQuietly} when {@code terminal.close()} throws
   * {@link IOException}. Covers the {@code catch (IOException e)} branch.
   */
  @Test
  void closeTerminalQuietly_closingThrows_logsDebug() throws IOException {
    Terminal mockTerminal = mock(Terminal.class);
    doThrow(new IOException("close failed")).when(mockTerminal).close();
    App.closeTerminalQuietly(mockTerminal); // must not propagate IOException
  }

  /**
   * Executes the default {@code terminalFactory} lambda to cover its body.
   *
   * <p>In headless CI the builder throws {@link IOException} (caught below).
   * In a real terminal it creates and immediately closes a terminal.</p>
   */
  @Test
  void terminalFactory_default_lambdaIsCallable() {
    try {
      Terminal t = App.terminalFactory.create();
      App.closeTerminalQuietly(t);
    } catch (IOException e) {
      assertNotNull(e); // expected in headless environments
    }
  }

  /**
   * Exercises the {@code main()} success path where terminal creation succeeds.
   *
   * <p>A mock terminal whose reader immediately returns an up-arrow + Enter
   * sequence selects the last AuthMenu option (Exit), so the run loop exits
   * without needing any Scanner input.</p>
   */
  @Test
  void main_withMockTerminal_exercisesSuccessPath() throws IOException {
    Terminal mockTerminal = mock(Terminal.class);
    NonBlockingReader mockReader = mock(NonBlockingReader.class);
    when(mockTerminal.reader()).thenReturn(mockReader);
    // Up-arrow from option 1 wraps to last option (Exit = option 4), then Enter
    when(mockReader.read()).thenReturn(27, 91, 65, 13, -1);

    App.terminalFactory = () -> mockTerminal;
    System.setIn(new ByteArrayInputStream("".getBytes()));
    ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
    System.setOut(new PrintStream(capturedOut));
    App.main(new String[0]);
    assertTrue(capturedOut.toString().contains("Goodbye"));
  }
}
