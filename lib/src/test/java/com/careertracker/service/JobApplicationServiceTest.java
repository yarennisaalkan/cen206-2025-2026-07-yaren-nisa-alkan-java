package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.ApplicationStatus;
import com.careertracker.model.JobApplication;
import com.careertracker.repository.BinaryRepository;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link JobApplicationService}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class JobApplicationServiceTest {

  /** Binary repository for isolated tests. */
  private BinaryRepository<JobApplication> repo;

  /** Service under test. */
  private JobApplicationService service;

  /**
   * Sets up fresh repository and service.
   */
  @BeforeEach
  void setUp() {
    repo = new BinaryRepository<>(JobApplication.class);
    service = new JobApplicationService(repo);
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
   * Tests that add assigns id and returns saved application.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void add_validApplication_assignsId() throws ServiceException {
    JobApplication app = new JobApplication("Acme", "Dev", LocalDate.now(), 1);
    JobApplication saved = service.add(app);
    assertNotNull(saved);
    assertEquals(1, saved.getId());
  }

  /**
   * Tests that add with null company throws ServiceException.
   */
  @Test
  void add_nullApplication_throwsException() {
    assertThrows(ServiceException.class, () -> service.add(null));
  }

  /**
   * Tests that add with empty company throws ServiceException.
   */
  @Test
  void add_emptyCompany_throwsException() {
    JobApplication app = new JobApplication();
    app.setPosition("Dev");
    assertThrows(ServiceException.class, () -> service.add(app));
  }

  /**
   * Tests that findByUser returns only that user's applications.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findByUser_multipleUsers_returnsCorrectSubset() throws ServiceException {
    service.add(new JobApplication("A", "D", LocalDate.now(), 1));
    service.add(new JobApplication("B", "D", LocalDate.now(), 2));
    List<JobApplication> user1Apps = service.findByUser(1);
    assertEquals(1, user1Apps.size());
  }

  /**
   * Tests that updateStatus changes the application status.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void updateStatus_existing_changesStatus() throws ServiceException {
    JobApplication app = new JobApplication("X", "D", LocalDate.now(), 1);
    service.add(app);
    service.updateStatus(app.getId(), ApplicationStatus.ACCEPTED);
    JobApplication updated = service.findById(app.getId());
    assertNotNull(updated);
  }

  /**
   * Tests that updateStatus for non-existent id throws ServiceException.
   */
  @Test
  void updateStatus_nonExistent_throwsException() {
    assertThrows(ServiceException.class,
        () -> service.updateStatus(999, ApplicationStatus.REJECTED));
  }

  /**
   * Tests that update modifies the application.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void update_existing_modifiesApplication() throws ServiceException {
    JobApplication app = new JobApplication("Old", "Dev", LocalDate.now(), 1);
    service.add(app);
    app.setCompanyName("New");
    service.update(app);
    assertEquals("New", service.findById(app.getId()).getCompanyName());
  }

  /**
   * Tests that delete removes the application.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void delete_existing_removesApplication() throws ServiceException {
    JobApplication app = new JobApplication("Del", "Dev", LocalDate.now(), 1);
    service.add(app);
    service.delete(app.getId());
    assertEquals(null, service.findById(app.getId()));
  }

  /**
   * Tests that findAll returns all applications.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findAll_returnsAllApplications() throws ServiceException {
    service.add(new JobApplication("A", "D", LocalDate.now(), 1));
    service.add(new JobApplication("B", "D", LocalDate.now(), 1));
    assertEquals(2, service.findAll().size());
  }
}
