package com.careertracker.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.careertracker.model.CareerMilestone;
import com.careertracker.model.InterviewNote;
import com.careertracker.model.JobApplication;
import com.careertracker.model.Skill;
import com.careertracker.model.User;
import com.careertracker.repository.BinaryRepository;
import java.io.File;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Targeted coverage tests for missed branches in service classes.
 *
 * <p>Covers:
 * <ul>
 *   <li>SkillService L42 — {@code skill.getName() == null} branch</li>
 *   <li>InterviewNoteService L42 — {@code note.getCompany() == null} branch</li>
 *   <li>CareerMilestoneService L42 — {@code milestone.getTitle() == null} branch</li>
 *   <li>JobApplicationService L44 — {@code application.getCompanyName() == null} branch</li>
 *   <li>UserService L84 — {@code equalsIgnoreCase(username)} false branch
 *       (username in repo does not match attempted login name)</li>
 *   <li>UserService L137 — {@code return repository.findById(id)} success path</li>
 * </ul>
 * </p>
 *
 * @author Yaren Nisa ALKAN
 * @version 1.0.0
 */
class ServiceMissedBranchTest {

  /** Binary repository for User tests. */
  private BinaryRepository<User> userRepo;

  /** UserService under test. */
  private UserService userService;

  /**
   * Creates fresh repository and service instances before each test.
   */
  @BeforeEach
  void setUp() {
    userRepo = new BinaryRepository<>(User.class);
    // Ensure clean state
    File f = new File(userRepo.getFilePath());
    if (f.exists()) {
      f.delete();
    }
    userService = new UserService(userRepo);
  }

  /**
   * Removes the binary data file after each test.
   */
  @AfterEach
  void tearDown() {
    File f = new File(userRepo.getFilePath());
    if (f.exists()) {
      f.delete();
    }
  }

  // ── SkillService ─────────────────────────────────────────────────────────

  /**
   * Passes a Skill with {@code null} name to {@link SkillService#add}.
   *
   * <p>The condition at L42 is {@code skill == null || skill.getName() == null || ...}.
   * With a non-null skill and a null name, the second operand ({@code skill.getName() == null})
   * evaluates to {@code true} — covering the previously-missed {@code ||} branch.</p>
   */
  @Test
  void skillService_add_nullName_throwsServiceException() {
    SkillService service = new SkillService(new ThrowingRepository<>());
    Skill skill = new Skill();
    // skill.getName() == null → true branch at L42
    assertThrows(ServiceException.class, () -> service.add(skill));
  }

  // ── InterviewNoteService ─────────────────────────────────────────────────

  /**
   * Passes an {@link InterviewNote} with {@code null} company to
   * {@link InterviewNoteService#add}.
   *
   * <p>Covers the {@code note.getCompany() == null} true branch at L42.</p>
   */
  @Test
  void interviewNoteService_add_nullCompany_throwsServiceException() {
    InterviewNoteService service = new InterviewNoteService(new ThrowingRepository<>());
    InterviewNote note = new InterviewNote();
    // note.getCompany() == null → true branch at L42
    assertThrows(ServiceException.class, () -> service.add(note));
  }

  // ── CareerMilestoneService ───────────────────────────────────────────────

  /**
   * Passes a {@link CareerMilestone} with {@code null} title to
   * {@link CareerMilestoneService#add}.
   *
   * <p>Covers the {@code milestone.getTitle() == null} true branch at L42.</p>
   */
  @Test
  void careerMilestoneService_add_nullTitle_throwsServiceException() {
    CareerMilestoneService service = new CareerMilestoneService(new ThrowingRepository<>());
    CareerMilestone milestone = new CareerMilestone();
    // milestone.getTitle() == null → true branch at L42
    assertThrows(ServiceException.class, () -> service.add(milestone));
  }

  // ── JobApplicationService ────────────────────────────────────────────────

  /**
   * Passes a {@link JobApplication} with {@code null} company name to
   * {@link JobApplicationService#add}.
   *
   * <p>Covers the {@code application.getCompanyName() == null} true branch at L43.</p>
   */
  @Test
  void jobApplicationService_add_nullCompanyName_throwsServiceException() {
    JobApplicationService service = new JobApplicationService(new ThrowingRepository<>());
    JobApplication application = new JobApplication();
    // application.getCompanyName() == null → true branch at L43
    assertThrows(ServiceException.class, () -> service.add(application));
  }

  /**
   * Passes a {@link JobApplication} with a blank (whitespace-only) company name to
   * {@link JobApplicationService#add}.
   *
   * <p>With a non-null but blank company name, the first two {@code ||} conditions at
   * L43 both evaluate to {@code false}, so the third condition at L44
   * ({@code getCompanyName().trim().isEmpty()}) is evaluated and returns {@code true} —
   * covering the previously missed true branch at L44.
   *
   * <p>The parameterized constructor is used instead of {@code setCompanyName()}
   * because the setter validates and rejects blank strings.</p>
   */
  @Test
  void jobApplicationService_add_blankCompanyName_throwsServiceException() {
    JobApplicationService service = new JobApplicationService(new ThrowingRepository<>());
    // Parameterized constructor assigns directly to the field (no setter validation),
    // resulting in a non-null but whitespace-only company name.
    JobApplication application = new JobApplication("   ", null, null, 1);
    // getCompanyName() == "   " (non-null) → trim().isEmpty() == true → L44 true branch
    assertThrows(ServiceException.class, () -> service.add(application));
  }

  // ── UserService L84 ──────────────────────────────────────────────────────

  /**
   * Registers one user ("alice") then attempts login with a different username ("bob").
   *
   * <p>Inside the for-loop at L84, {@code u.getUsername().equalsIgnoreCase("bob")}
   * returns {@code false} for the stored "alice" entry — the {@code &&} operator
   * short-circuits and the second operand (password check) is never evaluated.
   * This is the false-first branch of the compound condition that was previously
   * unexercised.</p>
   *
   * @throws ServiceException if registration fails
   */
  @Test
  void userService_login_nonMatchingUsername_throwsServiceException() throws ServiceException {
    userService.register("alice", "secret", "alice@mail.com");
    // "bob" != "alice" (case-insensitive) → equalsIgnoreCase returns false → false-first branch
    assertThrows(ServiceException.class,
        () -> userService.login("bob", "secret"));
  }

  // ── UserService L137 ─────────────────────────────────────────────────────

  /**
   * Registers a user and then calls {@link UserService#findById} with the assigned id.
   *
   * <p>Covers the {@code return repository.findById(id)} success path at L137 —
   * the normal return of the repository call when no exception is thrown.</p>
   *
   * @throws ServiceException if registration or lookup fails
   */
  @Test
  void userService_findById_existingUser_returnsUser() throws ServiceException {
    User registered = userService.register("carol", "pw", "carol@mail.com");
    User found = userService.findById(registered.getId());
    assertNotNull(found);
  }
}
