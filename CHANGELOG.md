# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed
- Enabled SpotBugs static analysis (was skipped); added `spotbugs-exclude.xml` with justified
  suppressions for DI-pattern false positives (EI_EXPOSE_REP/EI_EXPOSE_REP2, CT_CONSTRUCTOR_THROW)
  and `RV_RETURN_VALUE_IGNORED_BAD_PRACTICE` in BinaryRepository; 0 bugs reported.
- Fixed `DM_DEFAULT_ENCODING` SpotBugs warning in `App.java` — Scanner now uses explicit
  `StandardCharsets.UTF_8` instead of the platform default encoding.
- Generated and committed Doxygen documentation PDFs (`docs/doxygen-lib.pdf`,
  `docs/doxygen-test.pdf`) required by midterm submission rules.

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
