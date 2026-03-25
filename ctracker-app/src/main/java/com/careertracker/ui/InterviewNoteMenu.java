/**
 * @file InterviewNoteMenu.java
 * @brief Console menu for managing interview preparation notes.
 */
package com.careertracker.ui;

import com.careertracker.model.InterviewNote;
import com.careertracker.service.InterviewNoteService;
import com.careertracker.service.ServiceException;
import com.careertracker.service.UserService;
import java.util.List;

/**
 * Console menu for managing interview preparation notes.
 *
 * <p>Demonstrates Encapsulation: all UI logic for interview notes is
 * contained here. Depends on {@link InterviewNoteService} abstraction.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class InterviewNoteMenu {

  /** Console helper for I/O operations. */
  private final ConsoleHelper helper;

  /** The interview note service. */
  private final InterviewNoteService service;

  /** User service used to retrieve the current user's ID. */
  private final UserService userService;

  /**
   * Constructs an InterviewNoteMenu.
   *
   * @param helper      the console helper (injectable for testing)
   * @param service     the interview note service
   * @param userService the user service
   */
  public InterviewNoteMenu(ConsoleHelper helper, InterviewNoteService service,
      UserService userService) {
    this.helper = helper;
    this.service = service;
    this.userService = userService;
  }

  /**
   * Displays the interview notes menu loop until the user chooses Back.
   */
  public void show() {
    while (true) {
      int choice = helper.showMenu("Interview Notes",
          1, 5,
          "Create Note",
          "View My Notes",
          "Update Note",
          "Delete Note",
          "Back");
      switch (choice) {
        case 1:
          handleAdd();
          break;
        case 2:
          handleList();
          break;
        case 3:
          handleUpdate();
          break;
        case 4:
          handleDelete();
          break;
        default:
          return;
      }
    }
  }

  /**
   * Handles creating a new interview note.
   *
   * <p>Reads company name, questions, and personal notes.
   * The application ID defaults to 0 if blank or invalid.</p>
   */
  void handleAdd() {
    helper.printHeader("Create Interview Note");
    String company = helper.readNonEmpty("Company:");
    String questions = helper.readLine("Questions noted (optional):").trim();
    String notes = helper.readLine("Your answers/notes (optional):").trim();
    String appIdStr = helper.readLine("Related application ID (blank = 0):").trim();
    int appId = 0;
    if (!appIdStr.isEmpty()) {
      try {
        appId = Integer.parseInt(appIdStr);
      } catch (NumberFormatException e) {
        helper.printInfo("Invalid ID — using 0.");
      }
    }
    int userId = userService.getCurrentUser().getId();
    InterviewNote note = new InterviewNote(company, questions, notes, appId, userId);
    try {
      service.add(note);
      helper.printSuccess("Note created! ID: " + note.getId());
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles listing all interview notes for the current user.
   */
  void handleList() {
    helper.printHeader("My Interview Notes");
    try {
      List<InterviewNote> noteList = service.findByUser(userService.getCurrentUser().getId());
      if (noteList.isEmpty()) {
        helper.printInfo("No interview notes found.");
      } else {
        for (InterviewNote n : noteList) {
          helper.println(String.format("  [%d] %s", n.getId(), n.getCompany()));
          helper.println("    Questions: " + n.getQuestions());
          helper.println("    Notes    : " + n.getNotes());
        }
      }
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles updating an existing interview note's questions and personal notes.
   *
   * <p>First lists current notes, then prompts for ID and new content.</p>
   */
  void handleUpdate() {
    helper.printHeader("Update Interview Note");
    try {
      List<InterviewNote> noteList = service.findByUser(userService.getCurrentUser().getId());
      if (noteList.isEmpty()) {
        helper.printInfo("No notes to update.");
        return;
      }
      for (InterviewNote n : noteList) {
        helper.println(String.format("  [%d] %s", n.getId(), n.getCompany()));
      }
      int id = helper.readPositiveInt("Enter note ID to update:");
      InterviewNote note = service.findById(id);
      if (note == null) {
        helper.printError("Note not found.");
        return;
      }
      note.setQuestions(helper.readLine("New questions:").trim());
      note.setNotes(helper.readLine("New notes:").trim());
      service.update(note);
      helper.printSuccess("Note updated.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles deleting an interview note by ID.
   */
  void handleDelete() {
    helper.printHeader("Delete Interview Note");
    try {
      int id = helper.readPositiveInt("Enter note ID to delete:");
      service.delete(id);
      helper.printSuccess("Note deleted.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }
}
