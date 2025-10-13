# Grocery List App

A JavaFX-based desktop application for managing grocery shopping lists. Organize your shopping needs into multiple lists and groups, track purchased items, and benefit from automatic data persistence.

**Java Project Location:** [`grocery-list-app/`](grocery-list-app/)

---

## Run in Eclipse Che

### Open Workspace

**[Open in Eclipse Che](https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2512)**

### Run the Application

In the Eclipse Che terminal:

```bash
cd grocery-list-app
mvn clean install -DskipTests
mvn -pl ui javafx:run
```

This will:
- Build the project (skipping tests for speed)
- Launch the JavaFX application

**Access the GUI:**
1. Look for the **Endpoints** section in your workspace
2. Click on the **`6080-desktop-ui`** endpoint
3. The JavaFX application will appear in the virtual desktop

### Run Tests

To run all tests with coverage reports:

```bash
cd grocery-list-app
mvn clean verify
```

This will:
- Execute all tests across all modules
- Generate coverage reports for each module

### View Coverage Reports

After running tests, HTML coverage reports are generated at:
- `grocery-list-app/core/target/site/jacoco/index.html`
- `grocery-list-app/persistence/target/site/jacoco/index.html`
- `grocery-list-app/ui/target/site/jacoco/index.html`

To view them in Eclipse Che:

```bash
cd grocery-list-app/core/target/site/jacoco
python3 -m http.server 8080
```

Then access the report via the workspace's **`8080-tcp`** endpoint. Repeat for other modules by changing the directory.

---

## Local Development

### Prerequisites

- **Java 21** (OpenJDK)
- **Maven 3.x**

### Technology Stack

- **Java 21** (OpenJDK)
- **Maven** (multi-module project)
- **JavaFX 21** (UI framework)
- **Jackson 2.15.2** (JSON serialization)
- **JUnit 5**, **Mockito** (testing)
- **Checkstyle**, **SpotBugs**, **PMD**, **JaCoCo** (code quality)

---

## Documentation

- **[User Stories](user-stories.md)** - Feature specifications tracked as GitHub issues
- **[Project Documentation](grocery-list-app/README.md)** - Architecture, design patterns, and detailed build instructions
- **[Release 2 Documentation](docs/release2/)** - Workflow, team practices, code quality, persistence, and AI tools usage

---


