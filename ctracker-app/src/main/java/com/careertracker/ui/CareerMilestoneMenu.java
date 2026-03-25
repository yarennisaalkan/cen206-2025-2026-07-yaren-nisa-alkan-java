/**
 * @file CareerMilestoneMenu.java
 * @brief Console menu for managing career milestones (promotions, certifications, projects).
 */
package com.careertracker.ui;

import com.careertracker.model.CareerMilestone;
import com.careertracker.service.CareerMilestoneService;
import com.careertracker.service.ServiceException;
import com.careertracker.service.UserService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Console menu for managing career milestones.
 *
 * <p>Demonstrates Encapsulation: all UI logic for career milestones is
 * contained here. Depends on {@link CareerMilestoneService} abstraction.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class CareerMilestoneMenu {

  /** Console helper for I/O operations. */
  private final ConsoleHelper helper;

  /** The career milestone service. */
  private final CareerMilestoneService service;

  /** User service used to retrieve the current user's ID. */
  private final UserService userService;

  /**
   * Constructs a CareerMilestoneMenu.
   *
   * @param helper      the console helper (injectable for testing)
   * @param service     the career milestone service
   * @param userService the user service
   */
  public CareerMilestoneMenu(ConsoleHelper helper, CareerMilestoneService service,
      UserService userService) {
    this.helper = helper;
    this.service = service;
    this.userService = userService;
  }

  /**
   * Displays the career milestones menu loop until the user chooses Back.
   */
  public void show() {
    while (true) {
      int choice = helper.showMenu("Career Milestones",
          1, 5,
          "Log Milestone",
          "View My Milestones",
          "Update Milestone",
          "Delete Milestone",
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
   * Handles logging a new career milestone.
   *
   * <p>Reads title, optional date (defaults to today), and optional description.</p>
   */
  void handleAdd() {
    helper.printHeader("Log Career Milestone");
    String title = helper.readNonEmpty("Milestone title:");
    String dateStr = helper.readLine("Achievement date YYYY-MM-DD (blank = today):").trim();
    LocalDate date = parseDate(dateStr);
    String description = helper.readLine("Description (optional):").trim();
    int userId = userService.getCurrentUser().getId();
    CareerMilestone milestone = new CareerMilestone(title, date, description, userId);
    try {
      service.add(milestone);
      helper.printSuccess("Milestone logged! ID: " + milestone.getId());
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles listing all career milestones for the current user.
   */
  void handleList() {
    helper.printHeader("My Career Milestones");
    try {
      List<CareerMilestone> milestones =
          service.findByUser(userService.getCurrentUser().getId());
      if (milestones.isEmpty()) {
        helper.printInfo("No career milestones found.");
      } else {
        for (CareerMilestone m : milestones) {
          helper.println(String.format("  [%d] %s | Date: %s",
              m.getId(), m.getTitle(), m.getMilestoneDate()));
          helper.println("    " + m.getDescription());
        }
      }
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles updating an existing career milestone's description.
   *
   * <p>First lists current milestones, then prompts for ID and new description.</p>
   */
  void handleUpdate() {
    helper.printHeader("Update Career Milestone");
    try {
      List<CareerMilestone> milestones =
          service.findByUser(userService.getCurrentUser().getId());
      if (milestones.isEmpty()) {
        helper.printInfo("No milestones to update.");
        return;
      }
      for (CareerMilestone m : milestones) {
        helper.println(String.format("  [%d] %s | %s",
            m.getId(), m.getTitle(), m.getMilestoneDate()));
      }
      int id = helper.readPositiveInt("Enter milestone ID to update:");
      CareerMilestone milestone = service.findById(id);
      if (milestone == null) {
        helper.printError("Milestone not found.");
        return;
      }
      milestone.setDescription(helper.readLine("New description:").trim());
      service.update(milestone);
      helper.printSuccess("Milestone updated.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles deleting a career milestone by ID.
   */
  void handleDelete() {
    helper.printHeader("Delete Career Milestone");
    try {
      int id = helper.readPositiveInt("Enter milestone ID to delete:");
      service.delete(id);
      helper.printSuccess("Milestone deleted.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Parses a date string and returns the corresponding {@link LocalDate}.
   *
   * <p>Returns today's date if the string is blank or has an invalid format.</p>
   *
   * @param dateStr date string in {@code YYYY-MM-DD} format (may be blank)
   * @return the parsed date, or {@link LocalDate#now()} as a fallback
   */
  LocalDate parseDate(String dateStr) {
    if (dateStr.isEmpty()) {
      return LocalDate.now();
    }
    try {
      return LocalDate.parse(dateStr);
    } catch (DateTimeParseException e) {
      helper.printInfo("Invalid date format — using today's date.");
      return LocalDate.now();
    }
  }
}
