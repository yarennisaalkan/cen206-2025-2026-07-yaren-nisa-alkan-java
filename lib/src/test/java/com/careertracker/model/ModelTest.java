package com.careertracker.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for all domain model classes.
 *
 * <p>Covers getters, setters, toString, equals, and hashCode branches
 * for BaseEntity, User, JobApplication, Skill, InterviewNote, and CareerMilestone.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class ModelTest {

  // -------------------------------------------------------------------------
  // BaseEntity (tested via anonymous subclass and concrete subclasses)
  // -------------------------------------------------------------------------

  /**
   * Tests that BaseEntity.toString() includes the id and userId.
   */
  @Test
  void baseEntity_toString_containsIdAndUserId() {
    BaseEntity entity = new BaseEntity() { };
    entity.setId(42);
    entity.setUserId(7);
    String str = entity.toString();
    assertTrue(str.contains("42"));
    assertTrue(str.contains("7"));
  }

  /**
   * Tests that setCreatedAt updates the field.
   */
  @Test
  void baseEntity_setCreatedAt_updatesField() {
    Skill s = new Skill();
    LocalDateTime dt = LocalDateTime.of(2020, 1, 1, 0, 0);
    s.setCreatedAt(dt);
    assertEquals(dt, s.getCreatedAt());
  }

  /**
   * Tests that setUpdatedAt updates the field.
   */
  @Test
  void baseEntity_setUpdatedAt_updatesField() {
    Skill s = new Skill();
    LocalDateTime dt = LocalDateTime.of(2021, 6, 15, 12, 0);
    s.setUpdatedAt(dt);
    assertEquals(dt, s.getUpdatedAt());
  }

  /**
   * Tests equals with same reference returns true.
   */
  @Test
  void baseEntity_equals_sameReference_returnsTrue() {
    Skill s = new Skill("Java", SkillLevel.BEGINNER, "", 1);
    assertEquals(s, s);
  }

  /**
   * Tests equals with null returns false.
   */
  @Test
  void baseEntity_equals_null_returnsFalse() {
    Skill s = new Skill("Java", SkillLevel.BEGINNER, "", 1);
    assertNotEquals(s, null);
  }

  /**
   * Tests equals with different class returns false.
   */
  @Test
  void baseEntity_equals_differentClass_returnsFalse() {
    Skill s = new Skill("Java", SkillLevel.BEGINNER, "", 1);
    s.setId(1);
    JobApplication j = new JobApplication("Acme", "Dev", LocalDate.now(), 1);
    j.setId(1);
    assertNotEquals(s, j);
  }

  /**
   * Tests equals with same id returns true (via Skill which delegates to super).
   */
  @Test
  void baseEntity_equals_sameId_returnsTrue() {
    Skill s1 = new Skill("A", SkillLevel.BEGINNER, "", 1);
    s1.setId(3);
    Skill s2 = new Skill("B", SkillLevel.EXPERT, "", 2);
    s2.setId(3);
    assertEquals(s1, s2);
  }

  /**
   * Tests equals with different id returns false.
   */
  @Test
  void baseEntity_equals_differentId_returnsFalse() {
    Skill s1 = new Skill("A", SkillLevel.BEGINNER, "", 1);
    s1.setId(1);
    Skill s2 = new Skill("A", SkillLevel.BEGINNER, "", 1);
    s2.setId(2);
    assertNotEquals(s1, s2);
  }

  /**
   * Tests hashCode returns Integer.hashCode of id.
   */
  @Test
  void baseEntity_hashCode_returnsIntegerHash() {
    Skill s = new Skill();
    s.setId(5);
    assertEquals(Integer.hashCode(5), s.hashCode());
  }

  // -------------------------------------------------------------------------
  // User
  // -------------------------------------------------------------------------

  /**
   * Tests User setters update the corresponding fields.
   */
  @Test
  void user_setters_updateFields() {
    User u = new User();
    u.setUsername("alice");
    u.setPassword("secret");
    u.setEmail("alice@example.com");
    assertEquals("alice", u.getUsername());
    assertEquals("secret", u.getPassword());
    assertEquals("alice@example.com", u.getEmail());
  }

  /**
   * Tests User.toString() contains username and email.
   */
  @Test
  void user_toString_containsUsernameAndEmail() {
    User u = new User("bob", "pw", "bob@x.com");
    String str = u.toString();
    assertTrue(str.contains("bob"));
    assertTrue(str.contains("bob@x.com"));
  }

  /**
   * Tests User.equals() with same id and matching username (case-insensitive) returns true.
   */
  @Test
  void user_equals_sameIdAndUsername_returnsTrue() {
    User u1 = new User("Alice", "pw1", "a@x.com");
    u1.setId(5);
    User u2 = new User("alice", "pw2", "b@x.com");
    u2.setId(5);
    assertEquals(u1, u2);
  }

  /**
   * Tests User.equals() with different id returns false.
   */
  @Test
  void user_equals_differentId_returnsFalse() {
    User u1 = new User("alice", "pw", "a@x.com");
    u1.setId(1);
    User u2 = new User("alice", "pw", "a@x.com");
    u2.setId(2);
    assertNotEquals(u1, u2);
  }

  /**
   * Tests User.equals() with null username returns false even if ids match.
   */
  @Test
  void user_equals_nullUsername_returnsFalse() {
    User u1 = new User();
    u1.setId(1);
    User u2 = new User();
    u2.setId(1);
    assertNotEquals(u1, u2);
  }

  /**
   * Tests User.equals() with same id but different non-null usernames returns false.
   */
  @Test
  void user_equals_differentUsername_sameId_returnsFalse() {
    User u1 = new User("alice", "pw", "a@x.com");
    u1.setId(5);
    User u2 = new User("bob", "pw", "b@x.com");
    u2.setId(5);
    assertNotEquals(u1, u2);
  }

  /**
   * Tests User.hashCode() with null username returns 0.
   */
  @Test
  void user_hashCode_nullUsername_returnsZero() {
    User u = new User();
    assertEquals(0, u.hashCode());
  }

  /**
   * Tests User.hashCode() with username returns lowercase hash.
   */
  @Test
  void user_hashCode_nonNullUsername_returnsLowercaseHash() {
    User u = new User("Alice", "pw", "a@x.com");
    assertEquals("alice".hashCode(), u.hashCode());
  }

  // -------------------------------------------------------------------------
  // JobApplication
  // -------------------------------------------------------------------------

  /**
   * Tests JobApplication default constructor sets status to PENDING.
   */
  @Test
  void jobApplication_defaultConstructor_statusIsPending() {
    JobApplication j = new JobApplication();
    assertEquals(ApplicationStatus.PENDING, j.getStatus());
  }

  /**
   * Tests JobApplication.toString() contains company name.
   */
  @Test
  void jobApplication_toString_containsCompany() {
    JobApplication j = new JobApplication("Acme", "Dev", LocalDate.now(), 1);
    assertTrue(j.toString().contains("Acme"));
  }

  /**
   * Tests setCompanyName with null throws IllegalArgumentException.
   */
  @Test
  void jobApplication_setCompanyName_null_throwsException() {
    JobApplication j = new JobApplication();
    assertThrows(IllegalArgumentException.class, () -> j.setCompanyName(null));
  }

  /**
   * Tests setCompanyName with empty string throws IllegalArgumentException.
   */
  @Test
  void jobApplication_setCompanyName_empty_throwsException() {
    JobApplication j = new JobApplication();
    assertThrows(IllegalArgumentException.class, () -> j.setCompanyName("  "));
  }

  /**
   * Tests setStatus with null throws IllegalArgumentException.
   */
  @Test
  void jobApplication_setStatus_null_throwsException() {
    JobApplication j = new JobApplication();
    assertThrows(IllegalArgumentException.class, () -> j.setStatus(null));
  }

  /**
   * Tests getPosition and getApplicationDate from convenience constructor.
   */
  @Test
  void jobApplication_getPosition_getApplicationDate_fromConstructor() {
    LocalDate date = LocalDate.of(2026, 1, 15);
    JobApplication j = new JobApplication("X", "PM", date, 1);
    assertEquals("PM", j.getPosition());
    assertEquals(date, j.getApplicationDate());
  }

  /**
   * Tests setPosition and setApplicationDate update fields.
   */
  @Test
  void jobApplication_setPosition_setApplicationDate_updateFields() {
    JobApplication j = new JobApplication();
    LocalDate date = LocalDate.of(2026, 3, 20);
    j.setPosition("CTO");
    j.setApplicationDate(date);
    assertEquals("CTO", j.getPosition());
    assertEquals(date, j.getApplicationDate());
  }

  /**
   * Tests setApplicationPlatform and getApplicationPlatform update and return the field.
   */
  @Test
  void jobApplication_setApplicationPlatform_getApplicationPlatform() {
    JobApplication j = new JobApplication();
    j.setApplicationPlatform("LinkedIn");
    assertEquals("LinkedIn", j.getApplicationPlatform());
    assertTrue(j.toString().contains("LinkedIn"));
  }

  // -------------------------------------------------------------------------
  // Skill
  // -------------------------------------------------------------------------

  /**
   * Tests Skill default constructor sets level to BEGINNER.
   */
  @Test
  void skill_defaultConstructor_levelIsBeginner() {
    Skill s = new Skill();
    assertEquals(SkillLevel.BEGINNER, s.getLevel());
  }

  /**
   * Tests Skill.toString() contains the skill name.
   */
  @Test
  void skill_toString_containsName() {
    Skill s = new Skill("Python", SkillLevel.EXPERT, "master ML", 1);
    assertTrue(s.toString().contains("Python"));
  }

  /**
   * Tests setGoal and getGoal update and return the goal.
   */
  @Test
  void skill_setGoal_getGoal() {
    Skill s = new Skill();
    s.setGoal("Master streams");
    assertEquals("Master streams", s.getGoal());
  }

  // -------------------------------------------------------------------------
  // InterviewNote
  // -------------------------------------------------------------------------

  /**
   * Tests InterviewNote default constructor creates non-null instance.
   */
  @Test
  void interviewNote_defaultConstructor_notNull() {
    InterviewNote n = new InterviewNote();
    assertNotNull(n);
  }

  /**
   * Tests InterviewNote.toString() contains company name.
   */
  @Test
  void interviewNote_toString_containsCompany() {
    InterviewNote n = new InterviewNote("Google", "Q1", "A1", 5, 1);
    assertTrue(n.toString().contains("Google"));
  }

  /**
   * Tests InterviewNote setters update all fields.
   */
  @Test
  void interviewNote_setters_updateAllFields() {
    InterviewNote n = new InterviewNote();
    n.setCompany("Meta");
    n.setQuestions("Tell me about yourself?");
    n.setNotes("Be concise");
    n.setApplicationId(3);
    assertEquals("Meta", n.getCompany());
    assertEquals("Tell me about yourself?", n.getQuestions());
    assertEquals("Be concise", n.getNotes());
    assertEquals(3, n.getApplicationId());
  }

  /**
   * Tests setInterviewType and getInterviewType update and return the field.
   */
  @Test
  void interviewNote_setInterviewType_getInterviewType() {
    InterviewNote n = new InterviewNote();
    n.setInterviewType("Technical");
    assertEquals("Technical", n.getInterviewType());
    assertTrue(n.toString().contains("Technical"));
  }

  // -------------------------------------------------------------------------
  // CareerMilestone
  // -------------------------------------------------------------------------

  /**
   * Tests CareerMilestone default constructor creates non-null instance.
   */
  @Test
  void careerMilestone_defaultConstructor_notNull() {
    CareerMilestone m = new CareerMilestone();
    assertNotNull(m);
  }

  /**
   * Tests CareerMilestone.toString() contains title.
   */
  @Test
  void careerMilestone_toString_containsTitle() {
    CareerMilestone m = new CareerMilestone("Promoted", LocalDate.now(), "got promoted", 1);
    assertTrue(m.toString().contains("Promoted"));
  }

  /**
   * Tests CareerMilestone setters update all fields.
   */
  @Test
  void careerMilestone_setters_updateAllFields() {
    CareerMilestone m = new CareerMilestone();
    LocalDate date = LocalDate.of(2025, 6, 1);
    m.setTitle("AWS Certified");
    m.setMilestoneDate(date);
    m.setDescription("Passed cloud practitioner exam");
    assertEquals("AWS Certified", m.getTitle());
    assertEquals(date, m.getMilestoneDate());
    assertEquals("Passed cloud practitioner exam", m.getDescription());
  }

  // -------------------------------------------------------------------------
  // Explicit equals / hashCode coverage for each subclass delegation
  // -------------------------------------------------------------------------

  /**
   * Tests JobApplication.equals() and hashCode() delegate to BaseEntity.
   */
  @Test
  void jobApplication_equalsAndHashCode_delegateToBase() {
    JobApplication j1 = new JobApplication("X", "Dev", LocalDate.now(), 1);
    j1.setId(10);
    JobApplication j2 = new JobApplication("Y", "PM", LocalDate.now(), 2);
    j2.setId(10);
    assertEquals(j1, j2);
    assertEquals(j1.hashCode(), j2.hashCode());
    j2.setId(99);
    assertNotEquals(j1, j2);
  }

  /**
   * Tests InterviewNote.equals() and hashCode() delegate to BaseEntity.
   */
  @Test
  void interviewNote_equalsAndHashCode_delegateToBase() {
    InterviewNote n1 = new InterviewNote("A", "q", "n", 1, 1);
    n1.setId(7);
    InterviewNote n2 = new InterviewNote("B", "q2", "n2", 2, 2);
    n2.setId(7);
    assertEquals(n1, n2);
    assertEquals(n1.hashCode(), n2.hashCode());
    n2.setId(8);
    assertNotEquals(n1, n2);
  }

  /**
   * Tests CareerMilestone.equals() and hashCode() delegate to BaseEntity.
   */
  @Test
  void careerMilestone_equalsAndHashCode_delegateToBase() {
    CareerMilestone m1 = new CareerMilestone("A", LocalDate.now(), "d", 1);
    m1.setId(3);
    CareerMilestone m2 = new CareerMilestone("B", LocalDate.now(), "e", 2);
    m2.setId(3);
    assertEquals(m1, m2);
    assertEquals(m1.hashCode(), m2.hashCode());
    m2.setId(4);
    assertNotEquals(m1, m2);
  }
}
