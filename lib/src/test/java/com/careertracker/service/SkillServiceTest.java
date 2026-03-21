package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import com.careertracker.repository.BinaryRepository;
import java.io.File;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link SkillService}.
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class SkillServiceTest {

  /** Binary repository for isolated tests. */
  private BinaryRepository<Skill> repo;

  /** Service under test. */
  private SkillService service;

  /**
   * Sets up fresh repository and service.
   */
  @BeforeEach
  void setUp() {
    repo = new BinaryRepository<>(Skill.class);
    service = new SkillService(repo);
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
   * Tests that add returns a skill with assigned id.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void add_validSkill_assignsId() throws ServiceException {
    Skill skill = new Skill("Java", SkillLevel.INTERMEDIATE, "Master lambdas", 1);
    Skill saved = service.add(skill);
    assertNotNull(saved);
    assertEquals(1, saved.getId());
  }

  /**
   * Tests that add with null throws ServiceException.
   */
  @Test
  void add_nullSkill_throwsException() {
    assertThrows(ServiceException.class, () -> service.add(null));
  }

  /**
   * Tests that add with empty name throws ServiceException.
   */
  @Test
  void add_emptyName_throwsException() {
    Skill skill = new Skill("", SkillLevel.BEGINNER, "", 1);
    assertThrows(ServiceException.class, () -> service.add(skill));
  }

  /**
   * Tests that findByUser filters correctly.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findByUser_returnsCorrectSkills() throws ServiceException {
    service.add(new Skill("Java", SkillLevel.BEGINNER, "", 1));
    service.add(new Skill("Python", SkillLevel.BEGINNER, "", 2));
    List<Skill> user1Skills = service.findByUser(1);
    assertEquals(1, user1Skills.size());
  }

  /**
   * Tests that update modifies the skill.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void update_existing_modifiesSkill() throws ServiceException {
    Skill skill = new Skill("Old", SkillLevel.BEGINNER, "", 1);
    service.add(skill);
    skill.setName("New");
    service.update(skill);
    assertEquals("New", service.findById(skill.getId()).getName());
  }

  /**
   * Tests that delete removes the skill.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void delete_existing_removesSkill() throws ServiceException {
    Skill skill = new Skill("Del", SkillLevel.BEGINNER, "", 1);
    service.add(skill);
    service.delete(skill.getId());
    assertEquals(null, service.findById(skill.getId()));
  }

  /**
   * Tests that findAll returns all skills.
   *
   * @throws ServiceException if operation fails
   */
  @Test
  void findAll_returnsAllSkills() throws ServiceException {
    service.add(new Skill("A", SkillLevel.BEGINNER, "", 1));
    service.add(new Skill("B", SkillLevel.EXPERT, "", 1));
    assertEquals(2, service.findAll().size());
  }
}
