package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link ConsoleHelper}.
 *
 * <p>Achieves 100 % instruction and branch coverage by injecting
 * controlled {@link ByteArrayInputStream} / {@link ByteArrayOutputStream} pairs.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class ConsoleHelperTest {

  // ── helpers ────────────────────────────────────────────────────────────────

  /** Creates a ConsoleHelper with the given input text. */
  private ConsoleHelper helper(String input, ByteArrayOutputStream out) {
    return new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
  }

  /** Creates a ConsoleHelper whose output is silently discarded. */
  private ConsoleHelper helper(String input) {
    return helper(input, new ByteArrayOutputStream());
  }

  // ── ANSI constants ─────────────────────────────────────────────────────────

  /**
   * Verifies ANSI constant values are set correctly.
   */
  @Test
  void ansiConstants_haveCorrectValues() {
    assertEquals("\033[H\033[2J", ConsoleHelper.CLEAR);
    assertEquals("\033[0m", ConsoleHelper.RESET);
    assertEquals("\033[1m", ConsoleHelper.BOLD);
    assertEquals("\033[36m", ConsoleHelper.CYAN);
    assertEquals("\033[32m", ConsoleHelper.GREEN);
    assertEquals("\033[33m", ConsoleHelper.YELLOW);
    assertEquals("\033[31m", ConsoleHelper.RED);
    assertEquals(56, ConsoleHelper.LINE_WIDTH);
  }

  // ── print methods ──────────────────────────────────────────────────────────

  /**
   * Tests printHeader writes the title to the output stream.
   */
  @Test
  void printHeader_containsTitle() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    helper("", out).printHeader("My Section");
    assertTrue(out.toString().contains("My Section"));
  }

  /**
   * Tests printSeparator writes a separator line.
   */
  @Test
  void printSeparator_writesDashes() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    helper("", out).printSeparator();
    assertTrue(out.toString().contains("-"));
  }

  /**
   * Tests printSuccess writes [OK] prefix.
   */
  @Test
  void printSuccess_containsOkTag() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    helper("", out).printSuccess("Done");
    assertTrue(out.toString().contains("[OK]"));
    assertTrue(out.toString().contains("Done"));
  }

  /**
   * Tests printError writes [ERROR] prefix.
   */
  @Test
  void printError_containsErrorTag() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    helper("", out).printError("Oops");
    assertTrue(out.toString().contains("[ERROR]"));
    assertTrue(out.toString().contains("Oops"));
  }

  /**
   * Tests printInfo writes [INFO] prefix.
   */
  @Test
  void printInfo_containsInfoTag() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    helper("", out).printInfo("Note");
    assertTrue(out.toString().contains("[INFO]"));
    assertTrue(out.toString().contains("Note"));
  }

  /**
   * Tests println writes text followed by newline.
   */
  @Test
  void println_writesMessage() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    helper("", out).println("hello");
    assertTrue(out.toString().contains("hello"));
  }

  /**
   * Tests print writes text without trailing newline.
   */
  @Test
  void print_writesMessage() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    helper("", out).print("hi");
    assertTrue(out.toString().contains("hi"));
  }

  // ── readLine ───────────────────────────────────────────────────────────────

  /**
   * Tests readLine returns the line entered by the user.
   */
  @Test
  void readLine_returnsInput() {
    assertEquals("hello world", helper("hello world\n").readLine("Prompt:"));
  }

  // ── readNonEmpty ───────────────────────────────────────────────────────────

  /**
   * Tests readNonEmpty returns non-blank input on first try.
   */
  @Test
  void readNonEmpty_returnsOnFirstValidInput() {
    assertEquals("Java", helper("Java\n").readNonEmpty("Enter:"));
  }

  /**
   * Tests readNonEmpty loops past blank lines until non-empty input is given.
   * Covers the isEmpty=true branch of the while loop.
   */
  @Test
  void readNonEmpty_loopsPastBlanks() {
    // first two lines are blank, third is valid
    assertEquals("result", helper("\n  \nresult\n").readNonEmpty("Enter:"));
  }

  // ── readChoice ─────────────────────────────────────────────────────────────

  /**
   * Tests readChoice accepts a valid in-range integer.
   */
  @Test
  void readChoice_validInput_returnsValue() {
    assertEquals(3, helper("3\n").readChoice("Choose:", 1, 5));
  }

  /**
   * Tests readChoice loops past a value below min.
   * Covers the val &lt; min branch (left side of compound condition is false).
   */
  @Test
  void readChoice_belowMin_loopsAndAccepts() {
    // "0" is below min=1, then "2" is valid
    assertEquals(2, helper("0\n2\n").readChoice("Choose:", 1, 3));
  }

  /**
   * Tests readChoice loops past a value above max.
   * Covers the val &gt; max branch (left side true, right side false).
   */
  @Test
  void readChoice_aboveMax_loopsAndAccepts() {
    // "9" is above max=3, then "2" is valid
    assertEquals(2, helper("9\n2\n").readChoice("Choose:", 1, 3));
  }

  /**
   * Tests readChoice loops past non-numeric input.
   * Covers the NumberFormatException branch.
   */
  @Test
  void readChoice_nonNumeric_loopsAndAccepts() {
    assertEquals(1, helper("abc\n1\n").readChoice("Choose:", 1, 3));
  }

  // ── showMenu ───────────────────────────────────────────────────────────────

  /**
   * Tests showMenu prints all options and reads a valid choice.
   */
  @Test
  void showMenu_displaysOptionsAndReturnsChoice() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    int result = helper("2\n", out).showMenu("Test Menu", 1, 3, "A", "B", "C");
    assertEquals(2, result);
    String output = out.toString();
    assertTrue(output.contains("Test Menu"));
    assertTrue(output.contains("A"));
    assertTrue(output.contains("B"));
    assertTrue(output.contains("C"));
  }

  // ── readPositiveInt ────────────────────────────────────────────────────────

  /**
   * Tests readPositiveInt accepts a positive integer on first try.
   */
  @Test
  void readPositiveInt_validInput_returnsValue() {
    assertEquals(7, helper("7\n").readPositiveInt("ID:"));
  }

  /**
   * Tests readPositiveInt loops past zero and negative values.
   * Covers the val-not-positive branch.
   */
  @Test
  void readPositiveInt_nonPositive_loops() {
    // "0" and "-1" are invalid, then "5" is valid
    assertEquals(5, helper("0\n-1\n5\n").readPositiveInt("ID:"));
  }

  /**
   * Tests readPositiveInt loops past non-numeric input.
   * Covers the NumberFormatException branch.
   */
  @Test
  void readPositiveInt_nonNumeric_loops() {
    assertEquals(3, helper("x\n3\n").readPositiveInt("ID:"));
  }

  // ── getters ────────────────────────────────────────────────────────────────

  /**
   * Tests getScanner returns the injected scanner.
   */
  @Test
  void getScanner_returnsInjectedScanner() {
    Scanner sc = new Scanner(new ByteArrayInputStream("".getBytes()));
    ConsoleHelper ch = new ConsoleHelper(sc, System.out);
    assertSame(sc, ch.getScanner());
  }

  /**
   * Tests getOut returns the injected print stream.
   */
  @Test
  void getOut_returnsInjectedPrintStream() {
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    PrintStream ps = new PrintStream(bos);
    ConsoleHelper ch = new ConsoleHelper(new Scanner(new ByteArrayInputStream("".getBytes())), ps);
    assertSame(ps, ch.getOut());
    assertNotNull(ch.getOut());
  }

  // ── 3-arg constructor and MenuNavigator ────────────────────────────────────

  /**
   * Tests the 3-arg constructor stores the navigator and getNavigator returns it.
   */
  @Test
  void threeArgConstructor_getNavigator_returnsSameInstance() {
    MenuNavigator nav = (title, opts) -> 1;
    Scanner sc = new Scanner(new ByteArrayInputStream("".getBytes()));
    ConsoleHelper ch = new ConsoleHelper(sc, System.out, nav);
    assertSame(nav, ch.getNavigator());
  }

  /**
   * Tests the 2-arg constructor leaves navigator null.
   */
  @Test
  void twoArgConstructor_getNavigator_returnsNull() {
    ConsoleHelper ch = helper("");
    assertNull(ch.getNavigator());
  }

  /**
   * Tests showMenu delegates to navigator when one is present.
   * The navigator returns 1 for any input, so result is min + 1 - 1 = min.
   */
  @Test
  void showMenu_withNavigator_delegatesToNavigator() {
    // Navigator always selects first option (1-based index 1)
    MenuNavigator nav = (title, opts) -> 2; // selects second option
    Scanner sc = new Scanner(new ByteArrayInputStream("".getBytes()));
    ByteArrayOutputStream bos = new ByteArrayOutputStream();
    ConsoleHelper ch = new ConsoleHelper(sc, new PrintStream(bos), nav);
    // min=1 → result = navigator.select() + min - 1 = 2 + 1 - 1 = 2
    assertEquals(2, ch.showMenu("Test", 1, 3, "A", "B", "C"));
  }

  /**
   * Tests showMenu with navigator and non-default min offset.
   * navigator returns 1 → result = 1 + min - 1 = min.
   */
  @Test
  void showMenu_withNavigatorAndMinOffset_appliesOffset() {
    MenuNavigator nav = (title, opts) -> 1;
    Scanner sc = new Scanner(new ByteArrayInputStream("".getBytes()));
    ConsoleHelper ch = new ConsoleHelper(sc, System.out, nav);
    // min=3 → result = 1 + 3 - 1 = 3
    assertEquals(3, ch.showMenu("Test", 3, 5, "X", "Y", "Z"));
  }

  /**
   * Tests showMenu without navigator uses numbered-input fallback.
   * Covers the {@code navigator == null} branch in showMenu.
   */
  @Test
  void showMenu_withoutNavigator_usesNumberedInput() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    int result = helper("2\n", out).showMenu("Fallback", 1, 3, "A", "B", "C");
    assertEquals(2, result);
    assertTrue(out.toString().contains("Fallback"));
  }
}
