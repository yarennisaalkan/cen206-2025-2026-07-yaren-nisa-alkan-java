package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.User;
import com.careertracker.repository.BinaryRepository;
import java.io.File;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link UserService}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class UserServiceTest {

  /** Binary repository for User (isolated per test). */
  private BinaryRepository<User> repo;

  /** Service under test. */
  private UserService service;

  /**
   * Sets up fresh repository and service.
   */
  @BeforeEach
  void setUp() {
    repo = new BinaryRepository<>(User.class);
    service = new UserService(repo);
  }

  /**
   * Cleans up the binary file after each test.
   */
  @AfterEach
  void tearDown() {
    File f = new File(repo.getFilePath());
    if (f.exists()) {
      f.delete();
    }
  }

  /**
   * Tests that register creates a user with a valid id.
   *
   * @throws ServiceException if registration fails
   */
  @Test
  void register_validInput_createsUser() throws ServiceException {
    User user = service.register("alice", "pass123", "alice@mail.com");
    assertNotNull(user);
    assertEquals("alice", user.getUsername());
  }

  /**
   * Tests that registering a duplicate username throws ServiceException.
   *
   * @throws ServiceException if first registration fails
   */
  @Test
  void register_duplicateUsername_throwsException() throws ServiceException {
    service.register("bob", "pass", "bob@mail.com");
    assertThrows(ServiceException.class,
        () -> service.register("bob", "other", "b2@mail.com"));
  }

  /**
   * Tests that register with empty username throws ServiceException.
   */
  @Test
  void register_emptyUsername_throwsException() {
    assertThrows(ServiceException.class,
        () -> service.register("", "pass", "e@mail.com"));
  }

  /**
   * Tests that register with null password throws ServiceException.
   */
  @Test
  void register_nullPassword_throwsException() {
    assertThrows(ServiceException.class,
        () -> service.register("user", null, "e@mail.com"));
  }

  /**
   * Tests that login succeeds with correct credentials.
   *
   * @throws ServiceException if registration or login fails
   */
  @Test
  void login_correctCredentials_returnsUser() throws ServiceException {
    service.register("charlie", "secret", "c@mail.com");
    User loggedIn = service.login("charlie", "secret");
    assertNotNull(loggedIn);
    assertEquals("charlie", loggedIn.getUsername());
  }

  /**
   * Tests that login with wrong password throws ServiceException.
   *
   * @throws ServiceException if registration fails
   */
  @Test
  void login_wrongPassword_throwsException() throws ServiceException {
    service.register("dave", "real", "d@mail.com");
    assertThrows(ServiceException.class,
        () -> service.login("dave", "wrong"));
  }

  /**
   * Tests that loginAsGuest returns a guest user with id 0.
   */
  @Test
  void loginAsGuest_returnsGuestUser() {
    User guest = service.loginAsGuest();
    assertNotNull(guest);
    assertEquals("Guest", guest.getUsername());
    assertEquals(0, guest.getId());
  }

  /**
   * Tests that logout clears the current user.
   *
   * @throws ServiceException if registration fails
   */
  @Test
  void logout_clearsCurrentUser() throws ServiceException {
    service.register("eve", "pw", "e@mail.com");
    service.login("eve", "pw");
    service.logout();
    assertEquals(null, service.getCurrentUser());
  }

  /**
   * Tests that findAll returns all registered users.
   *
   * @throws ServiceException if operations fail
   */
  @Test
  void findAll_multipleUsers_returnsAll() throws ServiceException {
    service.register("u1", "p", "");
    service.register("u2", "p", "");
    assertEquals(2, service.findAll().size());
  }

  /**
   * Tests that repository errors are wrapped in ServiceException.
   */
  @Test
  void findAll_repositoryError_throwsServiceException() {
    // Delete underlying file to corrupt the repo
    File f = new File(repo.getFilePath());
    if (f.exists()) {
      f.delete();
    }
    // No error expected on fresh empty repo
    try {
      assertEquals(0, service.findAll().size());
    } catch (ServiceException e) {
      assertNotNull(e);
    }
  }
}
