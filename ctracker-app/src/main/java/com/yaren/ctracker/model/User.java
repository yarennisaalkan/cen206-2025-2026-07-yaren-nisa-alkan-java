/**
 * @file User.java
 * @brief Entity class representing a registered user of the Personal Career Tracker.
 */
package com.yaren.ctracker.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @class User
 * @brief Represents a user account in the Personal Career Tracker.
 * @details Stores authentication and profile data for a single user.
 *          Passwords are expected to be stored in hashed form – the application
 *          layer is responsible for hashing before persisting.
 * @author yarennisaalkan
 */
public class User extends BaseEntity implements Serializable {

    /** Serialisation version identifier. */
    private static final long serialVersionUID = 1L;

    /** Unique username chosen by the user. */
    private String username;

    /** Unique e-mail address of the user. */
    private String email;

    /** Hashed password of the user. */
    private String password;

    // -----------------------------------------------------------------------
    // Constructors
    // -----------------------------------------------------------------------

    /**
     * @brief Default constructor.
     */
    public User() {
        super();
    }

    /**
     * @brief Parametrised constructor.
     * @param id        The entity identifier.
     * @param createdAt The creation timestamp.
     * @param updatedAt The last-update timestamp.
     * @param username  The unique username.
     * @param email     The unique e-mail address.
     * @param password  The hashed password.
     */
    public User(Long id, LocalDateTime createdAt, LocalDateTime updatedAt,
                String username, String email, String password) {
        super(id, createdAt, updatedAt);
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // -----------------------------------------------------------------------
    // Abstract-method implementations
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the user's unique identifier.
     * @return The id of this user.
     */
    @Override
    public Long getId() {
        return id;
    }

    /**
     * @brief Sets the user's unique identifier.
     * @param id The id to assign.
     */
    @Override
    public void setId(Long id) {
        this.id = id;
    }

    // -----------------------------------------------------------------------
    // Getters / Setters
    // -----------------------------------------------------------------------

    /**
     * @brief Returns the username.
     * @return The username string.
     */
    public String getUsername() {
        return username;
    }

    /**
     * @brief Sets the username.
     * @param username The unique username to set.
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * @brief Returns the e-mail address.
     * @return The e-mail address string.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Sets the e-mail address.
     * @param email The unique e-mail address to set.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * @brief Returns the hashed password.
     * @return The hashed password string.
     */
    public String getPassword() {
        return password;
    }

    /**
     * @brief Sets the hashed password.
     * @param password The hashed password to set.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    // -----------------------------------------------------------------------
    // Object overrides
    // -----------------------------------------------------------------------

    /**
     * @brief Returns a human-readable representation of this user.
     * @return A string containing id, username, and email.
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
