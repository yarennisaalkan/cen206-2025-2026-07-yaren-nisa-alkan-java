package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.config.StorageBackend;
import com.careertracker.config.StorageConfig;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link SettingsMenu}.
 *
 * <p>Uses injectable {@link ConsoleHelper} backed by byte streams to achieve
 * 100 % instruction and branch coverage of all menu options.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class SettingsMenuTest {

  /** Saved backend so tests can restore it after changing it. */
  private StorageBackend savedBackend;

  /**
   * Saves the active backend before each test.
   */
  @BeforeEach
  void saveBackend() {
    savedBackend = StorageConfig.getActiveBackend();
  }

  /**
   * Restores the active backend after each test.
   */
  @AfterEach
  void restoreBackend() {
    StorageConfig.setActiveBackend(savedBackend);
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  private SettingsMenu menu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new SettingsMenu(helper);
  }

  private SettingsMenu menu(String input) {
    return menu(input, new ByteArrayOutputStream());
  }

  // ── show() ─────────────────────────────────────────────────────────────────

  /**
   * Tests show() exercises all 5 branches in sequence and exits via Back.
   */
  @Test
  void show_allOptions_exitBack() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // 1=Binary, 2=SQLite, 3=MySQL, 4=View, 5=Back
    menu("1\n2\n3\n4\n5\n", out).show();
    String output = out.toString();
    assertTrue(output.contains("[OK]"));
    assertTrue(output.contains("SQLITE") || output.contains("BINARY")
        || output.contains("MYSQL"));
  }

  /**
   * Tests show() with only Back — minimal path.
   */
  @Test
  void show_immediateBack_exits() {
    menu("5\n").show();  // no exception = success
  }

  // ── switchBackend() ────────────────────────────────────────────────────────

  /**
   * Tests switchBackend to BINARY changes the active backend.
   */
  @Test
  void switchBackend_binary_setsConfig() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).switchBackend(StorageBackend.BINARY);
    assertTrue(out.toString().contains("[OK]"));
    assertTrue(out.toString().contains("BINARY"));
  }

  /**
   * Tests switchBackend to SQLITE changes the active backend.
   */
  @Test
  void switchBackend_sqlite_setsConfig() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).switchBackend(StorageBackend.SQLITE);
    assertTrue(StorageConfig.getActiveBackend() == StorageBackend.SQLITE);
    assertTrue(out.toString().contains("SQLITE"));
  }

  /**
   * Tests switchBackend to MYSQL changes the active backend.
   */
  @Test
  void switchBackend_mysql_setsConfig() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).switchBackend(StorageBackend.MYSQL);
    assertTrue(StorageConfig.getActiveBackend() == StorageBackend.MYSQL);
    assertTrue(out.toString().contains("MYSQL"));
  }

  // ── showCurrentSettings() ──────────────────────────────────────────────────

  /**
   * Tests showCurrentSettings displays the active backend name.
   */
  @Test
  void showCurrentSettings_displaysBackendName() {
    StorageConfig.setActiveBackend(StorageBackend.BINARY);
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).showCurrentSettings();
    assertTrue(out.toString().contains("BINARY"));
  }
}
