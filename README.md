<!--! \brief Java console application for managing career activities including job applications, skill development, interview notes, and milestones (CEN206 OOP term project). -->

# Personal Career Tracker (CEN206 Term Project)

[![CI](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmeteren-yuksel-java/actions/workflows/ci.yml/badge.svg)](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmeteren-yuksel-java/actions/workflows/ci.yml)
[![Release](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmeteren-yuksel-java/actions/workflows/release.yml/badge.svg)](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmeteren-yuksel-java/actions/workflows/release.yml)

## Overview

Personal Career Tracker is a Java console application for managing job applications, skill development, interview preparation notes, and career milestones. Built as a CEN206 Object-Oriented Programming term project with full OOP principles, IRepository pattern (Binary/SQLite/MySQL), and 100% JUnit 5 test coverage.

## Team

| Name | Role | Email |
|------|------|-------|
| Yaren Nisa ALKAN | Developer / Designer | yarennisa_alkan23@erdogan.edu.tr |
| Sudenaz ORHAN | Developer / Designer | sudenaz_orhan23@erdogan.edu.tr |
| Ahmet Eren YUKSEL | Developer / Designer | ahmeteren_yuksel23@erdogan.edu.tr |
| Dilruba TAN | Developer / Designer | dilruba_tan23@erdogan.edu.tr |

## Releases

- [![GitHub release badge](https://badgen.net/github/release/yarennisaalkan/cen206-2025-2026-07-ahmeteren-yuksel-java)](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmeteren-yuksel-java/releases/latest)

## Test Coverage

**Coverage**
- ![All](assets/badge_combined.svg)

**Branch Coverage**
- ![Branch Coverage](assets/badge_branchcoverage.svg)

**Line Coverage**
- ![Line Coverage](assets/badge_linecoverage.svg)

**Method Coverage**
- ![Method Coverage](assets/badge_methodcoverage.svg)

## Project Structure

```
cen206-hw-yaren-nisa-alkan-java/
├── lib/                    # Library module (business logic)
│   └── src/
│       ├── main/java/com/careertracker/
│       │   ├── model/      # Entity classes (BaseEntity, User, JobApplication, ...)
│       │   ├── repository/  # IRepository<T>, BinaryRepository, SqliteRepository, MySqlRepository
│       │   ├── service/     # Service layer (UserService, JobApplicationService, ...)
│       │   └── config/      # StorageConfig, StorageBackend
│       └── test/java/       # JUnit 5 tests (100% coverage)
├── app/                    # Application module (console UI)
│   └── src/
│       ├── main/java/com/careertracker/
│       │   ├── ui/          # Console menu classes (MainMenu, AuthMenu, ...)
│       │   └── App.java     # Entry point
│       └── test/java/       # App module tests
├── design/                 # Design documents
│   ├── plantuml/           # Class, Sequence, Use-Case, Activity, State, ER, Gantt (.puml + .png)
│   ├── c4/                 # C4 Model Context/Container/Component (.puml + .png)
│   ├── umple/              # UMPLE domain model (.ump)
│   ├── figma/console/      # Figma console screen wireframes
│   ├── drawio/             # Deployment diagram (.drawio + .png)
│   └── projectlibre/       # ProjectLibre Gantt chart (.xml)
├── docs/                   # Doxygen PDF documentation
├── report/                 # Project report (.docx)
├── test-coverage/          # JaCoCo HTML coverage report
├── docker-compose.yml      # MySQL 8.0 service
├── pom.xml                 # Parent Maven POM (multi-module)
├── LICENSE                 # MIT License
└── CHANGELOG.md            # Versioned changelog
```

## Prerequisites

- **JDK 17** (Temurin recommended)
- **Maven 3.8+**
- **Docker** (for MySQL backend)

## Build & Run

```bash
# Clone
git clone https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmeteren-yuksel-java.git
cd cen206-hw-yaren-nisa-alkan-java

# Build and test
mvn clean verify

# Run the application
cd app
mvn exec:java -Dexec.mainClass="com.careertracker.App"
```

Or use the provided build script:
```batch
7-build-app.bat
```

## Storage Backends

The application supports three storage backends, switchable at runtime from the Settings menu:

| Backend | Implementation | Dependency |
|---------|---------------|------------|
| Binary (.bin) | `BinaryRepository<T>` | Java Serialization |
| SQLite (.db) | `SqliteRepository<T>` | org.xerial:sqlite-jdbc |
| MySQL | `MySqlRepository<T>` | mysql-connector-j + Docker |

### MySQL Setup

```bash
docker-compose up -d
```

## Test Coverage

```bash
mvn clean test jacoco:report
# Report: lib/target/site/jacoco/index.html
```

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE) for details.

<!--! @file README.md @brief Personal Career Tracker - Java console application for career management (CEN206 term project). -->
