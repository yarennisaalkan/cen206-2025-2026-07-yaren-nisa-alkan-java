package com.careertracker.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.config.StorageBackend;
import com.careertracker.config.StorageConfig;
import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Constructor;
import java.nio.file.Files;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests that utility class constructors are private, that BinaryRepository handles
 * a corrupted data file gracefully, and that write failures are properly wrapped.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class RepositoryUtilityConstructorTest {

  /** Original StorageConfig path to restore after each test. */
  private String originalPath;

  /** Original StorageBackend to restore after each test. */
  private StorageBackend originalBackend;

  /**
   * Saves StorageConfig state before each test.
   */
  @BeforeEach
  void setUp() {
    originalPath = StorageConfig.getPropertiesPath();
    originalBackend = StorageConfig.getActiveBackend();
  }

  /**
   * Restores StorageConfig state after each test.
   */
  @AfterEach
  void tearDown() {
    StorageConfig.setPropertiesPath(originalPath);
    StorageConfig.setActiveBackend(originalBackend);
  }

  /**
   * Tests that RepositoryFactory has a private no-arg constructor that can be invoked
   * via reflection (covers the constructor body instruction).
   *
   * @throws Exception if reflection fails
   */
  @Test
  void repositoryFactory_privateConstructor_invocableViaReflection() throws Exception {
    Constructor<?> ctor = RepositoryFactory.class.getDeclaredConstructor();
    assertTrue(java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
    ctor.setAccessible(true);
    assertNotNull(ctor.newInstance());
  }

  /**
   * Tests that StorageConfig has a private no-arg constructor that can be invoked
   * via reflection (covers the constructor body instruction).
   *
   * @throws Exception if reflection fails
   */
  @Test
  void storageConfig_privateConstructor_invocableViaReflection() throws Exception {
    Constructor<?> ctor = StorageConfig.class.getDeclaredConstructor();
    assertTrue(java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));
    ctor.setAccessible(true);
    assertNotNull(ctor.newInstance());
  }

  /**
   * Tests that BinaryRepository.findAll() throws RepositoryException when the
   * binary file contains corrupted (non-serialized) data.
   *
   * <p>Uses ExtraTypeEntity to avoid colliding with any Skill.bin used by other tests.</p>
   *
   * @throws Exception if file creation fails
   */
  @Test
  void binaryRepository_corruptedFile_throwsRepositoryException() throws Exception {
    BinaryRepository<ExtraTypeEntity> repo = new BinaryRepository<>(ExtraTypeEntity.class);
    File dataFile = new File(repo.getFilePath());
    dataFile.getParentFile().mkdirs();

    // Write garbage bytes — not a valid Java serialized object
    try (FileOutputStream fos = new FileOutputStream(dataFile)) {
      fos.write(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05});
    }

    try {
      assertThrows(RepositoryException.class, () -> repo.findAll());
    } finally {
      dataFile.delete();
    }
  }

  /**
   * Tests that BinaryRepository.save() throws RepositoryException when the
   * data file is read-only (writeAll IOException path).
   *
   * @throws Exception if file operations fail
   */
  @Test
  void binaryRepository_readOnlyFile_writeAllThrowsRepositoryException() throws Exception {
    BinaryRepository<Skill> repo = new BinaryRepository<>(Skill.class);
    File dataFile = new File(repo.getFilePath());
    dataFile.getParentFile().mkdirs();

    // Save one entity to create a valid file first
    repo.save(new Skill("Java", SkillLevel.BEGINNER, "", 1));

    // Make it read-only so that writeAll() fails with IOException
    dataFile.setReadOnly();
    try {
      assertThrows(RepositoryException.class,
          () -> repo.save(new Skill("Python", SkillLevel.EXPERT, "", 1)));
    } finally {
      dataFile.setWritable(true);
      dataFile.delete();
    }
  }

  /**
   * Tests that StorageConfig.setActiveBackend() silently handles IOException
   * when the properties path points to a directory (save() IOException path).
   *
   * @throws Exception if temp directory creation fails
   */
  @Test
  void storageConfig_saveToDirectory_handlesIoExceptionGracefully() throws Exception {
    File tempDir = Files.createTempDirectory("storage_dir_test").toFile();
    try {
      // setPropertiesPath points to a directory — FileOutputStream on a directory → IOException
      StorageConfig.setPropertiesPath(tempDir.getAbsolutePath());
      // setActiveBackend calls save() which should catch and log the IOException, not re-throw
      StorageConfig.setActiveBackend(StorageBackend.MYSQL);
      // If we reach here, IOException was caught internally — pass
      assertEquals(StorageBackend.MYSQL, StorageConfig.getActiveBackend());
    } finally {
      tempDir.delete();
    }
  }
}
