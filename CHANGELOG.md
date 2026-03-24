# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed
- Synced `design/umple/model.ump` with Java implementation: added `updatedAt` and `userId` to
  `BaseEntity` (matching `BaseEntity.java`); removed duplicate `userId` fields from `JobApplication`,
  `Skill`, `InterviewNote`, and `CareerMilestone` subclasses.
- Added `updated_at : DATETIME` column to all entities in `design/plantuml/er.puml` to match
  `BaseEntity.updatedAt`; regenerated `er.png`.
- Removed non-existent `ADVANCED` value from `SkillLevel` enum in `class.puml`, `model.ump`, and
  `activity-trackProgress.puml`; Java source only defines BEGINNER / INTERMEDIATE / EXPERT.
- Fixed `ConsoleHelper` section in `class.puml`: removed non-existent `readInt` method; corrected
  `showMenu` signature (added `min` and `max` params); added missing public methods
  (`printHeader`, `printSeparator`, `printSuccess`, `printInfo`, `readNonEmpty`, `readChoice`,
  `readPositiveInt`, `getScanner`, `getOut`, `getNavigator`); corrected field visibility to `+`
  for public ANSI constants.
- Fixed `StorageConfig` section in `class.puml`: renamed `PROPERTIES_FILE` → `propertiesPath`
  (matches Java field name); added missing `getPropertiesPath()` and `setPropertiesPath()` methods.
- Corrected `UserService` in `class.puml`: removed non-existent `isLoggedIn()` method; added
  missing `findById(id: int): User`.
- Corrected `App` method visibility in `class.puml`: `run`, `buildNavigator`, and
  `closeTerminalQuietly` are package-private (`~`), not public (`+`).
- Added missing `@file App.java` Doxygen file-level comment to `App.java` for 100% Coverxygen
  coverage consistency.
- Regenerated `class.png` and `activity-trackProgress.png` from corrected PUML sources.


- Enabled SpotBugs static analysis (was skipped); added `spotbugs-exclude.xml` with justified
  suppressions for DI-pattern false positives (EI_EXPOSE_REP/EI_EXPOSE_REP2, CT_CONSTRUCTOR_THROW)
  and `RV_RETURN_VALUE_IGNORED_BAD_PRACTICE` in BinaryRepository; 0 bugs reported.
- Fixed `DM_DEFAULT_ENCODING` SpotBugs warning in `App.java` — Scanner now uses explicit
  `StandardCharsets.UTF_8` instead of the platform default encoding.
- Generated and committed Doxygen documentation PDFs (`docs/doxygen-lib.pdf`,
  `docs/doxygen-test.pdf`) required by midterm submission rules.
- Corrected `design/plantuml/class.puml`: `JobApplication` fields now match Java (`companyName`
  instead of `company`; removed non-existent `salary`, `location`, `contactPerson`); `Skill`
  fields corrected to `name`, `level`, `goal` (removed `targetLevel`, `progressPercentage`,
  `notes`); `InterviewNote` fields corrected to `company`, `questions`, `notes`, `applicationId`
  (removed `companyName`, `interviewDate`, `generalNotes`, `rating`); `CareerMilestone` removed
  non-existent `milestoneType` field.
- Corrected `design/plantuml/er.puml`: removed non-existent `full_name`/`role` from `User`;
  renamed `company` → `company_name` in `JobApplication` and removed `salary`/`location`/
  `contact_person`; `Skill` now shows `goal` instead of `target_level`/`progress_percentage`/
  `notes`; `InterviewNote` now shows `company`/`questions`/`notes` instead of `company_name`/
  `interview_date`/`general_notes`/`rating`; `CareerMilestone` removed non-existent `type`.
- Corrected `design/umple/model.ump`: removed `MilestoneType` and `UserRole` enums; removed
  non-existent fields (`fullName`, `role` from `User`; `salary`/`location`/`contactPerson` from
  `JobApplication`; `targetLevel`/`progressPercentage`/`notes` from `Skill`; `companyName`/
  `interviewDate`/`generalNotes`/`rating` from `InterviewNote`; `type` from `CareerMilestone`);
  added correct fields to match actual Java implementation.
- Regenerated `class.png` and `er.png` from corrected PUML sources.
- Added JaCoCo 100% coverage gate to CI workflow (`ci.yml`) — build now fails if any instructions
  are missed.
- Fixed `release.yml` tag trigger pattern to include `midterm-v*` and `final-v*`; changed
  permissions to `contents: write`; replaced deprecated `create-release@v1` and
  `upload-release-asset@v1` actions with `softprops/action-gh-release@v2`; added packaging step
  producing all 9 required `windows-*.tar.gz` release artifacts.
- Added missing `@file`/`@brief` Doxygen tags to all `ctracker-app` UI source files to preserve
  100% Coverxygen documentation coverage.
- Updated `design/plantuml/usecase.puml` to include all CRUD use cases (Delete, Update) for every
  module and all missing use cases (Logout, View Current Settings); regenerated `usecase.png`.

## [1.0.0] - 2026-03-27

### Added
- Dual-module Maven structure (`lib` and `app`).
- Full Entity model: `User`, `JobApplication`, `Skill`, `InterviewNote`, `CareerMilestone`.
- `IRepository<T>` interface for generic data access (Strategy pattern).
- `BinaryRepository`, `SqliteRepository`, and `MySqlRepository` implementations.
- `StorageConfig` and `RepositoryFactory` for runtime backend switching.
- Core service layer (`UserService`, `JobApplicationService`, `SkillService`, `InterviewNoteService`, `CareerMilestoneService`).
- Console UI menus with keyboard navigation (arrow keys, Tab, number entry).
- `docker-compose.yml` for MySQL 8.0 container deployment.
- JUnit 5 test cases reaching 100% statement coverage (JaCoCo).
- Code style enforcement with Checkstyle (Google Java Style) and SpotBugs.
- PlantUML diagrams: Class, Sequence (×4), Use-Case, Activity (×3), State, ER, Gantt.
- C4 Model diagrams: Context, Container, Component (using C4-PlantUML library).
- UMPLE domain model (`model.ump`).
- Figma wireframes for all console screens (8 screens including error states).
- draw.io Deployment diagram.
- ProjectLibre Gantt chart covering both Midterm and Final phases.
- Doxygen documentation with 100% coverage (PDF only).
- MIT License.
