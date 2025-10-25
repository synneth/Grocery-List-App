# Grocery List App

A JavaFX-based desktop application for managing grocery shopping lists. Organize your shopping needs into multiple lists and groups, track purchased items, and benefit from automatic data persistence.

**Java Project Location:** [`grocery-list-app/`](grocery-list-app/)

---

## Run in Eclipse Che

### Open Workspace

**[Open in Eclipse Che](https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2512)**

### Run the Application

The application uses a REST client-server architecture. You need to start both the server and client in separate terminals.

**Terminal 1 - Start the REST Server:**

```bash
cd grocery-list-app
mvn clean install
mvn -pl rest-server spring-boot:run
```

This will:
- Build all modules
- Start the Spring Boot REST server on `http://localhost:8080`

**Terminal 2 - Start the JavaFX Client:**

```bash
cd grocery-list-app
mvn -pl ui-client javafx:run
```

This will:
- Launch the JavaFX client application
- Connect to the REST server at `http://localhost:8080`

**Access the GUI:**
1. Look for the **Endpoints** section in your workspace
2. Click on the **`6080-desktop-ui`** endpoint
3. The JavaFX application will appear in the virtual desktop

**Note:** The server must be running before starting the client.

**Stopping the Application:**

If you need to restart and the server doesn't stop correctly:

```bash
pkill -9 java
```

This will terminate all Java processes, allowing you to start fresh.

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
- `grocery-list-app/rest-server/target/site/jacoco/index.html`
- `grocery-list-app/ui-client/target/site/jacoco/index.html`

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
- **Spring Boot 3.x** (REST API server)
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


