package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link RawInputMenuNavigator}.
 *
 * <p>All Windows Console API calls are exercised via a Mockito-mocked
 * {@link RawInputMenuNavigator.WinKernel}, so no real Windows console is
 * needed.  The {@link RawInputMenuNavigator#loadKernel} method is tested with
 * injected OS-name strings and loader suppliers to cover every branch without
 * PowerMock or system property manipulation.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class RawInputMenuNavigatorTest {

  /** Option labels shared across most tests. */
  private static final String[] OPTIONS = {"Alpha", "Beta", "Gamma"};

  /** Captured stdout for assertions. */
  private ByteArrayOutputStream outBytes;

  /** PrintStream wrapping {@link #outBytes}. */
  private PrintStream out;

  /** Mock WinKernel (Kernel32 proxy). */
  private RawInputMenuNavigator.WinKernel kernel;

  /** Mock console handle returned by GetStdHandle. */
  private Pointer handle;

  /** Saved {@link RawInputMenuNavigator#osNameGetter} for restoration after each test. */
  private java.util.function.Supplier<String> savedOsNameGetter;

  /** Saved {@link RawInputMenuNavigator#kernelLoader} for restoration after each test. */
  private java.util.function.Supplier<RawInputMenuNavigator.WinKernel> savedKernelLoader;

  /**
   * Initialises fresh output streams and Mockito mocks before each test,
   * and saves the injectable static fields for later restoration.
   */
  @BeforeEach
  void setUp() {
    outBytes = new ByteArrayOutputStream();
    out = new PrintStream(outBytes);
    kernel = mock(RawInputMenuNavigator.WinKernel.class);
    handle = mock(Pointer.class);
    when(kernel.GetStdHandle(anyInt())).thenReturn(handle);
    when(kernel.GetConsoleMode(any(Pointer.class), any(IntByReference.class)))
        .thenAnswer(inv -> {
          inv.getArgument(1, IntByReference.class).setValue(0x0003);
          return 1;
        });
    when(kernel.SetConsoleMode(any(Pointer.class), anyInt())).thenReturn(1);
    savedOsNameGetter = RawInputMenuNavigator.osNameGetter;
    savedKernelLoader = RawInputMenuNavigator.kernelLoader;
  }

  /**
   * Restores the injectable static fields after each test.
   */
  @org.junit.jupiter.api.AfterEach
  void tearDown() {
    RawInputMenuNavigator.osNameGetter = savedOsNameGetter;
    RawInputMenuNavigator.kernelLoader = savedKernelLoader;
  }

  // ── factory helpers ─────────────────────────────────────────────────────

  /**
   * Builds a navigator whose input comes from the given byte sequence.
   *
   * @param bytes bytes to feed as keyboard input
   * @return navigator under test
   */
  private RawInputMenuNavigator nav(byte[] bytes) {
    return new RawInputMenuNavigator(
        new ByteArrayInputStream(bytes), out, kernel, handle, 0x0003);
  }

  /**
   * Convenience overload: builds from int key codes.
   *
   * @param keys ASCII / ANSI byte values to feed as keyboard input
   * @return navigator under test
   */
  private RawInputMenuNavigator nav(int... keys) {
    byte[] bytes = new byte[keys.length];
    for (int i = 0; i < keys.length; i++) {
      bytes[i] = (byte) keys[i];
    }
    return nav(bytes);
  }

  // ── Enter / LF selection ────────────────────────────────────────────────

  /**
   * Pressing Enter (0x0D) without navigation selects the first option.
   */
  @Test
  void select_enterKey_returnsFirst() {
    assertEquals(1, nav('\r').select("T", OPTIONS));
  }

  /**
   * Pressing LF (0x0A) without navigation selects the first option.
   * Covers the {@code c == KEY_LF} true branch.
   */
  @Test
  void select_lineFeedKey_returnsFirst() {
    assertEquals(1, nav('\n').select("T", OPTIONS));
  }

  // ── Arrow navigation ─────────────────────────────────────────────────────

  /**
   * ESC [ B (down arrow) then Enter selects the second option.
   *
   * <p>Uses {@link ByteArrayInputStream}: {@code available()} returns the
   * remaining byte count immediately, so {@link RawInputMenuNavigator#timedRead}
   * returns the ESC-sequence bytes without any polling delay.</p>
   */
  @Test
  void select_downArrow_returnsSecond() {
    // ESC [91] B[66] Enter
    assertEquals(2, nav(27, 91, 66, '\r').select("T", OPTIONS));
  }

  /**
   * ESC [ A (up arrow) from the first option wraps to the last option.
   */
  @Test
  void select_upArrowFromFirst_wrapsToLast() {
    assertEquals(OPTIONS.length, nav(27, 91, 65, '\r').select("T", OPTIONS));
  }

  /**
   * Three down arrows on a 3-item list wraps back to the first option.
   */
  @Test
  void select_downArrowWrapsAround() {
    assertEquals(1,
        nav(27, 91, 66, 27, 91, 66, 27, 91, 66, '\r').select("T", OPTIONS));
  }

  /**
   * ESC [ C (right arrow) is not handled; leaves selection unchanged.
   * Covers the {@code c3 == KEY_DOWN} false-false branch.
   */
  @Test
  void select_rightArrow_ignored() {
    assertEquals(1, nav(27, 91, 67, '\r').select("T", OPTIONS));
  }

  /**
   * ESC followed by a non-bracket byte is silently ignored.
   * Covers the {@code c2 == KEY_BRACKET} false branch.
   */
  @Test
  void select_escNonBracket_ignored() {
    assertEquals(1, nav(27, 'X', '\r').select("T", OPTIONS));
  }

  // ── Tab navigation ───────────────────────────────────────────────────────

  /**
   * Tab advances the selection from first to second.
   */
  @Test
  void select_tab_returnsSecond() {
    assertEquals(2, nav('\t', '\r').select("T", OPTIONS));
  }

  /**
   * Tab from the last option wraps to the first.
   */
  @Test
  void select_tabFromLast_wrapsToFirst() {
    assertEquals(1, nav('\t', '\t', '\t', '\r').select("T", OPTIONS));
  }

  // ── Digit navigation ─────────────────────────────────────────────────────

  /**
   * Pressing '2' jumps directly to option 2 and confirms immediately.
   * Covers the {@code idx <= options.length} true branch.
   */
  @Test
  void select_validDigit_returnsDirectly() {
    assertEquals(2, nav('2').select("T", OPTIONS));
  }

  /**
   * Pressing '9' with only 3 options is out of range and ignored.
   * Covers the {@code idx <= options.length} false branch.
   */
  @Test
  void select_outOfRangeDigit_ignored() {
    assertEquals(1, nav('9', '\r').select("T", OPTIONS));
  }

  /**
   * Pressing '0' (below {@code KEY_DIGIT_MIN}) is ignored.
   * Covers the {@code c >= KEY_DIGIT_MIN} short-circuit false branch.
   */
  @Test
  void select_digitZero_ignored() {
    assertEquals(1, nav('0', '\r').select("T", OPTIONS));
  }

  // ── Unknown key ──────────────────────────────────────────────────────────

  /**
   * A key that matches none of the handled codes is silently ignored.
   */
  @Test
  void select_unknownKey_ignored() {
    assertEquals(1, nav(65, '\r').select("T", OPTIONS));
  }

  // ── EOF / I/O error ──────────────────────────────────────────────────────

  /**
   * EOF ({@code -1}) from the stream breaks the loop and returns the current
   * selection.
   * Covers the {@code c < 0} break branch.
   */
  @Test
  void select_eof_returnsCurrentSelection() {
    // Empty stream → read() returns -1 immediately
    assertEquals(1, nav(new byte[0]).select("T", OPTIONS));
  }

  /**
   * An {@link IOException} from {@link InputStream#read()} causes
   * {@link RawInputMenuNavigator#safeRead} to return {@code -1}, breaking the
   * loop.
   * Covers the {@code catch (IOException e)} branch in {@code safeRead}.
   */
  @Test
  void select_ioExceptionOnRead_returnsCurrentSelection() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.read()).thenThrow(new IOException("simulated"));
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0x0003);
    assertEquals(1, navigator.select("T", OPTIONS));
  }

  // ── safeRead ─────────────────────────────────────────────────────────────

  /**
   * {@link RawInputMenuNavigator#safeRead} returns the byte on success.
   */
  @Test
  void safeRead_normal_returnsByte() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.read()).thenReturn(42);
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0);
    assertEquals(42, navigator.safeRead());
  }

  /**
   * {@link RawInputMenuNavigator#safeRead} returns {@code -1} on
   * {@link IOException}.
   */
  @Test
  void safeRead_ioException_returnsMinusOne() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.read()).thenThrow(new IOException("fail"));
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0);
    assertEquals(-1, navigator.safeRead());
  }

  // ── timedRead ────────────────────────────────────────────────────────────

  /**
   * {@link RawInputMenuNavigator#timedRead} returns the byte when
   * {@link InputStream#available()} reports bytes immediately.
   * Covers the {@code available() > 0} true branch.
   */
  @Test
  void timedRead_bytesAvailable_returnsByte() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.available()).thenReturn(1);
    when(mockIn.read()).thenReturn(91);
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0);
    assertEquals(91, navigator.timedRead());
  }

  /**
   * {@link RawInputMenuNavigator#timedRead} returns {@code -1} when no bytes
   * arrive within the timeout.
   * Covers the {@code available() == 0} spin and the timeout exit.
   */
  @Test
  void timedRead_timeout_returnsMinusOne() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.available()).thenReturn(0); // nothing available → spin out
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0);
    assertEquals(-1, navigator.timedRead());
  }

  /**
   * {@link RawInputMenuNavigator#timedRead} returns {@code -1} and re-sets
   * the interrupt flag when the sleep is interrupted.
   * Covers the {@code catch (InterruptedException e)} branch.
   */
  @Test
  void timedRead_interrupted_returnsMinusOne() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.available()).thenReturn(0);
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0);
    Thread.currentThread().interrupt(); // pre-interrupt so Thread.sleep(1) throws
    assertEquals(-1, navigator.timedRead());
    assertTrue(Thread.interrupted()); // consume and clear interrupt flag
  }

  /**
   * {@link RawInputMenuNavigator#timedRead} returns {@code -1} when
   * {@link InputStream#read()} throws {@link IOException} after
   * {@link InputStream#available()} returns positive.
   * Covers the {@code catch (IOException e)} branch in {@code timedRead}.
   */
  @Test
  void timedRead_ioExceptionOnRead_returnsMinusOne() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.available()).thenReturn(1);
    when(mockIn.read()).thenThrow(new IOException("read fail"));
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0);
    assertEquals(-1, navigator.timedRead());
  }

  /**
   * {@link RawInputMenuNavigator#timedRead} returns the byte when
   * {@link InputStream#available()} returns 0 but
   * {@link RawInputMenuNavigator.WinKernel#GetNumberOfConsoleInputEvents} reports
   * a pending input record.
   * Covers the {@code GetNumberOfConsoleInputEvents != 0 && count.getValue() > 0}
   * true branch — the Windows console stdin workaround.
   */
  @Test
  void timedRead_windowsConsoleAvailableZero_usesKernelEventCount() throws IOException {
    InputStream slow = new ByteArrayInputStream(new byte[]{91}) {
      @Override
      public int available() {
        return 0;
      }
    };
    when(kernel.GetNumberOfConsoleInputEvents(any(), any())).thenAnswer(inv -> {
      inv.getArgument(1, IntByReference.class).setValue(1);
      return 1;
    });
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(slow, out, kernel, handle, 0);
    assertEquals(91, navigator.timedRead());
  }

  /**
   * {@link RawInputMenuNavigator#timedRead} does not read when
   * {@link RawInputMenuNavigator.WinKernel#GetNumberOfConsoleInputEvents} succeeds
   * but reports zero pending records ({@code count.getValue() == 0}).
   * Covers the {@code count.getValue() > 0} false branch.
   * Thread is pre-interrupted so the test exits immediately instead of spinning.
   */
  @Test
  void timedRead_kernelEventCountZero_returnsMinusOne() throws IOException {
    InputStream mockIn = mock(InputStream.class);
    when(mockIn.available()).thenReturn(0);
    when(kernel.GetNumberOfConsoleInputEvents(any(), any())).thenAnswer(inv -> {
      inv.getArgument(1, IntByReference.class).setValue(0);
      return 1; // call succeeded but no events pending
    });
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(mockIn, out, kernel, handle, 0);
    Thread.currentThread().interrupt(); // pre-interrupt so Thread.sleep(1) throws immediately
    assertEquals(-1, navigator.timedRead());
    assertTrue(Thread.interrupted()); // consume and clear interrupt flag
  }

  // ── renderMenu ───────────────────────────────────────────────────────────

  /**
   * First draw contains the title and all option labels.
   */
  @Test
  void renderMenu_firstDraw_containsTitleAndOptions() {
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(InputStream.nullInputStream(), out,
            kernel, handle, 0);
    navigator.renderMenu("MyTitle", OPTIONS, 0, true, OPTIONS.length + 4);
    String o = outBytes.toString();
    assertTrue(o.contains("MyTitle"));
    assertTrue(o.contains("Alpha"));
    assertTrue(o.contains("Beta"));
    assertTrue(o.contains("Gamma"));
  }

  /**
   * Re-draw prefixes output with the ANSI cursor-up sequence.
   * Covers the {@code if (!firstDraw)} true branch.
   */
  @Test
  void renderMenu_redraw_containsAnsiCursorUp() {
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(InputStream.nullInputStream(), out,
            kernel, handle, 0);
    navigator.renderMenu("T", OPTIONS, 1, false, OPTIONS.length + 4);
    assertTrue(outBytes.toString().contains("\033["));
  }

  /**
   * The selected option is rendered with a {@code >} cursor indicator.
   */
  @Test
  void renderMenu_selectedItemHasCursor() {
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(InputStream.nullInputStream(), out,
            kernel, handle, 0);
    navigator.renderMenu("T", OPTIONS, 1, true, OPTIONS.length + 4);
    assertTrue(outBytes.toString().contains(">"));
  }

  /**
   * The navigation hint shows the 1-based position and the option range.
   */
  @Test
  void renderMenu_hintShowsPositionAndRange() {
    RawInputMenuNavigator navigator =
        new RawInputMenuNavigator(InputStream.nullInputStream(), out,
            kernel, handle, 0);
    navigator.renderMenu("T", OPTIONS, 1, true, OPTIONS.length + 4);
    assertTrue(outBytes.toString().contains("2/1-" + OPTIONS.length + " navigate"));
  }

  // ── select() console-mode lifecycle ──────────────────────────────────────

  /**
   * {@link RawInputMenuNavigator#select} calls {@link RawInputMenuNavigator.WinKernel#SetConsoleMode}
   * twice: once to enable raw mode and once to restore the original mode.
   */
  @Test
  void select_setsAndRestoresConsoleMode() {
    nav('\r').select("T", OPTIONS);
    verify(kernel).SetConsoleMode(handle,
        (0x0003 & ~RawInputMenuNavigator.ENABLE_LINE_INPUT
            & ~RawInputMenuNavigator.ENABLE_ECHO_INPUT)
            | RawInputMenuNavigator.ENABLE_VIRTUAL_TERMINAL_INPUT);
    verify(kernel).SetConsoleMode(handle, 0x0003); // restore
  }

  // ── loadKernel ────────────────────────────────────────────────────────────

  /**
   * {@link RawInputMenuNavigator#loadKernel} throws {@link IOException} on
   * a non-Windows OS name.
   * Covers the {@code !os.contains("windows")} true branch.
   */
  @Test
  void loadKernel_nonWindows_throwsIOException() {
    assertThrows(IOException.class,
        () -> RawInputMenuNavigator.loadKernel("Linux x86_64",
            () -> mock(RawInputMenuNavigator.WinKernel.class)));
  }

  /**
   * {@link RawInputMenuNavigator#loadKernel} throws {@link IOException}
   * wrapping an {@link UnsatisfiedLinkError} when the native library fails to
   * load.
   * Covers the {@code catch (UnsatisfiedLinkError e)} branch.
   */
  @Test
  void loadKernel_unsatisfiedLink_throwsIOException() {
    assertThrows(IOException.class,
        () -> RawInputMenuNavigator.loadKernel("Windows 11",
            () -> { throw new UnsatisfiedLinkError("no native"); }));
  }

  /**
   * {@link RawInputMenuNavigator#loadKernel} returns a proxy on a Windows OS
   * name with a successful mock loader.
   * Covers the normal return path.
   */
  @Test
  void loadKernel_windows_returnsProxy() throws IOException {
    RawInputMenuNavigator.WinKernel mock =
        mock(RawInputMenuNavigator.WinKernel.class);
    RawInputMenuNavigator.WinKernel result =
        RawInputMenuNavigator.loadKernel("Windows 11", () -> mock);
    assertNotNull(result);
  }

  /**
   * Tests the public {@code forSystem(InputStream, PrintStream)} success path
   * using injected {@link RawInputMenuNavigator#osNameGetter} and
   * {@link RawInputMenuNavigator#kernelLoader} to avoid a real JNA load.
   * Covers all instructions including the {@code return forSystem(...)} statement.
   */
  @Test
  void forSystem_publicTwoArg_injectedKernel_success() throws IOException {
    RawInputMenuNavigator.osNameGetter = () -> "Windows 11";
    RawInputMenuNavigator.kernelLoader = () -> kernel;
    // kernel is already stubbed in setUp(): GetStdHandle → handle,
    // GetConsoleMode → 1 (success), SetConsoleMode → 1
    assertNotNull(RawInputMenuNavigator.forSystem(System.in, out));
  }

  /**
   * Exercises {@link RawInputMenuNavigator#DEFAULT_LOADER} and the no-arg
   * {@link RawInputMenuNavigator#loadKernel} on Windows (loads real
   * {@code kernel32.dll}).
   *
   * <p>On Windows CI where {@link System#in} is not attached to a real
   * console, {@code forSystem()} is expected to throw; on a machine with a
   * real console it succeeds.  Either outcome exercises the
   * {@link RawInputMenuNavigator#DEFAULT_LOADER} lambda body.</p>
   */
  @Test
  void defaultLoader_lambdaIsCallable() {
    try {
      RawInputMenuNavigator.forSystem(System.in, System.out);
    } catch (IOException e) {
      assertNotNull(e.getMessage());
    }
  }

  /**
   * Tests {@code forSystem(in, out, kernel, handle)} when {@code GetConsoleMode}
   * returns 0 (not a real console).
   * Covers the {@code IOException("System.in is not a real Windows console…")} branch.
   */
  @Test
  void forSystem_consoleModeZero_throwsIOException() {
    when(kernel.GetConsoleMode(any(), any())).thenReturn(0);
    assertThrows(IOException.class,
        () -> RawInputMenuNavigator.forSystem(System.in, out, kernel, handle));
  }

  /**
   * Tests {@code forSystem(in, out, kernel, handle)} when {@code GetConsoleMode}
   * returns non-zero (real console).
   * Covers the {@code return new RawInputMenuNavigator(…)} success branch.
   */
  @Test
  void forSystem_consoleModeNonZero_returnsNavigator() throws IOException {
    when(kernel.GetConsoleMode(any(), any())).thenAnswer(inv -> {
      IntByReference ref = inv.getArgument(1);
      ref.setValue(0x0003);
      return 1;
    });
    when(kernel.SetConsoleMode(any(), anyInt())).thenReturn(1);
    RawInputMenuNavigator nav = RawInputMenuNavigator.forSystem(System.in, out, kernel, handle);
    assertNotNull(nav);
  }

  // ── constant values ───────────────────────────────────────────────────────

  /**
   * Verifies that all key-code and Windows API constants carry expected values.
   */
  @Test
  void constants_haveExpectedValues() {
    assertEquals(27, RawInputMenuNavigator.KEY_ESC);
    assertEquals(91, RawInputMenuNavigator.KEY_BRACKET);
    assertEquals(65, RawInputMenuNavigator.KEY_UP);
    assertEquals(66, RawInputMenuNavigator.KEY_DOWN);
    assertEquals(13, RawInputMenuNavigator.KEY_ENTER);
    assertEquals(10, RawInputMenuNavigator.KEY_LF);
    assertEquals(9, RawInputMenuNavigator.KEY_TAB);
    assertEquals(4, RawInputMenuNavigator.EXTRA_LINES);
    assertEquals(-10, RawInputMenuNavigator.STD_INPUT_HANDLE);
    assertEquals(0x0002, RawInputMenuNavigator.ENABLE_LINE_INPUT);
    assertEquals(0x0004, RawInputMenuNavigator.ENABLE_ECHO_INPUT);
    assertEquals(0x0200, RawInputMenuNavigator.ENABLE_VIRTUAL_TERMINAL_INPUT);
  }
}
