/**
 * @file JLineMenuNavigator.java
 * @brief JLine3-backed MenuNavigator with arrow-key, Tab, and digit navigation.
 */
package com.careertracker.ui;

import java.io.IOException;
import java.io.PrintStream;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;

/**
 * JLine3-backed {@link MenuNavigator} with arrow-key, Tab, and digit navigation.
 *
 * <p>Renders the option list in-place using ANSI cursor-movement codes and
 * reads raw keystrokes directly from the JLine3 {@link Terminal}.
 * Supported keys:</p>
 * <ul>
 *   <li>&#8593; (ESC [ A) — move selection up, wraps to last option</li>
 *   <li>&#8595; (ESC [ B) — move selection down, wraps to first option</li>
 *   <li>Tab (0x09) — advance selection downward, wraps to first option</li>
 *   <li>1–9 — jump directly to that option and confirm immediately</li>
 *   <li>Enter (CR, 0x0D) or LF (0x0A) — confirm selection</li>
 * </ul>
 *
 * <p>ESC-sequence bytes after the initial ESC are read with a
 * {@value #ESC_TIMEOUT_MS} ms timeout so a standalone ESC key never
 * blocks the event loop on Windows terminals.</p>
 *
 * <p>On I/O error the method returns whatever option is currently
 * highlighted, so the UI never hangs.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class JLineMenuNavigator implements MenuNavigator {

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
   * Timeout in milliseconds used when reading the second and third bytes of
   * an ANSI escape sequence.  Prevents blocking on a standalone ESC key and
   * fixes arrow-key detection on Windows terminals that may buffer escape
   * sequence bytes with a small delay.
   */
  static final long ESC_TIMEOUT_MS = 100L;

  /**
   * Number of extra lines printed per menu frame besides the option list:
   * one blank line before the title, the title itself, one blank line after
   * the options, and the navigation-hint line.
   */
  static final int EXTRA_LINES = 4;

  /** JLine3 terminal used for raw-mode key reading. */
  private final Terminal terminal;

  /** Output stream used to render menu frames. */
  private final PrintStream out;

  /**
   * Constructs a {@code JLineMenuNavigator}.
   *
   * @param terminal JLine3 terminal (must be open and readable)
   * @param out      output stream for rendering the interactive menu
   */
  public JLineMenuNavigator(Terminal terminal, PrintStream out) {
    this.terminal = terminal;
    this.out = out;
  }

  /**
   * {@inheritDoc}
   *
   * <p>Switches the terminal into raw mode for the duration of the interaction
   * so that each keystroke is delivered immediately without line-buffering.
   * The original terminal attributes are restored in a {@code finally} block
   * regardless of how the method exits.</p>
   *
   * <p>Renders the menu once, then enters an event loop that reads raw
   * keystrokes via {@link #safeRead} and re-renders the menu in-place after
   * each navigation action.  The loop exits on Enter / LF, on a valid digit
   * key, or when {@link #safeRead} returns a negative value (EOF or I/O
   * error).</p>
   *
   * <p>ESC-sequence continuation bytes are read with
   * {@link #safeReadTimed(NonBlockingReader, long)} to avoid blocking
   * indefinitely on a standalone ESC key.</p>
   */
  @Override
  public int select(String title, String[] options) {
    Attributes savedAttribs = terminal.enterRawMode();
    try {
      return doSelect(title, options);
    } finally {
      terminal.setAttributes(savedAttribs);
    }
  }

  /**
   * Internal implementation of the selection event loop, called after the
   * terminal has been switched to raw mode by {@link #select}.
   *
   * @param title   the menu heading
   * @param options the option labels
   * @return 1-based index of the selected option
   */
  private int doSelect(String title, String[] options) {
    int selected = 0;
    int menuLines = options.length + EXTRA_LINES;
    renderMenu(title, options, selected, true, menuLines);

    NonBlockingReader reader = terminal.reader();
    while (true) {
      int c = safeRead(reader);
      if (c < 0) {
        break; // EOF or I/O error — return whatever is selected
      }
      if (c == KEY_ESC) {
        int c2 = safeReadTimed(reader, ESC_TIMEOUT_MS);
        if (c2 == KEY_BRACKET) {
          int c3 = safeReadTimed(reader, ESC_TIMEOUT_MS);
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

    return selected + 1; // convert 0-based to 1-based
  }

  /**
   * Reads one character from {@code reader}, returning {@code -1} on any
   * {@link IOException} instead of propagating the exception.
   *
   * <p>Uses a blocking read (no timeout).  Used for the primary keystroke
   * read at the top of the event loop.</p>
   *
   * @param reader the non-blocking reader to read from
   * @return the character read (≥ 0), or {@code -1} on IOException or EOF
   */
  int safeRead(NonBlockingReader reader) {
    try {
      return reader.read();
    } catch (IOException e) {
      return -1;
    }
  }

  /**
   * Reads one character from {@code reader} with a timeout, returning
   * {@code -1} on timeout, EOF, or any {@link IOException}.
   *
   * <p>Used for the second and third bytes of an ANSI escape sequence.
   * The timeout prevents the event loop from blocking indefinitely when a
   * standalone ESC key is pressed or when the terminal delivers
   * escape-sequence bytes with a slight delay (common on Windows JNA
   * terminals).</p>
   *
   * @param reader    the non-blocking reader to read from
   * @param timeoutMs maximum milliseconds to wait for the next character
   * @return the character read (≥ 0), or {@code -1} on timeout / EOF / IOException
   */
  int safeReadTimed(NonBlockingReader reader, long timeoutMs) {
    try {
      int c = reader.read(timeoutMs);
      return (c < 0) ? -1 : c;
    } catch (IOException e) {
      return -1;
    }
  }

  /**
   * Renders one frame of the interactive menu to {@link #out}.
   *
   * <p>On the first call ({@code firstDraw == true}) the frame is appended
   * below the current cursor position.  On subsequent calls the ANSI
   * escape sequence {@code \033[<N>A\033[J} moves the cursor up
   * {@code menuLines} rows and erases to the end of the screen before
   * re-drawing, producing smooth in-place updates.</p>
   *
   * <p>The navigation hint at the bottom of each frame is rendered
   * dynamically as {@code pos/1-N navigate  Tab next  Enter confirm},
   * where {@code pos} is the 1-based index of the currently highlighted
   * option and {@code N} is the total number of options.  This avoids
   * platform-specific Unicode glyph problems (arrows display as {@code ??}
   * on some Windows console encodings) and always reflects the actual
   * selection range of the current menu.</p>
   *
   * @param title     the menu heading
   * @param options   the option labels
   * @param selected  0-based index of the currently highlighted option
   * @param firstDraw {@code true} for the initial render, {@code false} for redraws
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
