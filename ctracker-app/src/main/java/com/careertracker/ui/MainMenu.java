/**
 * @file MainMenu.java
 * @brief Top-level dashboard menu that composes all feature sub-menus.
 */
package com.careertracker.ui;

import com.careertracker.model.User;
import com.careertracker.service.CareerMilestoneService;
import com.careertracker.service.InterviewNoteService;
import com.careertracker.service.JobApplicationService;
import com.careertracker.service.SkillService;
import com.careertracker.service.UserService;

/**
 * Top-level dashboard menu of the Personal Career Tracker application.
 *
 * <p>Composes all feature sub-menus and provides navigation.
 * Demonstrates runtime Polymorphism: the same menu structure
 * adapts based on the logged-in user's context.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class MainMenu {

  /** Console helper for I/O operations. */
  private final ConsoleHelper helper;

  /** The currently logged-in user. */
  private final User currentUser;

  /** Service for user operations (logout). */
  private final UserService userService;

  /** Sub-menu for job applications. */
  private final JobApplicationMenu jobMenu;

  /** Sub-menu for skills. */
  private final SkillMenu skillMenu;

  /** Sub-menu for interview notes. */
  private final InterviewNoteMenu noteMenu;

  /** Sub-menu for career milestones. */
  private final CareerMilestoneMenu milestoneMenu;

  /** Sub-menu for settings. */
  private final SettingsMenu settingsMenu;

  /**
   * Constructs the MainMenu and all sub-menus using the same ConsoleHelper instance.
   *
   * @param helper           the shared console helper (injectable for testing)
   * @param currentUser      the logged-in user
   * @param userService      user service
   * @param jobService       job application service
   * @param skillService     skill service
   * @param noteService      interview note service
   * @param milestoneService career milestone service
   */
  public MainMenu(ConsoleHelper helper, User currentUser, UserService userService,
      JobApplicationService jobService, SkillService skillService,
      InterviewNoteService noteService, CareerMilestoneService milestoneService) {
    this.helper = helper;
    this.currentUser = currentUser;
    this.userService = userService;
    this.jobMenu = new JobApplicationMenu(helper, jobService, userService);
    this.skillMenu = new SkillMenu(helper, skillService, userService);
    this.noteMenu = new InterviewNoteMenu(helper, noteService, userService);
    this.milestoneMenu = new CareerMilestoneMenu(helper, milestoneService, userService);
    this.settingsMenu = new SettingsMenu(helper);
  }

  /**
   * Displays the main dashboard menu loop until the user logs out.
   */
  public void show() {
    while (true) {
      String header = "Dashboard  [" + currentUser.getUsername() + "]";
      int choice = helper.showMenu(header,
          1, 6,
          "Job Applications",
          "Skill Development",
          "Interview Notes",
          "Career Milestones",
          "Settings",
          "Logout");
      switch (choice) {
        case 1:
          jobMenu.show();
          break;
        case 2:
          skillMenu.show();
          break;
        case 3:
          noteMenu.show();
          break;
        case 4:
          milestoneMenu.show();
          break;
        case 5:
          settingsMenu.show();
          break;
        default:
          userService.logout();
          helper.printSuccess("Logged out successfully.");
          return;
      }
    }
  }
}
