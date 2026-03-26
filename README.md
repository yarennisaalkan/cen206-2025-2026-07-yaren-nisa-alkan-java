<!--
  @file README.md
  @brief Personal Career Tracker — Java console application for career management (CEN206 term project).
-->

# 📋 Personal Career Tracker

> A Java console application for managing job applications, skill development, interview preparation notes, and career milestones.
> Built as a CEN206 Object-Oriented Programming term project.

[![CI](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmet-eren-yuksel-java/actions/workflows/ci.yml/badge.svg)](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmet-eren-yuksel-java/actions/workflows/ci.yml)
[![Release](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmet-eren-yuksel-java/actions/workflows/release.yml/badge.svg)](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmet-eren-yuksel-java/actions/workflows/release.yml)

## Overview

**Personal Career Tracker** is a multi-module Java console application built with full OOP principles.
It supports three swappable storage backends via the `IRepository<T>` pattern and achieves 100% JUnit 5 test coverage.

**Key Features:**
- Job application tracking (status, company, position, dates)
- Skill development logging
- Interview preparation notes
- Career milestone management
- Runtime-switchable storage: Binary / SQLite / MySQL

---

## Team

| Name | Role | Email |
|------|------|-------|
| Yaren Nisa ALKAN | Developer / Designer | yarennisa_alkan23@erdogan.edu.tr |
| Sudenaz ORHAN | Developer / Designer | sudenaz_orhan23@erdogan.edu.tr |
| Ahmet Eren YUKSEL | Developer / Designer | ahmeteren_yuksel23@erdogan.edu.tr |
| Dilruba TAN | Developer / Designer | dilruba_tan23@erdogan.edu.tr |

### Contributions

* **Yaren Nisa ALKAN**: Core architecture (IRepository, BaseEntity), Storage implementations (Binary, SQLite, MySQL), App entry-point, and MainMenu structure.
* **Sudenaz ORHAN**: JobApplication and Skill CRUD operations & console menus, Console Keyboard Navigation, JUnit5 Tests, UI/UX Designs (Figma, Draw.io, ProjectLibre), JobApplication Swing Screens, and CI/CD pipelines.
* **Ahmet Eren YUKSEL**: User and Auth (Login/Register) operations, JUnit5 Tests, UML Diagrams (PlantUML), User/Auth Swing screens, and Docker configuration.
* **Dilruba TAN**: InterviewNote and Milestone CRUD operations & console menus, Settings Menu (Runtime Backend Switching), JUnit5 Tests, and Skill & InterviewNote Swing Screens.

## Releases

