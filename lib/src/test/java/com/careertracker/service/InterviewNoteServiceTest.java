package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.InterviewNote;
import com.careertracker.repository.BinaryRepository;
import java.io.File;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link InterviewNoteService}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class InterviewNoteServiceTest {

  /** Binary repository for isolated tests. */
  private BinaryRepository<InterviewNote> repo;

  /** Service under test. */
  private InterviewNoteService service;

  /**
   * Sets up fresh repository and service.
   */
  @BeforeEach
  void setUp() {
    repo = new BinaryRepository<>(InterviewNote.class);
    service = new InterviewNoteService(repo);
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
   * Tests that add returns a note with assigned id.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void add_validNote_assignsId() throws ServiceException {
    InterviewNote note = new InterviewNote("Acme", "Q1", "A1", 0, 1);
    InterviewNote saved = service.add(note);
    assertNotNull(saved);
    assertEquals(1, saved.getId());
  }

  /**
   * Tests that add with null throws ServiceException.
   */
  @Test
  void add_nullNote_throwsException() {
    assertThrows(ServiceException.class, () -> service.add(null));
  }

  /**
   * Tests that add with empty company throws ServiceException.
   */
  @Test
  void add_emptyCompany_throwsException() {
    InterviewNote note = new InterviewNote("", "Q", "A", 0, 1);
    assertThrows(ServiceException.class, () -> service.add(note));
  }

  /**
   * Tests that findByUser filters correctly.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findByUser_returnsCorrectNotes() throws ServiceException {
    service.add(new InterviewNote("A", "Q", "N", 0, 1));
    service.add(new InterviewNote("B", "Q", "N", 0, 2));
    List<InterviewNote> user1Notes = service.findByUser(1);
    assertEquals(1, user1Notes.size());
  }

  /**
   * Tests that findById returns the correct note.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findById_existing_returnsNote() throws ServiceException {
    InterviewNote note = new InterviewNote("C", "Q", "N", 0, 1);
    service.add(note);
    assertNotNull(service.findById(note.getId()));
  }

  /**
   * Tests that update modifies the note.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void update_existing_modifiesNote() throws ServiceException {
    InterviewNote note = new InterviewNote("Old", "Q", "N", 0, 1);
    service.add(note);
    note.setCompany("New");
    service.update(note);
    assertEquals("New", service.findById(note.getId()).getCompany());
  }

  /**
   * Tests that delete removes the note.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void delete_existing_removesNote() throws ServiceException {
    InterviewNote note = new InterviewNote("Del", "Q", "N", 0, 1);
    service.add(note);
    service.delete(note.getId());
    assertEquals(null, service.findById(note.getId()));
  }

  /**
   * Tests that findAll returns all notes.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findAll_returnsAllNotes() throws ServiceException {
    service.add(new InterviewNote("A", "Q", "N", 0, 1));
    service.add(new InterviewNote("B", "Q", "N", 0, 1));
    assertEquals(2, service.findAll().size());
  }
}
