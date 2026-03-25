/**
 * @file RawInputMenuNavigator.java
 * @brief MenuNavigator that reads raw keystrokes directly from an InputStream.
 */
package com.careertracker.ui;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * MenuNavigator that reads raw keystrokes from an {@link InputStream}.
 *
 * <p>On Windows, enables raw console input by calling the Windows Console API
 * (Kernel32) via JNA to disable line-buffering ({@code ENABLE_LINE_INPUT}) and
 * enable virtual terminal input ({@code ENABLE_VIRTUAL_TERMINAL_INPUT}).  This
 * causes arrow keys to be delivered as ANSI ESC-sequences ({@code ESC [ A/B})
 * through {@link System#in} instead of requiring a JLine3 terminal provider.</p>
 *
 * <p>The original console mode is restored after every call to
 * {@link #select(String, String[])}.</p>
 *
 * <p>Supported keys:</p>
 * <ul>
 *   <li>&#8593; (ESC [ A) — move selection up, wraps to last option</li>
 *   <li>&#8595; (ESC [ B) — move selection down, wraps to first option</li>
 *   <li>Tab (0x09) — advance selection downward, wraps to first option</li>
 *   <li>1–9 — jump directly to that option and confirm immediately</li>
 *   <li>Enter (CR, 0x0D) or LF (0x0A) — confirm selection</li>
 * </ul>
 *
 * <p>If raw mode cannot be enabled (non-Windows, JNA unavailable, or no real
 * console attached), the factory method {@link #forSystem} throws
 * {@link IOException} and the caller should fall back to plain numbered-input
 * menus.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class RawInputMenuNavigator implements MenuNavigator {

  // ── Key codes ───────────────────────────────────────────────────────────

  /** ASCII ESC — first byte of an ANSI CSI escape sequence. */
  static final int KEY_ESC = 27;

  /** ASCII '[' — second byte of an ANSI CSI escape sequence. */
  static final int KEY_BRACKET = 91;

  /** ANSI parameter byte for cursor-up (↑ arrow key). */
  static final int KEY_UP = 65;

  /** ANSI parameter byte for cursor-down (↓ arrow key). */
  static final int KEY_DOWN = 66;

  /** ASCII CR (carriage return) — Enter on most terminals. */
  static final int KEY_ENTER = 13;

  /** ASCII LF (line feed) — Enter on some terminals / piped input. */
  static final int KEY_LF = 10;

  /** ASCII HT (horizontal tab). */
  static final int KEY_TAB = 9;

  /** Minimum digit character that triggers direct-select ('1' = 49). */
  static final int KEY_DIGIT_MIN = '1';

  /** Maximum digit character for direct-select ('9' = 57). */
  static final int KEY_DIGIT_MAX = '9';

  /**
   * Number of extra lines printed per menu frame besides the option list:
   * one blank line before the title, the title itself, one blank line after
   * the options, and the navigation-hint line.
   */
  static final int EXTRA_LINES = 4;

  /**
   * Timeout in milliseconds used when polling for ESC-sequence continuation
   * bytes.  Prevents treating every standalone ESC as the start of an
   * arrow-key sequence.
   */
  static final long ESC_TIMEOUT_MS = 50L;

  // ── Windows Console API constants ───────────────────────────────────────

  /** Windows STD_INPUT_HANDLE identifier. */
  static final int STD_INPUT_HANDLE = -10;

  /** Console mode flag: line-input (buffered until Enter). */
  static final int ENABLE_LINE_INPUT = 0x0002;

  /** Console mode flag: echo typed characters. */
  static final int ENABLE_ECHO_INPUT = 0x0004;

  /** Console mode flag: translate arrow keys to VT sequences in input. */
  static final int ENABLE_VIRTUAL_TERMINAL_INPUT = 0x0200;

  // ── JNA proxy for Windows Kernel32 Console API ──────────────────────────

  /**
   * Minimal JNA proxy for the Windows Kernel32 console-mode API.
   *
   * <p>Package-private so tests can inject a mock implementation.</p>
   */
  interface WinKernel extends Library {
    /**
     * Returns a pseudo-handle to the specified standard device.
     *
     * @param nStdHandle device identifier (e.g. {@link #STD_INPUT_HANDLE})
     * @return handle to the device, or {@code INVALID_HANDLE_VALUE} on error
     */
    Pointer GetStdHandle(int nStdHandle);

    /**
     * Retrieves the current input mode of a console handle.
     *
     * @param hConsoleHandle handle to the console input buffer
     * @param lpMode         receives the current mode flags
     * @return non-zero on success, zero on failure
     */
    int GetConsoleMode(Pointer hConsoleHandle, IntByReference lpMode);

    /**
     * Sets the input mode of a console handle.
     *
     * @param hConsoleHandle handle to the console input buffer
     * @param dwMode         new mode flags
     * @return non-zero on success, zero on failure
     */
    int SetConsoleMode(Pointer hConsoleHandle, int dwMode);

    /**
     * Retrieves the number of unread input records in the console input buffer.
     *
     * @param hConsoleHandle   handle to the console input buffer
     * @param lpNumberOfEvents receives the number of unread input records
     * @return non-zero on success, zero on failure
     */
    int GetNumberOfConsoleInputEvents(Pointer hConsoleHandle, IntByReference lpNumberOfEvents);
  }

  // ── Default JNA loader ──────────────────────────────────────────────────

  /**
   * Production JNA loader: calls {@link Native#load} to obtain a
   * {@link WinKernel} proxy backed by {@code kernel32.dll}.
   */
  static final Supplier<WinKernel> DEFAULT_LOADER =
      () -> Native.load("kernel32", WinKernel.class);

  /**
   * OS name supplier used by {@link #forSystem(InputStream, PrintStream)}.
   *
   * <p>Package-private so unit tests running on non-Windows hosts can inject
   * {@code () -> "Windows 11"} to bypass the OS check in
   * {@link #loadKernel(String, Supplier)} without relying on
   * {@code System.getProperty} manipulation.</p>
   */
  static Supplier<String> osNameGetter = () -> System.getProperty("os.name", "");

  /**
   * Kernel loader used by {@link #forSystem(InputStream, PrintStream)}.
   *
   * <p>Package-private so unit tests can inject a mock {@link WinKernel}
   * supplier, avoiding a real {@link com.sun.jna.Native#load} call which
   * requires the JNA native bridge ({@code jnidispatch.dll}) to be present.</p>
   */
  static Supplier<WinKernel> kernelLoader = DEFAULT_LOADER;

  // ── Fields ───────────────────────────────────────────────────────────────

  /** Input stream to read raw keystrokes from. */
  private final InputStream in;

  /** Output stream for rendering menu frames. */
  private final PrintStream out;

  /** JNA proxy for Windows Console API. */
  private final WinKernel kernel;

  /** Handle to the standard input console buffer. */
  private final Pointer consoleHandle;

  /** Console mode saved before enabling raw input; restored after select(). */
  private final int savedMode;

  // ── Package-private constructor (for testing) ────────────────────────────

  /**
   * Constructs a navigator with explicitly supplied console primitives.
   *
   * <p>Package-private so tests can inject a Mockito mock for
   * {@code kernel}, an arbitrary {@code consoleHandle}, and a
   * pre-determined {@code savedMode} without touching real Windows API
   * calls.</p>
   *
   * @param in            input stream for raw keystrokes
   * @param out           output stream for menu rendering
   * @param kernel        JNA proxy (or mock) for Windows Console API
   * @param consoleHandle handle to the console input buffer
   * @param savedMode     console mode to restore after {@link #select}
   */
  RawInputMenuNavigator(InputStream in, PrintStream out,
      WinKernel kernel, Pointer consoleHandle, int savedMode) {
    this.in = in;
    this.out = out;
    this.kernel = kernel;
    this.consoleHandle = consoleHandle;
    this.savedMode = savedMode;
  }

  // ── Static factory ───────────────────────────────────────────────────────

  /**
   * Creates a {@code RawInputMenuNavigator} backed by a real Windows console.
   *
   * <p>Loads {@code kernel32.dll} via JNA, verifies that {@link System#in}
   * is connected to a real console (not a pipe or redirected file), and
   * returns a ready-to-use navigator.</p>
   *
   * @param in  input stream to read raw keystrokes from ({@link System#in})
   * @param out output stream for menu rendering ({@link System#out})
   * @return a new {@code RawInputMenuNavigator}
   * @throws IOException if not running on Windows, JNA is unavailable, or
   *                     {@link System#in} is not a real console handle
   */
  public static RawInputMenuNavigator forSystem(InputStream in, PrintStream out)
      throws IOException {
    WinKernel k = loadKernel(osNameGetter.get(), kernelLoader);
    return forSystem(in, out, k, k.GetStdHandle(STD_INPUT_HANDLE));
  }

  /**
   * Creates a {@code RawInputMenuNavigator} from a pre-loaded {@link WinKernel} and
   * console handle.
   *
   * <p>Package-private so unit tests can inject a mock {@link WinKernel} and exercise
   * the {@code GetConsoleMode == 0} failure path and the success path without a real
   * Windows console handle.</p>
   *
   * @param in            input stream to read raw keystrokes from
   * @param out           output stream for menu rendering
   * @param kernel        JNA proxy (or mock) for Windows Console API
   * @param consoleHandle handle to the standard input console buffer
   * @return a new {@code RawInputMenuNavigator}
   * @throws IOException if {@code consoleHandle} is not attached to a real console
   */
  static RawInputMenuNavigator forSystem(InputStream in, PrintStream out,
      WinKernel kernel, Pointer consoleHandle) throws IOException {
    IntByReference modeRef = new IntByReference();
    if (kernel.GetConsoleMode(consoleHandle, modeRef) == 0) {
      throw new IOException("System.in is not a real Windows console (pipe or redirect)");
    }
    return new RawInputMenuNavigator(in, out, kernel, consoleHandle, modeRef.getValue());
  }

  /**
   * Loads the Windows Kernel32 JNA proxy.
   *
   * <p>Package-private to allow injection of the OS name and a custom JNA
   * loader in unit tests, achieving full branch coverage without running on
   * a real Windows system or requiring PowerMock.</p>
   *
   * @param osName OS name string (e.g. {@code System.getProperty("os.name")})
   * @param loader supplier that calls {@link Native#load} to build the proxy
   * @return a {@link WinKernel} JNA proxy
   * @throws IOException if the OS is not Windows or the native library fails
   *                     to load
   */
  static WinKernel loadKernel(String osName, Supplier<WinKernel> loader)
      throws IOException {
    if (!osName.toLowerCase(Locale.ROOT).contains("windows")) {
      throw new IOException(
          "Raw console input is Windows-only (detected OS: " + osName + ")");
    }
    try {
      return loader.get();
    } catch (UnsatisfiedLinkError e) {
      throw new IOException("Cannot load kernel32: " + e.getMessage(), e);
    }
  }

  // ── MenuNavigator ────────────────────────────────────────────────────────

  /**
   * {@inheritDoc}
   *
   * <p>Enables Windows raw console input for the duration of the call by
   * disabling {@code ENABLE_LINE_INPUT} and {@code ENABLE_ECHO_INPUT} and
   * enabling {@code ENABLE_VIRTUAL_TERMINAL_INPUT}.  The original console
   * mode is restored in a {@code finally} block.</p>
   *
   * <p>Arrow keys arrive as ANSI CSI sequences (ESC {@code [} A/B), Tab
   * advances the selection, digit keys 1–9 jump directly to that option,
   * and Enter or LF confirm the current selection.</p>
   */
  @Override
  public int select(String title, String[] options) {
    int rawMode = (savedMode & ~ENABLE_LINE_INPUT & ~ENABLE_ECHO_INPUT)
        | ENABLE_VIRTUAL_TERMINAL_INPUT;
    kernel.SetConsoleMode(consoleHandle, rawMode);
    try {
      return doSelect(title, options);
    } finally {
      kernel.SetConsoleMode(consoleHandle, savedMode);
    }
  }

  /**
   * Internal event loop executed while raw console mode is active.
   *
   * @param title   the menu heading
   * @param options the option labels
   * @return 1-based index of the confirmed selection
   */
  private int doSelect(String title, String[] options) {
    int selected = 0;
    int menuLines = options.length + EXTRA_LINES;
    renderMenu(title, options, selected, true, menuLines);

    while (true) {
      int c = safeRead();
      if (c < 0) {
        break;
      }
      if (c == KEY_ESC) {
        int c2 = timedRead();
        if (c2 == KEY_BRACKET) {
          int c3 = timedRead();
          if (c3 == KEY_UP) {
            selected = (selected - 1 + options.length) % options.length;
          } else if (c3 == KEY_DOWN) {
            selected = (selected + 1) % options.length;
          }
        }
        renderMenu(title, options, selected, false, menuLines);
      } else if (c == KEY_ENTER || c == KEY_LF) {
        break;
      } else if (c == KEY_TAB) {
        selected = (selected + 1) % options.length;
        renderMenu(title, options, selected, false, menuLines);
      } else if (c >= KEY_DIGIT_MIN && c <= KEY_DIGIT_MAX) {
        int idx = c - '0';
        if (idx <= options.length) {
          selected = idx - 1;
          renderMenu(title, options, selected, false, menuLines);
          break;
        }
      }
    }

    return selected + 1;
  }

  // ── I/O helpers ──────────────────────────────────────────────────────────

  /**
   * Reads one byte from {@link #in}, returning {@code -1} on any
   * {@link IOException} instead of propagating it.
   *
   * @return the byte read (0–255), or {@code -1} on EOF or I/O error
   */
  int safeRead() {
    try {
      return in.read();
    } catch (IOException e) {
      return -1;
    }
  }

  /**
   * Polls {@link #in} for up to {@link #ESC_TIMEOUT_MS} milliseconds for
   * a byte and returns it, or returns {@code -1} on timeout, I/O error, or
   * thread interruption.
   *
   * <p>First checks {@link InputStream#available()} for a quick non-blocking
   * test.  On Windows, {@code available()} always returns {@code 0} for the
   * real console stdin ({@link System#in}), so a second check via
   * {@link WinKernel#GetNumberOfConsoleInputEvents} is performed to detect
   * bytes that are already in the Win32 input buffer.  Sleeps 1 ms between
   * poll cycles.</p>
   *
   * @return the byte read (0–255), or {@code -1} on timeout / error
   */
  int timedRead() {
    long deadline = System.currentTimeMillis() + ESC_TIMEOUT_MS;
    try {
      while (System.currentTimeMillis() < deadline) {
        if (in.available() > 0) {
          return in.read();
        }
        // InputStream.available() on Windows console stdin always returns 0;
        // fall back to the kernel32 event count to detect pending bytes.
        IntByReference count = new IntByReference();
        if (kernel.GetNumberOfConsoleInputEvents(consoleHandle, count) != 0
            && count.getValue() > 0) {
          return in.read();
        }
        Thread.sleep(1);
      }
    } catch (IOException | InterruptedException e) {
      Thread.currentThread().interrupt();
    }
    return -1;
  }

  // ── Menu rendering ───────────────────────────────────────────────────────

  /**
   * Renders one frame of the interactive menu to {@link #out}.
   *
   * <p>On the first call ({@code firstDraw == true}) the frame is appended
   * below the current cursor position.  On subsequent calls the ANSI escape
   * sequence {@code \033[<N>A\033[J} moves the cursor up {@code menuLines}
   * rows and erases to the end of the screen before re-drawing.</p>
   *
   * <p>The navigation hint is rendered as
   * {@code pos/1-N navigate  Tab next  Enter confirm} where {@code pos} is
   * the 1-based index of the highlighted option and {@code N} is the option
   * count.</p>
   *
   * @param title     the menu heading
   * @param options   the option labels
   * @param selected  0-based index of the currently highlighted option
   * @param firstDraw {@code true} for the initial render, {@code false} for
   *                  redraws
   * @param menuLines total line count of one rendered frame
   */
  void renderMenu(String title, String[] options, int selected,
      boolean firstDraw, int menuLines) {
    if (!firstDraw) {
      out.print("\033[" + menuLines + "A\033[J");
    }
    out.println();
    out.println(ConsoleHelper.BOLD + ConsoleHelper.CYAN
        + "=== " + title + " ===" + ConsoleHelper.RESET);
    for (int i = 0; i < options.length; i++) {
      if (i == selected) {
        out.println(ConsoleHelper.GREEN + " > " + ConsoleHelper.RESET
            + ConsoleHelper.YELLOW + "[" + (i + 1) + "] " + ConsoleHelper.RESET
            + options[i]);
      } else {
        out.println("   "
            + ConsoleHelper.YELLOW + "[" + (i + 1) + "] " + ConsoleHelper.RESET
            + options[i]);
      }
    }
    out.println();
    out.print(ConsoleHelper.CYAN
        + "  " + (selected + 1) + "/1-" + options.length
        + " navigate  Tab next  Enter confirm"
        + ConsoleHelper.RESET);
    out.flush();
  }
}
