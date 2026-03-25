package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.stubbing.OngoingStubbing;

/**
 * Unit tests for {@link JLineMenuNavigator}.
 *
 * <p>Uses Mockito-mocked {@link Terminal} and {@link NonBlockingReader} to
 * simulate keystroke sequences without requiring a real system terminal or
 * JLine3 background threads. All branches in {@link JLineMenuNavigator#select}
 * and its helpers are exercised to achieve full instruction and branch
 * coverage.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class JLineMenuNavigatorTest {

  /** Options used across most tests. */
  private static final String[] OPTIONS = {"Alpha", "Beta", "Gamma"};

  /** Captured output for assertions. */
  private ByteArrayOutputStream outStream;

  /** PrintStream wrapping {@link #outStream}. */
  private PrintStream out;

  /** Mock JLine3 terminal. */
  private Terminal terminal;

  /** Mock non-blocking reader returned by {@link #terminal}. */
  private NonBlockingReader reader;

  /**
   * Initialises fresh output streams and Mockito mocks before each test.
   */
  @BeforeEach
  void setUp() {
    outStream = new ByteArrayOutputStream();
    out = new PrintStream(outStream);
    terminal = mock(Terminal.class);
    reader = mock(NonBlockingReader.class);
    when(terminal.reader()).thenReturn(reader);
    when(terminal.enterRawMode()).thenReturn(new Attributes());
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  /**
   * Configures the mock reader and constructs a navigator from a flat key sequence.
   *
   * <p>ESC (27) bytes are fed to {@link NonBlockingReader#read()} (the blocking
   * overload used by {@link JLineMenuNavigator#safeRead}).  The continuation bytes
   * of an ANSI CSI escape sequence that follow are fed to
   * {@link NonBlockingReader#read(long)} (the timed overload used by
   * {@link JLineMenuNavigator#safeReadTimed}):
   * <ul>
   *   <li>always one byte for {@code c2} (bracket or other)</li>
   *   <li>a second byte for {@code c3} only when {@code c2 == KEY_BRACKET}</li>
   * </ul>
   * All other key codes are fed to {@link NonBlockingReader#read()}.</p>
   *
   * @param keys key codes to feed as keyboard input (ESC sequences interleaved)
   * @return the navigator under test
   * @throws IOException never; declared for callers that declare it
   */
  private JLineMenuNavigator nav(int... keys) throws IOException {
    List<Integer> regular = new ArrayList<>();
    List<Integer> timed = new ArrayList<>();
    for (int i = 0; i < keys.length; ) {
      if (keys[i] == JLineMenuNavigator.KEY_ESC) {
        regular.add(keys[i]);
        i++;
        if (i < keys.length) {
          int c2 = keys[i];
          timed.add(c2);
          i++;
          // Second CSI byte only when the first byte is '[' (KEY_BRACKET).
          if (c2 == JLineMenuNavigator.KEY_BRACKET && i < keys.length) {
            timed.add(keys[i]);
            i++;
          }
        }
      } else {
        regular.add(keys[i]);
        i++;
      }
    }
    OngoingStubbing<Integer> stub = when(reader.read());
    for (int k : regular) {
      stub = stub.thenReturn(k);
    }
    stub.thenReturn(-1);
    if (!timed.isEmpty()) {
      OngoingStubbing<Integer> ts = when(reader.read(anyLong()));
      for (int k : timed) {
        ts = ts.thenReturn(k);
      }
      ts.thenReturn(-1);
    }
    return new JLineMenuNavigator(terminal, out);
  }

  // ── Enter / LF selection ───────────────────────────────────────────────────

  /**
   * Pressing Enter (CR, 0x0D) without any prior navigation selects the first option.
   */
  @Test
  void select_enterKey_returnsFirstOption() throws IOException {
    assertEquals(1, nav('\r').select("T", OPTIONS));
  }

  /**
   * Pressing LF (0x0A) without any prior navigation selects the first option.
   * Covers the {@code c == KEY_LF} true branch.
   */
  @Test
  void select_lineFeedKey_returnsFirstOption() throws IOException {
    assertEquals(1, nav('\n').select("T", OPTIONS));
  }

  // ── arrow navigation ───────────────────────────────────────────────────────

  /**
   * One down-arrow (ESC [ B) then Enter selects the second option.
   * Covers: ESC → BRACKET → KEY_DOWN true branch.
   */
  @Test
  void select_downArrowThenEnter_returnsSecond() throws IOException {
    assertEquals(2, nav(27, 91, 66, '\r').select("T", OPTIONS));
  }

  /**
   * One up-arrow (ESC [ A) from the first option wraps to the last option.
   * Covers: ESC → BRACKET → KEY_UP true branch and wrap-around modulo arithmetic.
   */
  @Test
  void select_upArrowFromFirst_wrapsToLast() throws IOException {
    assertEquals(OPTIONS.length, nav(27, 91, 65, '\r').select("T", OPTIONS));
  }

  /**
   * Three down-arrows on a 3-item list wraps back to the first option.
   * Covers the down-arrow wrap-around modulo path.
   */
  @Test
  void select_downArrowWrapsAround() throws IOException {
    assertEquals(1,
        nav(27, 91, 66, 27, 91, 66, 27, 91, 66, '\r').select("T", OPTIONS));
  }

  /**
   * A right-arrow (ESC [ C) is not handled and leaves the selection unchanged.
   * Covers the {@code else if (c3 == KEY_DOWN)} false-false branch.
   */
  @Test
  void select_rightArrow_ignoredThenEnter_returnsFirst() throws IOException {
    assertEquals(1, nav(27, 91, 67, '\r').select("T", OPTIONS));
  }

  /**
   * An ESC followed by a non-bracket byte is ignored.
   * Covers the {@code if (c2 == KEY_BRACKET)} false branch.
   */
  @Test
  void select_escWithNonBracket_ignoredThenEnter_returnsFirst() throws IOException {
    assertEquals(1, nav(27, 'X', '\r').select("T", OPTIONS));
  }

  // ── Tab navigation ─────────────────────────────────────────────────────────

  /**
   * Tab advances the selection from the first to the second option.
   * Covers the {@code c == KEY_TAB} true branch.
   */
  @Test
  void select_tabThenEnter_returnsSecond() throws IOException {
    assertEquals(2, nav(9, '\r').select("T", OPTIONS));
  }

  /**
   * Tab from the last option wraps to the first option.
   */
  @Test
  void select_tabFromLast_wrapsToFirst() throws IOException {
    assertEquals(1, nav(9, 9, 9, '\r').select("T", OPTIONS));
  }

  // ── Digit navigation ──────────────────────────────────────────────────────

  /**
   * A valid digit key ('2') jumps directly to that option and confirms.
   * Covers the {@code c >= KEY_DIGIT_MIN && c <= KEY_DIGIT_MAX} true branch
   * and the {@code idx <= options.length} true branch.
   */
  @Test
  void select_validDigit_returnsDirectly() throws IOException {
    assertEquals(2, nav('2').select("T", OPTIONS));
  }

  /**
   * A digit key whose value exceeds the option count ('9' with 3 options)
   * is ignored and the loop continues until Enter.
   * Covers the {@code idx <= options.length} false branch.
   */
  @Test
  void select_outOfRangeDigit_ignoredThenEnter_returnsFirst() throws IOException {
    assertEquals(1, nav('9', '\r').select("T", OPTIONS));
  }

  /**
   * The digit '0' (below {@code KEY_DIGIT_MIN}) is outside the handled
   * range and is ignored; the loop continues until Enter.
   * Covers the {@code c >= KEY_DIGIT_MIN} short-circuit false branch.
   */
  @Test
  void select_digitZero_ignoredThenEnter_returnsFirst() throws IOException {
    assertEquals(1, nav('0', '\r').select("T", OPTIONS));
  }

  // ── unknown key (fall-through) ────────────────────────────────────────────

  /**
   * A standalone key that is not ESC, Enter, LF, or Tab is silently ignored
   * and the loop continues.
   * Covers the {@code else if (c == KEY_TAB)} false branch (no-match fall-through).
   */
  @Test
  void select_unknownKey_ignoredThenEnter_returnsFirst() throws IOException {
    // 65 is KEY_UP as a c3 byte, but as a standalone first byte it matches
    // none of the handled keys — exercises the final else-if false branch.
    assertEquals(1, nav(65, '\r').select("T", OPTIONS));
  }

  // ── EOF / IOException paths ────────────────────────────────────────────────

  /**
   * An {@link IOException} from the underlying stream causes
   * {@link JLineMenuNavigator#safeRead} to return {@code -1}, triggering the
   * {@code c &lt; 0} break and returning the currently highlighted option.
   * Covers the {@code c &lt; 0} exit branch and the
   * {@link JLineMenuNavigator#safeRead} IOException catch path.
   */
  @Test
  void select_ioExceptionOnRead_returnsCurrentSelection() throws IOException {
    when(reader.read()).thenThrow(new IOException("simulated failure"));
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    assertEquals(1, navigator.select("T", OPTIONS));
  }

  // ── safeRead ──────────────────────────────────────────────────────────────

  /**
   * {@link JLineMenuNavigator#safeRead} returns {@code -1} when the underlying
   * reader throws {@link IOException}.
   * Covers the {@code catch (IOException e)} branch inside {@code safeRead}.
   */
  @Test
  void safeRead_ioException_returnsMinusOne() throws IOException {
    when(reader.read()).thenThrow(new IOException("fail"));
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    assertEquals(-1, navigator.safeRead(terminal.reader()));
  }

  // ── safeReadTimed ─────────────────────────────────────────────────────────

  /**
   * {@link JLineMenuNavigator#safeReadTimed} returns {@code -1} when the
   * underlying reader throws {@link IOException}.
   * Covers the {@code catch (IOException e)} branch inside {@code safeReadTimed}.
   */
  @Test
  void safeReadTimed_ioException_returnsMinusOne() throws IOException {
    when(reader.read(anyLong())).thenThrow(new IOException("timed read fail"));
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    assertEquals(-1, navigator.safeReadTimed(terminal.reader(), 100L));
  }

  /**
   * {@link JLineMenuNavigator#safeReadTimed} returns {@code -1} when the
   * underlying reader returns a negative value (timeout / EOF).
   * Covers the {@code c &lt; 0} true branch of the ternary inside {@code safeReadTimed}.
   */
  @Test
  void safeReadTimed_negativeRead_returnsMinusOne() throws IOException {
    when(reader.read(anyLong())).thenReturn(-1);
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    assertEquals(-1, navigator.safeReadTimed(terminal.reader(), 100L));
  }

  /**
   * {@link JLineMenuNavigator#safeRead} returns the byte value when reading succeeds.
   */
  @Test
  void safeRead_normalRead_returnsByte() throws IOException {
    when(reader.read()).thenReturn(42);
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    assertEquals(42, navigator.safeRead(terminal.reader()));
  }

  // ── renderMenu ────────────────────────────────────────────────────────────

  /**
   * First-draw render contains the title and all option labels.
   */
  @Test
  void renderMenu_firstDraw_containsTitleAndOptions() {
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    navigator.renderMenu("MyTitle", OPTIONS, 0, true, OPTIONS.length + 4);
    String output = outStream.toString();
    assertTrue(output.contains("MyTitle"));
    assertTrue(output.contains("Alpha"));
    assertTrue(output.contains("Beta"));
    assertTrue(output.contains("Gamma"));
  }

  /**
   * Re-draw (not first draw) prefixes output with the ANSI cursor-up sequence.
   * Covers the {@code if (!firstDraw)} true branch in {@code renderMenu}.
   */
  @Test
  void renderMenu_redraw_containsAnsiCursorUp() {
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    navigator.renderMenu("T", OPTIONS, 1, false, OPTIONS.length + 4);
    assertTrue(outStream.toString().contains("\033["));
  }

  /**
   * The selected option is rendered with a {@code >} cursor indicator;
   * unselected options are not.
   */
  @Test
  void renderMenu_selectedItemHasCursor() {
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    navigator.renderMenu("T", OPTIONS, 1, true, OPTIONS.length + 4);
    assertTrue(outStream.toString().contains(">"));
  }

  /**
   * The navigation hint shows the 1-based position of the first option
   * and the valid range {@code 1-N} where N is the option count.
   *
   * <p>Covers the dynamic hint format: {@code pos/1-N navigate ...}.</p>
   */
  @Test
  void renderMenu_hintShowsFirstPositionAndRange() {
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    navigator.renderMenu("T", OPTIONS, 0, true, OPTIONS.length + 4);
    String output = outStream.toString();
    // selected = 0 → position 1; OPTIONS has 3 elements → range 1-3
    assertTrue(output.contains("1/1-" + OPTIONS.length + " navigate"));
  }

  /**
   * The navigation hint updates to reflect the new position when a
   * non-first option is highlighted (edge case: middle item selected).
   *
   * <p>Covers the {@code (selected + 1)} and {@code options.length}
   * expressions in the hint for a value other than the first slot.</p>
   */
  @Test
  void renderMenu_hintShowsMiddlePositionAndRange() {
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    navigator.renderMenu("T", OPTIONS, 1, true, OPTIONS.length + 4);
    String output = outStream.toString();
    // selected = 1 → position 2; OPTIONS has 3 elements → range 1-3
    assertTrue(output.contains("2/1-" + OPTIONS.length + " navigate"));
  }

  /**
   * The navigation hint shows the maximum position when the last option
   * is highlighted (edge case: wrap-around boundary).
   */
  @Test
  void renderMenu_hintShowsLastPositionAndRange() {
    JLineMenuNavigator navigator = new JLineMenuNavigator(terminal, out);
    navigator.renderMenu("T", OPTIONS, OPTIONS.length - 1, true, OPTIONS.length + 4);
    String output = outStream.toString();
    // selected = 2 (last) → position 3; OPTIONS has 3 elements → range 1-3
    assertTrue(output.contains(OPTIONS.length + "/1-" + OPTIONS.length + " navigate"));
  }

  // ── constant values ────────────────────────────────────────────────────────

  /**
   * Verifies that all key-code constants carry the expected ASCII / ANSI values.
   */
  @Test
  void constants_haveExpectedValues() {
    assertEquals(27, JLineMenuNavigator.KEY_ESC);
    assertEquals(91, JLineMenuNavigator.KEY_BRACKET);
    assertEquals(65, JLineMenuNavigator.KEY_UP);
    assertEquals(66, JLineMenuNavigator.KEY_DOWN);
    assertEquals(13, JLineMenuNavigator.KEY_ENTER);
    assertEquals(10, JLineMenuNavigator.KEY_LF);
    assertEquals(9, JLineMenuNavigator.KEY_TAB);
    assertEquals(4, JLineMenuNavigator.EXTRA_LINES);
  }
}
