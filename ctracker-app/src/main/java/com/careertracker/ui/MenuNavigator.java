/**
 * @file MenuNavigator.java
 * @brief Strategy interface for interactive console menu navigation (Strategy pattern).
 */
package com.careertracker.ui;

/**
 * Strategy interface for interactive console menu navigation.
 *
 * <p>Decouples menu rendering and key-reading from the rest of the UI
 * so that the implementation can be swapped (e.g. numbered input vs.
 * arrow-key navigation) without touching any menu class.</p>
 *
 * <p>Implementations must be thread-compatible with the calling menu
 * loop but are not required to be thread-safe across concurrent calls.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 * @see JLineMenuNavigator
 */
public interface MenuNavigator {

  /**
   * Presents an interactive menu and blocks until the user confirms a selection.
   *
   * @param title   the menu heading shown above the options
   * @param options the option labels; must contain at least one element
   * @return 1-based index of the confirmed option (1 = first option)
   */
  int select(String title, String[] options);
}
