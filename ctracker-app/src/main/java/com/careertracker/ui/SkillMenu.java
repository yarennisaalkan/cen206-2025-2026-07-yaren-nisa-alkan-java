/**
 * @file SkillMenu.java
 * @brief Console menu for managing professional skill development progress.
 */
package com.careertracker.ui;

import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import com.careertracker.service.ServiceException;
import com.careertracker.service.SkillService;
import com.careertracker.service.UserService;
import java.util.List;

/**
 * Console menu for managing skill development progress.
 *
 * <p>Demonstrates Encapsulation: all UI logic for skills is
 * contained here. Depends on {@link SkillService} abstraction.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
public class SkillMenu {

  /** Console helper for I/O operations. */
  private final ConsoleHelper helper;

  /** The skill service. */
  private final SkillService service;

  /** User service used to retrieve the current user's ID. */
  private final UserService userService;

  /**
   * Constructs a SkillMenu.
   *
   * @param helper      the console helper (injectable for testing)
   * @param service     the skill service
   * @param userService the user service
   */
  public SkillMenu(ConsoleHelper helper, SkillService service, UserService userService) {
    this.helper = helper;
    this.service = service;
    this.userService = userService;
  }

  /**
   * Displays the skill development menu loop until the user chooses Back.
   */
  public void show() {
    while (true) {
      int choice = helper.showMenu("Skill Development",
          1, 5,
          "Add Skill",
          "View My Skills",
          "Update Skill Level",
          "Delete Skill",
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
   * Handles adding a new skill.
   *
   * <p>Reads skill name, proficiency level, and optional goal.</p>
   */
  void handleAdd() {
    helper.printHeader("Add Skill");
    String name = helper.readNonEmpty("Skill name:");
    int levelChoice = helper.showMenu("Select level", 1, 3,
        SkillLevel.BEGINNER.name(),
        SkillLevel.INTERMEDIATE.name(),
        SkillLevel.EXPERT.name());
    SkillLevel level = SkillLevel.values()[levelChoice - 1];
    String goal = helper.readLine("Goal (optional):").trim();
    int userId = userService.getCurrentUser().getId();
    Skill skill = new Skill(name, level, goal, userId);
    try {
      service.add(skill);
      helper.printSuccess("Skill added! ID: " + skill.getId());
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles listing all skills for the current user.
   */
  void handleList() {
    helper.printHeader("My Skills");
    try {
      List<Skill> skills = service.findByUser(userService.getCurrentUser().getId());
      if (skills.isEmpty()) {
        helper.printInfo("No skills found.");
      } else {
        for (Skill s : skills) {
          helper.println(String.format("  [%d] %s | Level: %s | Goal: %s",
              s.getId(), s.getName(), s.getLevel(), s.getGoal()));
        }
      }
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles updating the level of an existing skill.
   *
   * <p>First lists current skills, then prompts for ID and new level.</p>
   */
  void handleUpdate() {
    helper.printHeader("Update Skill Level");
    try {
      List<Skill> skills = service.findByUser(userService.getCurrentUser().getId());
      if (skills.isEmpty()) {
        helper.printInfo("No skills to update.");
        return;
      }
      for (Skill s : skills) {
        helper.println(String.format("  [%d] %s | %s", s.getId(), s.getName(), s.getLevel()));
      }
      int id = helper.readPositiveInt("Enter skill ID to update:");
      Skill skill = service.findById(id);
      if (skill == null) {
        helper.printError("Skill not found.");
        return;
      }
      int choice = helper.showMenu("Select new level", 1, 3,
          SkillLevel.BEGINNER.name(),
          SkillLevel.INTERMEDIATE.name(),
          SkillLevel.EXPERT.name());
      skill.setLevel(SkillLevel.values()[choice - 1]);
      service.update(skill);
      helper.printSuccess("Skill updated.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }

  /**
   * Handles deleting a skill by ID.
   */
  void handleDelete() {
    helper.printHeader("Delete Skill");
    try {
      int id = helper.readPositiveInt("Enter skill ID to delete:");
      service.delete(id);
      helper.printSuccess("Skill deleted.");
    } catch (ServiceException e) {
      helper.printError(e.getMessage());
    }
  }
}
