package com.careertracker.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link StorageConfig}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class StorageConfigTest {

  /** Original backend to restore after each test. */
  private StorageBackend originalBackend;

  /** Original properties path to restore after each test. */
  private String originalPath;

  /**
   * Saves state before each test.
   */
  @BeforeEach
  void setUp() {
    originalBackend = StorageConfig.getActiveBackend();
    originalPath = StorageConfig.getPropertiesPath();
  }

  /**
   * Restores state after each test.
   */
  @AfterEach
  void tearDown() {
    StorageConfig.setPropertiesPath(originalPath);
    StorageConfig.setActiveBackend(originalBackend);
  }

  /**
   * Tests that getPropertiesPath returns a non-null value.
   */
  @Test
  void getPropertiesPath_returnsNonNull() {
    assertNotNull(StorageConfig.getPropertiesPath());
  }

  /**
   * Tests that setPropertiesPath updates the path.
   */
  @Test
  void setPropertiesPath_updatesPath() {
    StorageConfig.setPropertiesPath("custom.properties");
    assertEquals("custom.properties", StorageConfig.getPropertiesPath());
  }

  /**
   * Tests that setActiveBackend persists the selection.
   */
  @Test
  void setActiveBackend_sqlite_persistsSelection() {
    StorageConfig.setActiveBackend(StorageBackend.SQLITE);
    assertEquals(StorageBackend.SQLITE, StorageConfig.getActiveBackend());
  }

  /**
   * Tests that loading from a non-existent properties file leaves the backend unchanged.
   */
  @Test
  void setPropertiesPath_nonExistentFile_keepsCurrentBackend() {
    StorageConfig.setActiveBackend(StorageBackend.BINARY);
    StorageConfig.setPropertiesPath("non_existent_file_xyz.properties");
    assertEquals(StorageBackend.BINARY, StorageConfig.getActiveBackend());
  }

  /**
   * Tests that loading from a file with an invalid backend value falls back to BINARY.
   *
   * @throws IOException if temp file cannot be created
   */
  @Test
  void setPropertiesPath_invalidBackendValue_fallsBackToBinary() throws IOException {
    File tempFile = File.createTempFile("storage_test", ".properties");
    tempFile.deleteOnExit();
    Properties props = new Properties();
    props.setProperty("storage.backend", "NOT_A_VALID_BACKEND");
    try (FileOutputStream fos = new FileOutputStream(tempFile)) {
      props.store(fos, null);
    }
    StorageConfig.setPropertiesPath(tempFile.getAbsolutePath());
    assertEquals(StorageBackend.BINARY, StorageConfig.getActiveBackend());
  }

  /**
   * Tests that loading from a valid properties file restores the correct backend.
   *
   * @throws IOException if temp file cannot be created
   */
  @Test
  void setPropertiesPath_validFile_loadsCorrectBackend() throws IOException {
    File tempFile = File.createTempFile("storage_valid", ".properties");
    tempFile.deleteOnExit();
    Properties props = new Properties();
    props.setProperty("storage.backend", "SQLITE");
    try (FileOutputStream fos = new FileOutputStream(tempFile)) {
      props.store(fos, null);
    }
    StorageConfig.setPropertiesPath(tempFile.getAbsolutePath());
    assertEquals(StorageBackend.SQLITE, StorageConfig.getActiveBackend());
  }
}
