package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.CareerMilestone;
import com.careertracker.model.InterviewNote;
import com.careertracker.model.JobApplication;
import com.careertracker.model.Skill;
import com.careertracker.model.SkillLevel;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for the exception-handling paths in SkillService, InterviewNoteService,
 * and CareerMilestoneService.
 *
 * <p>Uses {@link ThrowingRepository} to force {@link com.careertracker.repository.RepositoryException}
 * on every repository call, ensuring the service's catch blocks are exercised.</p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class ServiceExceptionPathsTest {

  /** SkillService backed by a repository that always throws. */
  private SkillService skillService;

  /** InterviewNoteService backed by a repository that always throws. */
  private InterviewNoteService noteService;

  /** CareerMilestoneService backed by a repository that always throws. */
  private CareerMilestoneService milestoneService;

  /** UserService backed by a repository that always throws. */
  private UserService userService;

  /** JobApplicationService backed by a repository that always throws. */
  private JobApplicationService jobService;

  /**
   * Creates services with the ThrowingRepository before each test.
   */
  @BeforeEach
  void setUp() {
    skillService = new SkillService(new ThrowingRepository<>());
    noteService = new InterviewNoteService(new ThrowingRepository<>());
    milestoneService = new CareerMilestoneService(new ThrowingRepository<>());
    userService = new UserService(new ThrowingRepository<>());
    jobService = new JobApplicationService(new ThrowingRepository<>());
  }

  // -------------------------------------------------------------------------
  // SkillService exception paths
  // -------------------------------------------------------------------------

  /**
   * Tests that SkillService.add() wraps RepositoryException in ServiceException.
   */
  @Test
  void skillService_add_repositoryFailure_throwsServiceException() {
    Skill skill = new Skill("Java", SkillLevel.BEGINNER, "", 1);
    assertThrows(ServiceException.class, () -> skillService.add(skill));
  }

  /**
   * Tests that SkillService.findByUser() wraps RepositoryException in ServiceException.
   */
  @Test
  void skillService_findByUser_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> skillService.findByUser(1));
  }

  /**
   * Tests that SkillService.findById() wraps RepositoryException in ServiceException.
   */
  @Test
  void skillService_findById_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> skillService.findById(1));
  }

  /**
   * Tests that SkillService.update() wraps RepositoryException in ServiceException.
   */
  @Test
  void skillService_update_repositoryFailure_throwsServiceException() {
    Skill skill = new Skill("Java", SkillLevel.BEGINNER, "", 1);
    assertThrows(ServiceException.class, () -> skillService.update(skill));
  }

  /**
   * Tests that SkillService.delete() wraps RepositoryException in ServiceException.
   */
  @Test
  void skillService_delete_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> skillService.delete(1));
  }

  /**
   * Tests that SkillService.findAll() wraps RepositoryException in ServiceException.
   */
  @Test
  void skillService_findAll_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> skillService.findAll());
  }

  // -------------------------------------------------------------------------
  // InterviewNoteService exception paths
  // -------------------------------------------------------------------------

  /**
   * Tests that InterviewNoteService.add() wraps RepositoryException in ServiceException.
   */
  @Test
  void noteService_add_repositoryFailure_throwsServiceException() {
    InterviewNote note = new InterviewNote("Acme", "Q", "A", 0, 1);
    assertThrows(ServiceException.class, () -> noteService.add(note));
  }

  /**
   * Tests that InterviewNoteService.findByUser() wraps RepositoryException in ServiceException.
   */
  @Test
  void noteService_findByUser_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> noteService.findByUser(1));
  }

  /**
   * Tests that InterviewNoteService.findById() wraps RepositoryException in ServiceException.
   */
  @Test
  void noteService_findById_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> noteService.findById(1));
  }

  /**
   * Tests that InterviewNoteService.update() wraps RepositoryException in ServiceException.
   */
  @Test
  void noteService_update_repositoryFailure_throwsServiceException() {
    InterviewNote note = new InterviewNote("Acme", "Q", "A", 0, 1);
    assertThrows(ServiceException.class, () -> noteService.update(note));
  }

  /**
   * Tests that InterviewNoteService.delete() wraps RepositoryException in ServiceException.
   */
  @Test
  void noteService_delete_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> noteService.delete(1));
  }

  /**
   * Tests that InterviewNoteService.findAll() wraps RepositoryException in ServiceException.
   */
  @Test
  void noteService_findAll_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> noteService.findAll());
  }

  // -------------------------------------------------------------------------
  // CareerMilestoneService exception paths
  // -------------------------------------------------------------------------

  /**
   * Tests that CareerMilestoneService.add() wraps RepositoryException in ServiceException.
   */
  @Test
  void milestoneService_add_repositoryFailure_throwsServiceException() {
    CareerMilestone m = new CareerMilestone("Cert", LocalDate.now(), "desc", 1);
    assertThrows(ServiceException.class, () -> milestoneService.add(m));
  }

  /**
   * Tests that CareerMilestoneService.findByUser() wraps RepositoryException in ServiceException.
   */
  @Test
  void milestoneService_findByUser_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> milestoneService.findByUser(1));
  }

  /**
   * Tests that CareerMilestoneService.findById() wraps RepositoryException in ServiceException.
   */
  @Test
  void milestoneService_findById_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> milestoneService.findById(1));
  }

  /**
   * Tests that CareerMilestoneService.update() wraps RepositoryException in ServiceException.
   */
  @Test
  void milestoneService_update_repositoryFailure_throwsServiceException() {
    CareerMilestone m = new CareerMilestone("Cert", LocalDate.now(), "desc", 1);
    assertThrows(ServiceException.class, () -> milestoneService.update(m));
  }

  /**
   * Tests that CareerMilestoneService.delete() wraps RepositoryException in ServiceException.
   */
  @Test
  void milestoneService_delete_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> milestoneService.delete(1));
  }

  /**
   * Tests that CareerMilestoneService.findAll() wraps RepositoryException in ServiceException.
   */
  @Test
  void milestoneService_findAll_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> milestoneService.findAll());
  }

  // -------------------------------------------------------------------------
  // UserService exception paths
  // -------------------------------------------------------------------------

  /**
   * Tests that UserService.register() wraps RepositoryException in ServiceException.
   */
  @Test
  void userService_register_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> userService.register("alice", "pw", "a@x.com"));
  }

  /**
   * Tests that UserService.login() wraps RepositoryException in ServiceException.
   */
  @Test
  void userService_login_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> userService.login("alice", "pw"));
  }

  /**
   * Tests that UserService.findById() wraps RepositoryException in ServiceException.
   */
  @Test
  void userService_findById_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> userService.findById(1));
  }

  /**
   * Tests that UserService.findAll() wraps RepositoryException in ServiceException.
   */
  @Test
  void userService_findAll_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> userService.findAll());
  }

  /**
   * Tests UserService.logout() when no user is currently logged in (null branch).
   */
  @Test
  void userService_logout_withNullCurrentUser_doesNotThrow() {
    // currentUser is null since we never logged in — exercises the null ternary branch
    userService.logout();
    assertNull(userService.getCurrentUser());
  }

  /**
   * Tests UserService.loginAsGuest() returns a guest user with id 0.
   */
  @Test
  void userService_loginAsGuest_returnsGuestWithIdZero() {
    var guest = userService.loginAsGuest();
    assertNotNull(guest);
    assertEquals(0, guest.getId());
  }

  /**
   * Tests UserService.register() with a null password throws ServiceException (validation path).
   */
  @Test
  void userService_register_nullPassword_throwsServiceException() {
    assertThrows(ServiceException.class, () -> userService.register("alice", null, "a@x.com"));
  }

  /**
   * Tests UserService.register() with an empty password throws ServiceException.
   */
  @Test
  void userService_register_emptyPassword_throwsServiceException() {
    assertThrows(ServiceException.class, () -> userService.register("alice", "", "a@x.com"));
  }

  /**
   * Tests UserService.register() with a null username throws ServiceException.
   */
  @Test
  void userService_register_nullUsername_throwsServiceException() {
    assertThrows(ServiceException.class, () -> userService.register(null, "pw", "a@x.com"));
  }

  // -------------------------------------------------------------------------
  // JobApplicationService exception paths
  // -------------------------------------------------------------------------

  /**
   * Tests that JobApplicationService.add() wraps RepositoryException in ServiceException.
   */
  @Test
  void jobService_add_repositoryFailure_throwsServiceException() {
    JobApplication app = new JobApplication("Acme", "Dev", LocalDate.now(), 1);
    assertThrows(ServiceException.class, () -> jobService.add(app));
  }

  /**
   * Tests that JobApplicationService.findByUser() wraps RepositoryException in ServiceException.
   */
  @Test
  void jobService_findByUser_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> jobService.findByUser(1));
  }

  /**
   * Tests that JobApplicationService.findById() wraps RepositoryException in ServiceException.
   */
  @Test
  void jobService_findById_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> jobService.findById(1));
  }

  /**
   * Tests that JobApplicationService.update() wraps RepositoryException in ServiceException.
   */
  @Test
  void jobService_update_repositoryFailure_throwsServiceException() {
    JobApplication app = new JobApplication("Acme", "Dev", LocalDate.now(), 1);
    assertThrows(ServiceException.class, () -> jobService.update(app));
  }

  /**
   * Tests that JobApplicationService.delete() wraps RepositoryException in ServiceException.
   */
  @Test
  void jobService_delete_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> jobService.delete(1));
  }

  /**
   * Tests that JobApplicationService.findAll() wraps RepositoryException in ServiceException.
   */
  @Test
  void jobService_findAll_repositoryFailure_throwsServiceException() {
    assertThrows(ServiceException.class, () -> jobService.findAll());
  }
}
