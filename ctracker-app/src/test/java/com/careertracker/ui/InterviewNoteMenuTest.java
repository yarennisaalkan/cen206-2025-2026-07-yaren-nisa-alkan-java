package com.careertracker.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.careertracker.model.BaseEntity;
import com.careertracker.model.InterviewNote;
import com.careertracker.model.User;
import com.careertracker.repository.IRepository;
import com.careertracker.repository.RepositoryException;
import com.careertracker.service.InterviewNoteService;
import com.careertracker.service.ServiceException;
import com.careertracker.service.UserService;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link InterviewNoteMenu}.
 *
 * <p>Uses injectable {@link ConsoleHelper} and in-memory repositories to achieve
 * 100 % instruction and branch coverage without touching the file system.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class InterviewNoteMenuTest {

  // ── in-memory repository ───────────────────────────────────────────────────

  private static class InMemoryRepository<T extends BaseEntity> implements IRepository<T> {
    private final List<T> data = new ArrayList<>();
    private int nextId = 1;

    @Override
    public void save(T entity) {
      entity.setId(nextId++);
      data.add(entity);
    }

    @Override
    public T findById(int id) {
      return data.stream().filter(e -> e.getId() == id).findFirst().orElse(null);
    }

    @Override
    public List<T> findAll() {
      return new ArrayList<>(data);
    }

    @Override
    public void update(T entity) {
      for (int i = 0; i < data.size(); i++) {
        if (data.get(i).getId() == entity.getId()) {
          data.set(i, entity);
          return;
        }
      }
    }

    @Override
    public void delete(int id) {
      data.removeIf(e -> e.getId() == id);
    }
  }

  private static class FailingRepository<T extends BaseEntity> implements IRepository<T> {
    @Override
    public void save(T e) throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public T findById(int id) throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public List<T> findAll() throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public void update(T e) throws RepositoryException {
      throw new RepositoryException("fail");
    }

    @Override
    public void delete(int id) throws RepositoryException {
      throw new RepositoryException("fail");
    }
  }

  // ── fixtures ───────────────────────────────────────────────────────────────

  private InMemoryRepository<InterviewNote> noteRepo;
  private InMemoryRepository<User> userRepo;
  private InterviewNoteService noteService;
  private UserService userService;

  /**
   * Sets up fresh in-memory services with a guest user before each test.
   */
  @BeforeEach
  void setUp() {
    noteRepo = new InMemoryRepository<>();
    userRepo = new InMemoryRepository<>();
    noteService = new InterviewNoteService(noteRepo);
    userService = new UserService(userRepo);
    userService.loginAsGuest();
  }

  // ── helpers ────────────────────────────────────────────────────────────────

  private InterviewNoteMenu menu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new InterviewNoteMenu(helper, noteService, userService);
  }

  private InterviewNoteMenu menu(String input) {
    return menu(input, new ByteArrayOutputStream());
  }

  private InterviewNoteMenu failingMenu(String input, ByteArrayOutputStream out) {
    ConsoleHelper helper = new ConsoleHelper(
        new Scanner(new ByteArrayInputStream(input.getBytes())),
        new PrintStream(out));
    return new InterviewNoteMenu(helper,
        new InterviewNoteService(new FailingRepository<>()), userService);
  }

  // ── show() ─────────────────────────────────────────────────────────────────

  /**
   * Tests show() with all 5 menu branches exercised in sequence.
   */
  @Test
  void show_allOptions_exitBack() {
    // Add: company=Google, questions=blank, notes=blank, appId=blank
    // View: lists notes
    // Update: id=1, new questions, new notes
    // Delete: id=1
    // Back: choice=5
    String input =
        "1\nGoogle\n\n\n\n"         // Add: company + empty optional fields
        + "2\n"                       // View
        + "3\n1\nWhat is OOP?\nPolymorphism\n" // Update
        + "4\n1\n"                   // Delete
        + "5\n";                      // Back
    menu(input).show();
    // success if no exception
  }

  // ── handleAdd() ────────────────────────────────────────────────────────────

  /**
   * Tests handleAdd with blank appId (defaults to 0).
   */
  @Test
  void handleAdd_blankAppId_defaults0() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // company, questions=blank, notes=blank, appId=blank
    menu("Google\n\n\n\n", out).handleAdd();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd with a valid numeric appId.
   */
  @Test
  void handleAdd_validAppId_parsed() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // company, questions, notes, appId=42
    menu("Amazon\nSome questions\nSome notes\n42\n", out).handleAdd();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd with an invalid (non-numeric) appId.
   * Covers the NumberFormatException branch — ID defaults to 0.
   */
  @Test
  void handleAdd_invalidAppId_defaults0() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // company, questions, notes, appId=abc (invalid)
    menu("Microsoft\nq\nn\nabc\n", out).handleAdd();
    assertTrue(out.toString().contains("[INFO]")); // "Invalid ID"
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleAdd when the service throws ServiceException.
   */
  @Test
  void handleAdd_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("Google\n\n\n\n", out).handleAdd();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleList() ───────────────────────────────────────────────────────────

  /**
   * Tests handleList shows info when no notes exist.
   */
  @Test
  void handleList_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleList displays notes when the list is non-empty.
   */
  @Test
  void handleList_nonEmpty_displaysNotes() throws ServiceException {
    noteService.add(new InterviewNote("Apple", "Q1", "A1", 0, 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleList();
    assertTrue(out.toString().contains("Apple"));
  }

  /**
   * Tests handleList when the repository fails.
   */
  @Test
  void handleList_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("", out).handleList();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleUpdate() ─────────────────────────────────────────────────────────

  /**
   * Tests handleUpdate shows info when no notes exist.
   */
  @Test
  void handleUpdate_empty_showsInfo() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("", out).handleUpdate();
    assertTrue(out.toString().contains("[INFO]"));
  }

  /**
   * Tests handleUpdate updates the note successfully when found.
   */
  @Test
  void handleUpdate_found_updatesNote() throws ServiceException {
    noteService.add(new InterviewNote("Google", "original q", "original n", 0, 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // id=1, new questions, new notes
    menu("1\nNew questions\nNew notes\n", out).handleUpdate();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleUpdate shows error when note ID is not found.
   */
  @Test
  void handleUpdate_notFound_showsError() throws ServiceException {
    noteService.add(new InterviewNote("Google", "q", "n", 0, 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    // id=999 does not exist
    menu("999\n", out).handleUpdate();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  /**
   * Tests handleUpdate when the repository fails on findAll.
   */
  @Test
  void handleUpdate_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("1\nq\nn\n", out).handleUpdate();
    assertTrue(out.toString().contains("[ERROR]"));
  }

  // ── handleDelete() ─────────────────────────────────────────────────────────

  /**
   * Tests handleDelete removes an existing note.
   */
  @Test
  void handleDelete_success() throws ServiceException {
    noteService.add(new InterviewNote("Netflix", "q", "n", 0, 0));
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    menu("1\n", out).handleDelete();
    assertTrue(out.toString().contains("[OK]"));
  }

  /**
   * Tests handleDelete when the repository fails.
   */
  @Test
  void handleDelete_serviceException_showsError() {
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    failingMenu("1\n", out).handleDelete();
    assertTrue(out.toString().contains("[ERROR]"));
  }
}
