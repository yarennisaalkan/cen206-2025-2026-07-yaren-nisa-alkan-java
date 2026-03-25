# Dilruba Tan (Person 2) - Individual Kanban Board & Backlog

According to the Project Guidelines (`CEN206_Proje07_EksiksizRehber.pdf`) and the task allocations, here is the Kanban board and Backlog for **Dilruba Tan (Person 2)**.

*Note: The instructor allows English (Backlog / In Progress / In Review / Done) or Turkish naming for columns, however, the English GitHub Projects format is used here to match the repo's language flow.*

---

## 📋 BACKLOG
*All of the tasks below must be opened as GitHub Issues and linked to the "Midterm" milestone (deadline: March 27).*

**Common / Infrastructure Tasks:**
- [ ] `chore:` Fork the repository, set up branch protection rules, and run the `1-configure-pre-commit.bat` script.
- [ ] `docs:` Participate in/approve adding the README and LICENSE (MIT) files to the project root.

**Design Tasks (Days 3-4):**
- [ ] `design:` Design Figma console wireframes (All screens + Error screens - *collaborate with Sudenaz [Person 3]*).

**Development Tasks (Days 4-8):**
- [ ] `feat(jobapp):` Create the `JobApplication` entity class extending BaseEntity for the **Job Application Tracker** module.
- [ ] `feat(jobapp):` Write the Service layer to handle CRUD (Create/Read/Update/Delete) operations for job applications.
- [ ] `feat(jobapp):` Create the Console Menu UI layer for job applications (compatible with keyboard navigation and arrow keys).
- [ ] `feat(settings):` Develop the Settings menu (Runtime storage switching: Binary/SQLite/MySQL - *collaborate with Sudenaz [Person 3]*).

**Testing & Quality Tasks (Days 7-14):**
- [ ] `test(jobapp):` Write JUnit5 tests for `JobApplicationServiceTest` using Mock repository (Mandatory 100% coverage).
- [ ] `docs(jobapp):` Add Javadoc/Doxygen comments (`@param`, `@return`, `@throws`, etc.) for all public methods in the Job Application module.
- [ ] `chore:` Ensure the written code passes `mvn verify` (Windows & WSL), Checkstyle, and SpotBugs tests with 0 errors.
- [ ] `docs:` Record a presentation video (`.mp4`, max 4 minutes) explaining the developed module to be added to the Teams ZIP file.

---

## 🚀 IN PROGRESS
*(Currently active 1 or 2 issues should be here. For example, day 1 tasks are added below. You should open this issue and pull it here.)*

- [ ] `chore:` Set up the cross-platform development environment (JDK 17, Eclipse, Docker) and clone the team repository (`cen206-hw-yaren-nisa-alkan-java`) to the local machine.

---

## 🔍 IN REVIEW
*(When you open a Pull Request (PR) to send your code to the `main` branch, the Issue should move here. Tasks waiting for approval from at least one team member.)*

- *No tasks are currently in review.*

---

## ✅ DONE
*(When a PR is approved and merged into the `main` branch, the Issue moves here.)*

- *No tasks have been completed yet.*

---

### 💡 Workflow Recommendations for Dilruba (Extracted from Guidelines):
1. **GitHub Flow:** Direct commits to the `main` branch are forbidden. For the *Job Application* module you will build, create a branch like `feature/job-application-crud`, do your coding, and then open a PR.
2. **Waiting for Person 1:** You (JobApplication Service) and the others need to wait for Person 1 (Yaren) to finish implementing the `IRepository` and `BinaryRepository` foundations in **Days 1-2** before you can do database/record (Storage) operations. Do not start backend tests before this is complete; focus on Figma designs during this waiting period.
3. **Commit History:** Do not leave work for the final day. Throughout the development process, you should push at least weekly regular commits (`feat: ...`, `fix: ...`, `test: ...`) for the tasks in your "Backlog". Grading will also be based on your commit history.
