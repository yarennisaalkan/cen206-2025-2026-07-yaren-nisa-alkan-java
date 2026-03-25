/**
 * @file JobApplicationMenu.java
 * @brief Console menu for managing job applications (CRUD and status updates).
 */
package com.careertracker.ui;

import com.careertracker.model.ApplicationStatus;
import com.careertracker.model.JobApplication;
import com.careertracker.service.JobApplicationService;
import com.careertracker.service.ServiceException;
import com.careertracker.service.UserService;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Console menu for managing job applications (CRUD + status updates).
 *
 * <p>Demonstrates Encapsulation: all UI logic for job applications is
 * contained here. Depends on {@link JobApplicationService} abstraction.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class JobApplicationMenu {

  /** Console helper for I/O operations. */
  private final ConsoleHelper helper;

  /** The job application service. */
  private final JobApplicationService service;

  /** User service used to retrieve the current user's ID. */
  private final UserService userService;

  /**
   * Constructs a JobApplicationMenu.
   *
   * @param helper      the console helper (injectable for testing)
   * @param service     the job application service
   * @param userService the user service
   */
  public JobApplicationMenu(ConsoleHelper helper, JobApplicationService service,
      UserService userService) {
    this.helper = helper;
    this.service = service;
    this.userService = userService;
  }

  /**
   * Displays the job-application menu loop until the user chooses Back.
   */
  public void show() {
    while (true) {
      int choice = helper.showMenu("Job Applications",
          1, 5,
          "Add Application",
          "View My Applications",
          "Update Status",
          "Delete Application",
          "Back");
      switch (choice) {
        case 1:
          handleAdd();
          break;
        case 2:
          handleList();
          break;
        case 3:
          handleUpdateStatus();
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
   * Handles adding a new job application.
   *
   * <p>Reads company name, position, and optional date (defaults to today).</p>
   */
  void handleAdd() {
    helper.printHeader("Add Job Application");
    String company = helper.readNonEmpty("Company name:");
    String position = helper.readNonEmpty("Position:");
    String dateStr = helper.readLine("Application date YYYY-MM-DD (blank = today):").trim();
    LocalDate date = parseDate(dateStr);
    int userId = userService.getCurrentUser().getId();
    JobApplication app = new JobApplication(company, position, date, userId);
    try {
      service.add(app);
      helper.printSuccess("Application added! ID: " + app.getId());
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles listing all job applications for the current user.
   */
  void handleList() {
    helper.printHeader("My Job Applications");
    try {
      List<JobApplication> apps = service.findByUser(userService.getCurrentUser().getId());
      if (apps.isEmpty()) {
        helper.printInfo("No job applications found.");
      } else {
        for (JobApplication a : apps) {
          helper.println(String.format("  [%d] %s — %s | Status: %s | Date: %s",
              a.getId(), a.getCompanyName(), a.getPosition(),
              a.getStatus(), a.getApplicationDate()));
        }
      }
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles updating the status of an existing job application.
   *
   * <p>First lists current applications, then prompts for ID and new status.</p>
   */
  void handleUpdateStatus() {
    helper.printHeader("Update Application Status");
    try {
      List<JobApplication> apps = service.findByUser(userService.getCurrentUser().getId());
      if (apps.isEmpty()) {
        helper.printInfo("No applications to update.");
        return;
      }
      for (JobApplication a : apps) {
        helper.println(String.format("  [%d] %s — %s | %s",
            a.getId(), a.getCompanyName(), a.getPosition(), a.getStatus()));
      }
      int id = helper.readPositiveInt("Enter application ID to update:");
      int statusChoice = helper.showMenu("Select new status",
          1, 4,
          ApplicationStatus.PENDING.name(),
          ApplicationStatus.INTERVIEW_SCHEDULED.name(),
          ApplicationStatus.ACCEPTED.name(),
          ApplicationStatus.REJECTED.name());
      ApplicationStatus[] statuses = {
        ApplicationStatus.PENDING,
        ApplicationStatus.INTERVIEW_SCHEDULED,
        ApplicationStatus.ACCEPTED,
        ApplicationStatus.REJECTED
      };
      service.updateStatus(id, statuses[statusChoice - 1]);
      helper.printSuccess("Status updated successfully.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles deleting a job application by ID.
   */
  void handleDelete() {
    helper.printHeader("Delete Job Application");
    try {
      int id = helper.readPositiveInt("Enter application ID to delete:");
      service.delete(id);
      helper.printSuccess("Application deleted.");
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
