/**
 * @file SettingsMenu.java
 * @brief Console menu for runtime storage backend configuration (Strategy pattern).
 */
package com.careertracker.ui;

import com.careertracker.config.StorageBackend;
import com.careertracker.config.StorageConfig;

/**
 * Console menu for application settings.
 *
 * <p>Allows the user to switch the active storage backend at runtime —
 * Binary, SQLite, or MySQL — without restarting the application.
 * Demonstrates the Strategy pattern: the backend is switched by changing
 * {@link StorageConfig}, and {@link com.careertracker.repository.RepositoryFactory}
 * returns the new implementation on the next call.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class SettingsMenu {

  /** Console helper for I/O operations. */
  private final ConsoleHelper helper;

  /**
   * Constructs a SettingsMenu with the given console helper.
   *
   * @param helper the console helper (injectable for testing)
   */
  public SettingsMenu(ConsoleHelper helper) {
    this.helper = helper;
  }

  /**
   * Displays the settings menu loop until the user chooses Back.
   */
  public void show() {
    while (true) {
      String active = StorageConfig.getActiveBackend().name();
      int choice = helper.showMenu(
          "Settings  [Storage: " + active + "]",
          1, 5,
          "Switch to Binary  (.bin file storage)",
          "Switch to SQLite  (local .db file)",
          "Switch to MySQL   (Docker container)",
          "View current settings",
          "Back");
      switch (choice) {
        case 1:
          switchBackend(StorageBackend.BINARY);
          break;
        case 2:
          switchBackend(StorageBackend.SQLITE);
          break;
        case 3:
          switchBackend(StorageBackend.MYSQL);
          break;
        case 4:
          showCurrentSettings();
          break;
        default:
          return;
      }
    }
  }

  /**
   * Switches to the specified storage backend and persists the selection.
   *
   * @param backend the backend to activate
   */
  void switchBackend(StorageBackend backend) {
    StorageConfig.setActiveBackend(backend);
    helper.printSuccess("Storage backend switched to: " + backend.name());
    helper.printInfo("Note: existing data is NOT migrated between backends.");
  }

  /**
   * Displays the current storage configuration details.
   */
  void showCurrentSettings() {
    helper.printHeader("Current Settings");
    helper.println("  Active backend : " + StorageConfig.getActiveBackend().name());
    helper.println("  Properties file: " + StorageConfig.getPropertiesPath());
  }
}