- [![GitHub release badge](https://badgen.net/github/release/yarennisaalkan/cen206-2025-2026-07-ahmet-eren-yuksel-java)](https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmet-eren-yuksel-java/releases/latest)

## Test Coverage

| Type | Badge |
|------|-------|
| Combined | ![All](assets/badge_combined.svg) |
| Branch | ![Branch Coverage](assets/badge_branchcoverage.svg) |
| Line | ![Line Coverage](assets/badge_linecoverage.svg) |
| Method | ![Method Coverage](assets/badge_methodcoverage.svg) |

---

## Project Structure
```
cen206-hw-yaren-nisa-alkan-java/
├── lib/                    # Library module (business logic)
│   └── src/
│       ├── main/java/com/careertracker/
│       │   ├── model/      # Entity classes (BaseEntity, User, JobApplication, ...)
│       │   ├── repository/ # IRepository<T>, BinaryRepository, SqliteRepository, MySqlRepository
│       │   ├── service/    # Service layer (UserService, JobApplicationService, ...)
│       │   └── config/     # StorageConfig, StorageBackend
│       └── test/java/      # JUnit 5 tests (100% coverage)
├── app/                    # Application module (console UI)
│   └── src/
│       ├── main/java/com/careertracker/
│       │   ├── ui/         # Console menu classes (MainMenu, AuthMenu, ...)
│       │   └── App.java    # Entry point
│       └── test/java/      # App module tests
├── design/
│   ├── plantuml/           # Class, Sequence, Use-Case, Activity, State, ER, Gantt (.puml + .png)
│   ├── c4/                 # C4 Model: Context / Container / Component (.puml + .png)
│   ├── umple/              # UMPLE domain model (.ump)
│   ├── figma/console/      # Console screen wireframes
│   ├── drawio/             # Deployment diagram (.drawio + .png)
│   └── projectlibre/       # Gantt chart (.xml)
├── docs/                   # Doxygen PDF documentation
├── report/                 # Project report (.docx)
├── test-coverage/          # JaCoCo HTML coverage report
├── docker-compose.yml      # MySQL 8.0 service definition
├── pom.xml                 # Parent Maven POM (multi-module)
├── LICENSE
└── CHANGELOG.md
```

---

## Prerequisites

Before you begin, make sure the following tools are installed on your system.

### 1. JDK 17

Download and install **Eclipse Temurin JDK 17** (recommended):
👉 https://adoptium.net/temurin/releases/?version=17

Verify installation:
```bash
java -version
# Expected: openjdk version "17.x.x"
```

### 2. Apache Maven 3.8+

Download from the official site:
👉 https://maven.apache.org/download.cgi

After extracting, add Maven's `bin` directory to your system `PATH`.

Verify installation:
```bash
mvn -version
# Expected: Apache Maven 3.8.x or higher
```

> **Windows tip:** You can also install Maven via Chocolatey:
> ```powershell
> choco install maven
> ```

### 3. Docker Desktop (for MySQL backend only)

Required only if you plan to use the MySQL storage backend.

Download:
👉 https://www.docker.com/products/docker-desktop

Verify installation:
```bash
docker --version
docker compose version
```

---

## Installation & Setup

### Step 1 — Clone the Repository
```bash
# Clone
git clone https://github.com/yarennisaalkan/cen206-2025-2026-07-ahmet-eren-yuksel-java.git
cd cen206-hw-yaren-nisa-alkan-java
```

### Step 2 — Verify Your Java & Maven Versions
```bash
java -version   # Must be 17+
mvn -version    # Must be 3.8+
```

If the versions are incorrect, revisit the [Prerequisites](#prerequisites) section.

### Step 3 — Install Dependencies

Maven will automatically download all required dependencies on first build.
No manual installation needed beyond JDK and Maven.
```bash
mvn dependency:resolve
```

### Step 4 — (Optional) Start MySQL with Docker

Only required if you want to use the MySQL storage backend:
```bash
docker-compose up -d
```

This starts a MySQL 8.0 container with the credentials defined in `docker-compose.yml`.

Verify the container is running:
```bash
docker ps
```

### Step 5 — Build the Project
```bash
mvn clean verify
```

This compiles all modules, runs all tests, and generates the JaCoCo coverage report.

---

## Build & Run

### Option A — Maven
```bash
cd app
mvn exec:java -Dexec.mainClass="com.careertracker.App"
```

### Option B — Build Script (Windows)
```batch
7-build-app.bat
```

---

## Storage Backends

The application supports three storage backends, switchable at runtime from the **Settings** menu:

| Backend | Class | Dependency |
|---------|-------|------------|
| Binary (`.bin`) | `BinaryRepository<T>` | Java Serialization (built-in) |
| SQLite (`.db`) | `SqliteRepository<T>` | `org.xerial:sqlite-jdbc` |
| MySQL | `MySqlRepository<T>` | `mysql-connector-j` + Docker |

> Default backend on first launch: **Binary**

---

## Running Tests

Run all tests and generate the JaCoCo HTML coverage report:
```bash
mvn clean test jacoco:report
```

Open the report in your browser:
```
lib/target/site/jacoco/index.html
```

---

## Releases

[![GitHub release](https://badgen.net/github/release/yarennisaalkan/cen206-hw-yaren-nisa-alkan-java)](https://github.com/yarennisaalkan/cen206-hw-yaren-nisa-alkan-java/releases/latest)

See [CHANGELOG.md](CHANGELOG.md) for version history.

---

## License

This project is licensed under the **MIT License** � see [LICENSE](LICENSE) for details.
