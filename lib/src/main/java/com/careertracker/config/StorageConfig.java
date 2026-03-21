/**
 * @file StorageConfig.java
 * @brief Manages the active storage backend configuration.
 */
package com.careertracker.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages the active storage backend configuration.
 *
 * <p>Reads and writes the backend selection to a .properties file
 * so the choice survives application restarts.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public final class StorageConfig {

  /** Logger instance. */
  private static final Logger LOGGER = LoggerFactory.getLogger(StorageConfig.class);

  /** Properties key for the active backend. */
  private static final String KEY_BACKEND = "storage.backend";

  /** Default properties file path. */
  private static String propertiesPath = "storage.properties";

  /** Active backend (loaded from properties or default). */
  private static StorageBackend activeBackend = StorageBackend.BINARY;

  static {
    load();
  }

  /**
   * Private constructor — utility class.
   */
  private StorageConfig() {
  }

  /**
   * Returns the currently active backend.
   *
   * @return active StorageBackend
   */
  public static StorageBackend getActiveBackend() {
    return activeBackend;
  }

  /**
   * Sets and persists the active backend to the properties file.
   *
   * @param backend the backend to activate
   */
  public static void setActiveBackend(StorageBackend backend) {
    activeBackend = backend;
    save();
  }

  /**
   * Sets the properties file path (useful for testing).
   *
   * @param path path to the properties file
   */
  public static void setPropertiesPath(String path) {
    propertiesPath = path;
    load();
  }

  /**
   * Returns the properties file path.
   *
   * @return path to the properties file
   */
  public static String getPropertiesPath() {
    return propertiesPath;
  }

  /**
   * Loads the backend selection from the properties file.
   */
  private static void load() {
    File file = new File(propertiesPath);
    if (!file.exists()) {
      return;
    }
    Properties props = new Properties();
    try (FileInputStream fis = new FileInputStream(file)) {
      props.load(fis);
      String val = props.getProperty(KEY_BACKEND, StorageBackend.BINARY.name());
      activeBackend = StorageBackend.valueOf(val.toUpperCase());
    } catch (IOException | IllegalArgumentException e) {
      LOGGER.warn("Could not load storage config: {}. Using default BINARY.", e.getMessage());
      activeBackend = StorageBackend.BINARY;
    }
  }

  /**
   * Saves the current backend selection to the properties file.
   */
  private static void save() {
    Properties props = new Properties();
    props.setProperty(KEY_BACKEND, activeBackend.name());
    try (FileOutputStream fos = new FileOutputStream(propertiesPath)) {
      props.store(fos, "Career Tracker Storage Configuration");
    } catch (IOException e) {
      LOGGER.error("Could not save storage config: {}", e.getMessage());
    }
  }
}
