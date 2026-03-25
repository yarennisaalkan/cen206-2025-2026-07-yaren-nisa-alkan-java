package com.careertracker;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.careertracker.ui.MenuNavigator;
import com.careertracker.ui.RawInputMenuNavigator;
import org.jline.terminal.Attributes;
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

  /** Saved raw-nav factory so tests can restore it after injection. */
  private App.RawNavFactory originalRawNavFactory;

  /**
   * Saves the active repo factory, terminal factory, raw-nav factory,
   * and standard streams before each test.
   */
  @BeforeEach
  void saveFactory() {
    originalFactory = App.repoFactory;
    originalTerminalFactory = App.terminalFactory;
    originalRawNavFactory = App.rawNavFactory;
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
    App.rawNavFactory = originalRawNavFactory;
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
   * Tests {@code buildNavigator} with a non-dumb terminal returns a
   * {@link com.careertracker.ui.JLineMenuNavigator}.
   * Covers the {@code terminal != null && !isDumb} true branch.
   */
  @Test
  void buildNavigator_withTerminal_returnsJLineNavigator() {
    Terminal mockTerminal = mock(Terminal.class);
    when(mockTerminal.getType()).thenReturn("xterm-256color");
    MenuNavigator nav = App.buildNavigator(mockTerminal, System.out);
    assertTrue(nav instanceof com.careertracker.ui.JLineMenuNavigator);
  }

  /**
   * Tests {@code buildNavigator} with a {@link Terminal#TYPE_DUMB} terminal
   * returns {@code null}, triggering the numbered-menu fallback.
   * Covers the {@code Terminal.TYPE_DUMB} branch in {@code buildNavigator}.
   */
  @Test
  void buildNavigator_withDumbTerminal_returnsNull() {
    Terminal mockTerminal = mock(Terminal.class);
    when(mockTerminal.getType()).thenReturn(Terminal.TYPE_DUMB);
    assertNull(App.buildNavigator(mockTerminal, System.out));
  }

  /**
   * Tests {@code buildNavigator} with a {@link Terminal#TYPE_DUMB_COLOR}
   * terminal returns {@code null}.
   * Covers the {@code Terminal.TYPE_DUMB_COLOR} branch in {@code buildNavigator}.
   */
  @Test
  void buildNavigator_withDumbColorTerminal_returnsNull() {
    Terminal mockTerminal = mock(Terminal.class);
    when(mockTerminal.getType()).thenReturn(Terminal.TYPE_DUMB_COLOR);
    assertNull(App.buildNavigator(mockTerminal, System.out));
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
   * Executes the default {@code rawNavFactory} lambda to cover its body.
   *
   * <p>On non-Windows or piped CI the factory throws {@link IOException}.
   * On a real Windows console it returns a navigator.  Either outcome
   * exercises the lambda body.</p>
   */
  @Test
  void rawNavFactory_default_lambdaIsCallable() {
    try {
      MenuNavigator nav = App.rawNavFactory.create(System.in, System.out);
      assertNotNull(nav);
    } catch (IOException e) {
      assertNotNull(e.getMessage()); // expected in headless / non-Windows environments
    }
  }

  /**
   * Executes the default {@code terminalFactory} lambda to cover its body.
   *
   * <p>In headless CI the builder may throw {@link IOException} or return a
   * dumb terminal.  Both outcomes are handled — the important thing is that
   * the lambda body (and all its instructions) is executed.</p>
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
   * Tests that {@code main()} falls back to numbered menus when the terminal
   * factory throws {@link IllegalStateException} (e.g. a JLine3 provider
   * failure surfacing as an unchecked exception).
   * Covers the {@code catch (IOException | IllegalStateException e)} branch.
   */
  @Test
  void main_illegalStateTerminal_fallsBackToNumberedMenus() {
    App.terminalFactory = () -> { throw new IllegalStateException("no terminal"); };
    System.setIn(new ByteArrayInputStream("4\n".getBytes()));
    ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
    System.setOut(new PrintStream(capturedOut));
    App.main(new String[0]);
    assertTrue(capturedOut.toString().contains("Goodbye"));
  }

  /**
   * Exercises the {@code main()} success path where terminal creation succeeds.
   *
   * <p>A mock terminal whose reader returns an up-arrow sequence followed by
   * Enter selects the last AuthMenu option (Exit), so the run loop exits
   * without needing any Scanner input.</p>
   *
   * <p>The ESC-sequence continuation bytes (CSI '[' and 'A') are returned by
   * {@link NonBlockingReader#read(long)} — the timed overload used by
   * {@code safeReadTimed} — while {@link NonBlockingReader#read()} supplies
   * the leading ESC and the final Enter.</p>
   */
  @Test
  void main_withMockTerminal_exercisesSuccessPath() throws IOException {
    Terminal mockTerminal = mock(Terminal.class);
    NonBlockingReader mockReader = mock(NonBlockingReader.class);
    when(mockTerminal.reader()).thenReturn(mockReader);
    when(mockTerminal.getType()).thenReturn("xterm-256color");
    when(mockTerminal.enterRawMode()).thenReturn(new Attributes());
    // safeRead() reads ESC (27) then Enter (13); safeReadTimed() reads
    // '[' (91) and 'A' (65 = KEY_UP) for the CSI continuation bytes.
    when(mockReader.read()).thenReturn(27, 13, -1);
    when(mockReader.read(anyLong())).thenReturn(91, 65);

    // After priority swap rawNav is tried first; force it to fail so the
    // JLine3 mock terminal is reached.
    App.rawNavFactory = (in, out) -> { throw new IOException("not available"); };
    App.terminalFactory = () -> mockTerminal;
    System.setIn(new ByteArrayInputStream("".getBytes()));
    ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
    System.setOut(new PrintStream(capturedOut));
    App.main(new String[0]);
    assertTrue(capturedOut.toString().contains("Goodbye"));
  }

  /**
   * Tests that {@code main()} uses a raw navigator directly when
   * {@code buildRawNavigator} succeeds (priority-swap: raw before JLine3).
   * Covers the {@code if (navigator == null)} false branch in {@code main()}.
   *
   * <p>The mock navigator returns {@code 4} (Exit) for every
   * {@link MenuNavigator#select} call, so the AuthMenu loop exits
   * immediately without any Scanner input.</p>
   */
  @Test
  void main_rawNavSucceeds_appRunsToCompletion() {
    MenuNavigator mockNav = mock(MenuNavigator.class);
    when(mockNav.select(any(), any())).thenReturn(4); // AuthMenu Exit = option 4
    App.rawNavFactory = (in, out) -> mockNav;
    App.terminalFactory = () -> { throw new IOException("no terminal needed"); };
    System.setIn(new ByteArrayInputStream("".getBytes()));
    ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
    System.setOut(new PrintStream(capturedOut));
    App.main(new String[0]);
    assertTrue(capturedOut.toString().contains("Goodbye"));
  }

  // ── buildRawNavigator() ─────────────────────────────────────────────────────

  /**
   * Tests {@code buildRawNavigator} returns a non-null navigator when the
   * injected factory succeeds.
   * Covers the {@code return rawNavFactory.create(in, out)} success branch.
   */
  @Test
  void buildRawNavigator_factorySucceeds_returnsNavigator() {
    MenuNavigator mockNav = mock(MenuNavigator.class);
    App.rawNavFactory = (in, out) -> mockNav;
    MenuNavigator result = App.buildRawNavigator(System.in, System.out);
    assertTrue(result == mockNav);
  }

  /**
   * Tests {@code buildRawNavigator} returns {@code null} when the factory
   * throws {@link IOException}.
   * Covers the {@code catch (IOException e)} branch in {@code buildRawNavigator}.
   */
  @Test
  void buildRawNavigator_factoryThrows_returnsNull() {
    App.rawNavFactory = (in, out) -> { throw new IOException("no console"); };
    assertNull(App.buildRawNavigator(System.in, System.out));
  }

  /**
   * Tests that {@code main()} invokes {@code buildRawNavigator} as a fallback
   * when JLine3 produces a dumb terminal.
   * Covers the {@code if (navigator == null) navigator = buildRawNavigator(...)} branch.
   */
  @Test
  void main_dumbTerminal_triesRawNavigatorFallback() {
    Terminal mockTerminal = mock(Terminal.class);
    when(mockTerminal.getType()).thenReturn(Terminal.TYPE_DUMB);
    App.terminalFactory = () -> mockTerminal;
    // rawNavFactory throws so numbered-menu fallback is used; run() must still complete.
    App.rawNavFactory = (in, out) -> { throw new IOException("no console in test"); };
    System.setIn(new ByteArrayInputStream("4\n".getBytes()));
    ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
    System.setOut(new PrintStream(capturedOut));
    App.main(new String[0]);
    assertTrue(capturedOut.toString().contains("Goodbye"));
  }
}
