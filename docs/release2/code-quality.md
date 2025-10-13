# Code Quality

## Overview

We enforce code quality through a combination of automated testing, static analysis, and code style checking. All tools are configured as Maven plugins in the parent POM and run automatically during the build.

## Testing

### Testing Frameworks

- JUnit 5 - Unit testing
- Mockito - Mocking dependencies

### Testing Strategy

We aim for ~80% coverage, not 100%. The focus is on testing critical business logic.

**Service Layer:**
- Every public service method must have unit tests
- Test business logic in isolation
- Mock all dependencies

**Model Layer:**
- Test complex validation logic
- Skip trivial getters/setters
- Focus on business rules

**Persistence Layer:**
- Test JSON serialization/deserialization
- Verify data survives save/load cycle  
- One test per repository class

**UI Layer:**
- No TestFX tests written for this assignment
- UI testing proved too brittle during rapid iteration in early development
- Plan to add TestFX tests in assignment 3 when the UI stabilizes
- For now, UI is covered by manual testing

## Code Coverage (JaCoCo)

JaCoCo measures test coverage and generates HTML reports showing which lines/branches are covered by tests.

**Configuration**: Configured in parent POM, runs during `test` and `verify` phases.

**Exclusions**: The UI module excludes certain classes from coverage requirements because they required testFX and was inconvenient/brittle in our quick-iteration cycle compared to manual testing. 

**Target**: ~80% overall coverage. Not 100% because some code (trivial getters, UI glue, error paths) doesn't justify the test maintenance cost.

**Reports**: HTML coverage reports generated in `target/site/jacoco/index.html` for each module after running `mvn verify`.

## Static Analysis

### Checkstyle

Enforces Google Java Style guide for consistent code formatting.

**Configuration**: `checkstyle.xml` in repository root. Runs during `validate` phase, fails build on violations.



### SpotBugs

Static bug detection tool that finds common coding mistakes and potential bugs.

**Configuration**: Runs with `Max` effort and `Low` threshold during `verify` phase. Fails build on any bugs found.


### PMD

Source code analyzer that finds code quality issues and enforces best practices.

**Configuration**: Runs during `verify` phase with `failOnViolation=true`. Uses default PMD ruleset.


## Build Integration

All quality checks are integrated into the Maven lifecycle:

**validate phase**: Checkstyle runs first (fast feedback on style issues)

**test phase**: JUnit tests run, JaCoCo collects coverage data

**verify phase**: SpotBugs, PMD, and JaCoCo enforcement run

This means running `mvn verify` executes all quality checks in sequence. The build fails if any tool reports violations.


