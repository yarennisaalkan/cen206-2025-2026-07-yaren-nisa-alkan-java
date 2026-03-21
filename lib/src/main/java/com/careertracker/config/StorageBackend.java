/**
 * @file StorageBackend.java
 * @brief Enum representing available storage backends.
 */
package com.careertracker.config;

/**
 * Enum representing available storage backends.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public enum StorageBackend {

  /** Binary file storage using ObjectOutputStream. */
  BINARY,

  /** SQLite database storage via JDBC. */
  SQLITE,

  /** MySQL database storage via JDBC + Docker Compose. */
  MYSQL
}
