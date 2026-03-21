package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.CareerMilestone;
import com.careertracker.repository.BinaryRepository;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link CareerMilestoneService}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class CareerMilestoneServiceTest {

  /** Binary repository for isolated tests. */
  private BinaryRepository<CareerMilestone> repo;

  /** Service under test. */
  private CareerMilestoneService service;

  /**
   * Sets up fresh repository and service.
   */
  @BeforeEach
  void setUp() {
    repo = new BinaryRepository<>(CareerMilestone.class);
    service = new CareerMilestoneService(repo);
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
   * Tests that add returns a milestone with assigned id.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void add_validMilestone_assignsId() throws ServiceException {
    CareerMilestone m = new CareerMilestone("Promoted", LocalDate.now(), "desc", 1);
    CareerMilestone saved = service.add(m);
    assertNotNull(saved);
    assertEquals(1, saved.getId());
  }

  /**
   * Tests that add with null throws ServiceException.
   */
  @Test
  void add_nullMilestone_throwsException() {
    assertThrows(ServiceException.class, () -> service.add(null));
  }

  /**
   * Tests that add with empty title throws ServiceException.
   */
  @Test
  void add_emptyTitle_throwsException() {
    CareerMilestone m = new CareerMilestone("", LocalDate.now(), "d", 1);
    assertThrows(ServiceException.class, () -> service.add(m));
  }

  /**
   * Tests that findByUser filters correctly.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findByUser_returnsCorrectMilestones() throws ServiceException {
    service.add(new CareerMilestone("M1", LocalDate.now(), "", 1));
    service.add(new CareerMilestone("M2", LocalDate.now(), "", 2));
    List<CareerMilestone> user1 = service.findByUser(1);
    assertEquals(1, user1.size());
  }

  /**
   * Tests that findById returns the correct milestone.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findById_existing_returnsMilestone() throws ServiceException {
    CareerMilestone m = new CareerMilestone("Cert", LocalDate.now(), "AWS", 1);
    service.add(m);
    assertNotNull(service.findById(m.getId()));
  }

  /**
   * Tests that update modifies the milestone.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void update_existing_modifiesMilestone() throws ServiceException {
    CareerMilestone m = new CareerMilestone("Old", LocalDate.now(), "d", 1);
    service.add(m);
    m.setTitle("New");
    service.update(m);
    assertEquals("New", service.findById(m.getId()).getTitle());
  }

  /**
   * Tests that delete removes the milestone.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void delete_existing_removesMilestone() throws ServiceException {
    CareerMilestone m = new CareerMilestone("Del", LocalDate.now(), "", 1);
    service.add(m);
    service.delete(m.getId());
    assertEquals(null, service.findById(m.getId()));
  }

  /**
   * Tests that findAll returns all milestones.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findAll_returnsAllMilestones() throws ServiceException {
    service.add(new CareerMilestone("M1", LocalDate.now(), "", 1));
    service.add(new CareerMilestone("M2", LocalDate.now(), "", 1));
    assertEquals(2, service.findAll().size());
  }
}
