/**
 * @file AuthMenu.java
 * @brief Console menu for user authentication: Login, Register, and Guest Mode.
 */
package com.careertracker.ui;

import com.careertracker.service.ServiceException;
import com.careertracker.service.UserService;

/**
 * Console menu for user authentication: Login, Register, and Guest Mode.
 *
 * <p>Encapsulates (Encapsulation principle) all authentication UI logic.
 * Depends on {@link UserService} abstraction (Dependency Inversion).</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class AuthMenu {

  /** Console helper for I/O operations. */
  private final ConsoleHelper helper;

  /** The user service for authentication operations. */
  private final UserService userService;

  /**
   * Constructs an AuthMenu with injectable I/O and service dependencies.
   *
   * @param helper      the console helper (injectable for testing)
   * @param userService the service to use for authentication
   */
  public AuthMenu(ConsoleHelper helper, UserService userService) {
    this.helper = helper;
    this.userService = userService;
  }

  /**
   * Displays the authentication menu and loops until the user is authenticated or exits.
   *
   * @return {@code true} if the user authenticated successfully (or chose Guest Mode),
   *         {@code false} if the user chose to exit the application
   */
  public boolean show() {
    while (true) {
      int choice = helper.showMenu(
          "Welcome to Personal Career Tracker",
          1, 4,
          "Login",
          "Register",
          "Continue as Guest",
          "Exit");
      switch (choice) {
        case 1:
          if (doLogin()) {
            return true;
          }
          break;
        case 2:
          doRegister();
          break;
        case 3:
          userService.loginAsGuest();
          return true;
        default:
          return false;
      }
    }
  }

  /**
   * Handles the login sub-flow: reads credentials and calls the service.
   *
   * @return {@code true} if login succeeded, {@code false} otherwise
   */
  private boolean doLogin() {
    helper.printHeader("Login");
    String username = helper.readNonEmpty("Username:");
    String password = helper.readNonEmpty("Password:");
    try {
      userService.login(username, password);
      helper.printSuccess("Welcome back, " + username + "!");
      return true;
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
      return false;
    }
  }

  /**
   * Handles the registration sub-flow: reads user data and calls the service.
   *
   * <p>On success the user is prompted to log in. On failure an error is displayed.</p>
   */
  private void doRegister() {
    helper.printHeader("Register New Account");
    String username = helper.readNonEmpty("Choose a username:");
    String password = helper.readNonEmpty("Choose a password:");
    String email = helper.readLine("Email (optional):").trim();
    try {
      userService.register(username, password, email);
      helper.printSuccess("Account created! Please log in.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }
}
