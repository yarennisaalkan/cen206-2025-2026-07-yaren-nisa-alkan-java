/**
 * @file UserService.java
 * @brief Service for user authentication operations: register, login, guest mode.
 */
package com.careertracker.service;

import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for user authentication operations: register, login, guest mode.
 *
 * <p>Depends on {@link IRepository} abstraction — not on any concrete implementation
 * (Dependency Inversion Principle).</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class UserService {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);

  /** Repository for persisting User entities. */
  private final IRepository<User> repository;

  /** Currently logged-in user, or null for guest mode. */
  private User currentUser;

  /**
   * Constructs a UserService with the given repository.
   *
   * @param repository the IRepository implementation to use
   */
  public UserService(IRepository<User> repository) {
    this.repository = repository;
  }

  /**
   * Registers a new user with the given credentials.
   *
   * @param username the desired username
   * @param password the desired password
   * @param email    the user's email address
   * @return the registered User
   * @throws ServiceException if username is already taken or inputs are invalid
   */
  public User register(String username, String password, String email)
      throws ServiceException {
    if (username == null || username.trim().isEmpty()) {
      throw new ServiceException("Username cannot be empty.");
    }
    if (password == null || password.trim().isEmpty()) {
      throw new ServiceException("Password cannot be empty.");
    }
    try {
      List<User> all = repository.findAll();
      for (User u : all) {
        if (u.getUsername().equalsIgnoreCase(username)) {
          throw new ServiceException("Username already taken: " + username);
        }
      }
      User user = new User(username.trim(), password, email);
      repository.save(user);
      LOGGER.info("Registered new user: {}", username);
      return user;
    } catch (RepositoryException e) {
      throw new ServiceException("Registration failed: " + e.getMessage(), e);
    }
  }

  /**
   * Authenticates a user with username and password.
   *
   * @param username the username to log in with
   * @param password the password to verify
   * @return the authenticated User
   * @throws ServiceException if credentials do not match
   */
  public User login(String username, String password) throws ServiceException {
    try {
      List<User> all = repository.findAll();
      for (User u : all) {
        if (u.getUsername().equalsIgnoreCase(username)
            && u.getPassword().equals(password)) {
          currentUser = u;
          LOGGER.info("User logged in: {}", username);
          return u;
        }
      }
      throw new ServiceException("Invalid username or password.");
    } catch (RepositoryException e) {
      throw new ServiceException("Login failed: " + e.getMessage(), e);
    }
  }

  /**
   * Activates guest mode (no authentication).
   *
   * @return a transient guest User with id=0
   */
  public User loginAsGuest() {
    User guest = new User("Guest", "", "");
    guest.setId(0);
    currentUser = guest;
    LOGGER.info("Logged in as guest.");
    return guest;
  }

  /**
   * Returns the currently logged-in user.
   *
   * @return current user, or null if not logged in
   */
  public User getCurrentUser() {
    return currentUser;
  }

  /**
   * Logs out the current user.
   */
  public void logout() {
    LOGGER.info("User logged out: {}",
        currentUser != null ? currentUser.getUsername() : "none");
    currentUser = null;
  }

  /**
   * Finds a user by id.
   *
   * @param id the user id
   * @return the found user or null
   * @throws ServiceException if the repository fails
   */
  public User findById(int id) throws ServiceException {
    try {
      return repository.findById(id);
    } catch (RepositoryException e) {
      throw new ServiceException("Could not find user id=" + id, e);
    }
  }

  /**
   * Returns all registered users.
   *
   * @return list of all users
   * @throws ServiceException if the repository fails
   */
  public List<User> findAll() throws ServiceException {
    try {
      return repository.findAll();
    } catch (RepositoryException e) {
      throw new ServiceException("Could not retrieve users.", e);
    }
  }
}
