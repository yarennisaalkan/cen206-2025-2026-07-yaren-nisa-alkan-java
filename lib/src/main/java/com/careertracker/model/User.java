/**
 * @file User.java
 * @brief Represents a system user with authentication credentials.
 */
package com.careertracker.model;


/**
 * Represents a system user with authentication credentials.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class User extends BaseEntity {

  /** Serial version UID for serialization compatibility. */
  private static final long serialVersionUID = 1L;

  /** Username used for login. */
  private String username;

  /** Password (stored as-is; hashing not in scope for this project). */
  private String password;

  /** Email address of the user. */
  private String email;

  /**
   * Default constructor.
   */
  public User() {
    super();
  }

  /**
   * Convenience constructor.
   *
   * @param username the login name
   * @param password the secret password
   * @param email    the email address
   */
  public User(String username, String password, String email) {
    super();
    this.username = username;
    this.password = password;
    this.email = email;
  }

  /**
   * Returns the username.
   *
   * @return username
   */
  public String getUsername() {
    return username;
  }

  /**
   * Sets the username.
   *
   * @param username the login name
   */
  public void setUsername(String username) {
    this.username = username;
  }

  /**
   * Returns the password.
   *
   * @return password
   */
  public String getPassword() {
    return password;
  }

  /**
   * Sets the password.
   *
   * @param password the secret password
   */
  public void setPassword(String password) {
    this.password = password;
  }

  /**
   * Returns the email address.
   *
   * @return email
   */
  public String getEmail() {
    return email;
  }

  /**
   * Sets the email address.
   *
   * @param email the email address
   */
  public void setEmail(String email) {
    this.email = email;
  }

  /**
   * Returns a human-readable string representation.
   *
   * @return string representation
   */
  @Override
  public String toString() {
    return "User{id=" + getId() + ", username='" + username + "', email='" + email + "'}";
  }

  /**
   * Checks equality based on username (case-insensitive).
   *
   * @param obj the object to compare
   * @return true if same username
   */
  @Override
  public boolean equals(Object obj) {
    if (!super.equals(obj)) {
      return false;
    }
    User other = (User) obj;
    return username != null && username.equalsIgnoreCase(other.username);
  }

  /**
   * Returns hash code based on username.
   *
   * @return hash code
   */
  @Override
  public int hashCode() {
    return username == null ? 0 : username.toLowerCase().hashCode();
  }
}
