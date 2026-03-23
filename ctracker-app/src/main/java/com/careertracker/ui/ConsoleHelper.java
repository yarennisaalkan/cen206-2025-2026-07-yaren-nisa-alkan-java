/**
 * @file ConsoleHelper.java
 * @brief Console I/O utility wrapping Scanner and PrintStream for all menu I/O.
 */
package com.careertracker.ui;

import java.io.PrintStream;
import java.util.Scanner;

/**
 * Console I/O utility that wraps a {@link Scanner} and {@link PrintStream}.
 *
 * <p>Menus depend on this class for all input/output, enabling full
 * testability via {@link java.io.ByteArrayInputStream} injection.</p>
 *
 * <p>ANSI colour constants are kept as public statics so callers can
 * compose styled messages when needed.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class ConsoleHelper {

  /** ANSI escape code to clear screen. */
  public static final String CLEAR = "\033[H\033[2J";

  /** ANSI code for reset. */
  public static final String RESET = "\033[0m";

  /** ANSI code for bold. */
  public static final String BOLD = "\033[1m";

  /** ANSI code for cyan colour. */
  public static final String CYAN = "\033[36m";

  /** ANSI code for green colour. */
  public static final String GREEN = "\033[32m";

  /** ANSI code for yellow colour. */
  public static final String YELLOW = "\033[33m";

  /** ANSI code for red colour. */
  public static final String RED = "\033[31m";

  /** Width of separator lines. */
  static final int LINE_WIDTH = 56;

  /** The input scanner. */
  private final Scanner scanner;

  /** The output stream. */
  private final PrintStream out;

  /**
   * Optional menu navigator for arrow-key / Tab navigation.
   * {@code null} when falling back to numbered input.
   */
  private final MenuNavigator navigator;

  /**
   * Constructs a ConsoleHelper with the given I/O dependencies and no arrow-key navigator.
   *
   * <p>Equivalent to {@code ConsoleHelper(scanner, out, null)}.
   * Used by all existing tests.</p>
   *
   * @param scanner the input scanner (inject {@code new Scanner(System.in)} in production)
   * @param out     the output stream (inject {@code System.out} in production)
   */
  public ConsoleHelper(Scanner scanner, PrintStream out) {
    this(scanner, out, null);
  }

  /**
   * Constructs a ConsoleHelper with I/O dependencies and an optional menu navigator.
   *
   * <p>When {@code navigator} is non-null, {@link #showMenu} delegates selection
   * to it for interactive arrow-key / Tab navigation.  When {@code null}, a
   * numbered-input fallback is used instead.</p>
   *
   * @param scanner   the input scanner
   * @param out       the output stream
   * @param navigator optional {@link MenuNavigator}; {@code null} for plain numbered menus
   */
  public ConsoleHelper(Scanner scanner, PrintStream out, MenuNavigator navigator) {
    this.scanner = scanner;
    this.out = out;
    this.navigator = navigator;
  }

  /**
   * Prints a styled section header with the application banner and a title.
   *
   * @param title the section title displayed after the banner
   */
  public void printHeader(String title) {
    out.println(BOLD + CYAN + "=".repeat(LINE_WIDTH) + RESET);
    out.println(BOLD + CYAN + "  CAREER TRACKER  |  " + title + RESET);
    out.println(BOLD + CYAN + "=".repeat(LINE_WIDTH) + RESET);
  }

  /**
   * Prints a horizontal separator line.
   */
  public void printSeparator() {
    out.println("-".repeat(LINE_WIDTH));
  }

  /**
   * Prints a success message prefixed with {@code [OK]}.
   *
   * @param message the success text to display
   */
  public void printSuccess(String message) {
    out.println(GREEN + "[OK] " + message + RESET);
  }

  /**
   * Prints an error message prefixed with {@code [ERROR]}.
   *
   * @param message the error text to display
   */
  public void printError(String message) {
    out.println(RED + "[ERROR] " + message + RESET);
  }

  /**
   * Prints an informational message prefixed with {@code [INFO]}.
   *
   * @param message the info text to display
   */
  public void printInfo(String message) {
    out.println(YELLOW + "[INFO] " + message + RESET);
  }

  /**
   * Prints a line of text followed by a newline.
   *
   * @param msg the message to print
   */
  public void println(String msg) {
    out.println(msg);
  }

  /**
   * Prints text without a trailing newline.
   *
   * @param msg the message to print
   */
  public void print(String msg) {
    out.print(msg);
  }

  /**
   * Prints a prompt and reads one raw line of input.
   *
   * @param prompt the prompt text shown before the cursor
   * @return the line read from the scanner (may be empty or blank)
   */
  public String readLine(String prompt) {
    out.print(CYAN + prompt + RESET + " ");
    return scanner.nextLine();
  }

  /**
   * Repeatedly prompts until the user provides a non-blank string.
   *
   * @param prompt the prompt text
   * @return trimmed non-empty string entered by the user
   */
  public String readNonEmpty(String prompt) {
    while (true) {
      String line = readLine(prompt).trim();
      if (!line.isEmpty()) {
        return line;
      }
      printError("Input cannot be empty. Please try again.");
    }
  }

  /**
   * Displays a menu and returns the user's selection.
   *
   * <p>When a {@link MenuNavigator} was supplied at construction time the call
   * is delegated to it, enabling interactive arrow-key / Tab navigation.
   * Otherwise a numbered list is printed and {@link #readChoice} is used to
   * validate keyboard input.</p>
   *
   * <p>The return value is always in the range {@code [min, max]} regardless
   * of which navigation mode is active.</p>
   *
   * @param title   the menu title printed above the options
   * @param min     the minimum accepted / returned value (inclusive)
   * @param max     the maximum accepted / returned value (inclusive)
   * @param options the option labels (varargs); each gets a 1-based index offset by {@code min-1}
   * @return the validated integer choice in {@code [min, max]}
   */
  public int showMenu(String title, int min, int max, String... options) {
    if (navigator != null) {
      return navigator.select(title, options) + min - 1;
    }
    out.println();
    out.println(BOLD + CYAN + "=== " + title + " ===" + RESET);
    for (int i = 0; i < options.length; i++) {
      out.println("  " + YELLOW + "[" + (i + min) + "]" + RESET + " " + options[i]);
    }
    out.println();
    return readChoice("Choose [" + min + "-" + max + "]:", min, max);
  }

  /**
   * Repeatedly prompts until the user enters a valid integer within {@code [min, max]}.
   *
   * @param prompt the prompt text
   * @param min    minimum accepted value (inclusive)
   * @param max    maximum accepted value (inclusive)
   * @return the validated integer
   */
  public int readChoice(String prompt, int min, int max) {
    while (true) {
      String line = readLine(prompt).trim();
      try {
        int val = Integer.parseInt(line);
        if (val >= min && val <= max) {
          return val;
        }
        printError("Please enter a number between " + min + " and " + max + ".");
      } catch (NumberFormatException e) {
        printError("Invalid input — please enter a number.");
      }
    }
  }

  /**
   * Repeatedly prompts until the user enters a positive integer (greater than zero).
   *
   * @param prompt the prompt text
   * @return a positive integer
   */
  public int readPositiveInt(String prompt) {
    while (true) {
      String line = readLine(prompt).trim();
      try {
        int val = Integer.parseInt(line);
        if (val > 0) {
          return val;
        }
        printError("Please enter a positive number.");
      } catch (NumberFormatException e) {
        printError("Invalid input — please enter a number.");
      }
    }
  }

  /**
   * Returns the underlying scanner.
   *
   * @return the scanner
   */
  public Scanner getScanner() {
    return scanner;
  }

  /**
   * Returns the underlying print stream.
   *
   * @return the print stream
   */
  public PrintStream getOut() {
    return out;
  }

  /**
   * Returns the optional {@link MenuNavigator}, or {@code null} if none was supplied.
   *
   * @return the navigator, may be {@code null}
   */
  public MenuNavigator getNavigator() {
    return navigator;
  }
}
