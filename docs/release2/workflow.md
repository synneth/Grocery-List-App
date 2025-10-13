# Workflow

## Trunk-Based Development

We use trunk-based development with a single main branch and short-lived feature branches.

**Branch naming**: `<type>/<issue-number>-<short-description>`
- Example: `fix/53-panel-bug`

**Process**:
1. Pick issue from project board
2. Create feature branch from main
3. Implement with atomic commits
4. Merge to main when complete
5. Close issue with `Closes #42` reference

All work eventually merges to `main`. 

## Issue-Driven Development

All work is tracked through GitHub issues. Every task, bug, or feature must be linked to a user story issue.

### User Story Issues

User stories are the foundation of our workflow. Each story includes acceptance criteria with checkboxes that get marked as features are implemented.

![User Story Issue](../images/user-story-issue.png)

**Format (enforced with YAML template)**:
- Title: `[User Story]: <description>`
- User story: "As a [user type], I want [goal] so that [benefit]"
- Acceptance criteria: Checkboxes that track implementation progress
- Additional context and notes


### Linking Work to User Stories

All bugs, feature requests, and tasks must reference their related user story issues. 

![Issue Linked to User Story](../images/issue-linked-to-user-story.png)

When creating a bug report or task, the issue form includes a "Related User Story" field where you reference the story number (e.g., `#57`, `#78`). This is enforced by the issue YAML templates

## GitHub Issue Forms

We use YAML-based issue forms to ensure consistent issue format and required fields.

![Issue Form Example](../images/issue-forms-bug.png)

**Location**: `.github/ISSUE_TEMPLATE/`

**Templates**:
- `user-story.yml` - User stories with acceptance criteria
- `bug-report.yml` - Bug reports with reproduction steps and user story links
- `feature-request.yml` - Feature requests
- `refactor.yml` - Refactoring tasks
- `documentation.yml` - Documentation tasks

Each template defines required fields, labels, and structure. 

## Project Boards

We use two GitHub project boards to manage work:

### Kanban Board

![Kanban Board](../images/kanban-board.png)

Standard workflow columns:
- **Backlog** - Issues not yet started
- **In Progress** - Currently being worked on
- **Review** - Awaiting review/testing
- **Done** - Completed and merged

Issues move through columns as work progresses. The board provides a visual overview of project status.

### Work Delegation Board

![Work Delegation Board](../images/work-delegation-board.png)

Tracks who is working on what. Each team member has a column showing their assigned issues. This prevents duplicate work and makes it clear who owns each task.

## Atomic & Conventional Commits

We follow atomic commit principles with conventional commit format.

**Atomic commits**: Each commit is self-contained, functional, and represents one logical change. A commit should compile and pass tests.


**Issue references**: Use `Refs #42` in commit body to link commits to issues. Use `Closes #42` when merging the final commit that completes the issue.

**Co-authors**: When pair programming or reviewing, add co-author trailers to give credit.

## Code Quality: Google Java Style

We enforce Google Java Style using Checkstyle in the Maven build.

Checkstyle runs automatically during `mvn verify` and fails the build if violations are found. This ensures consistent code style across the entire team.

**Configuration**: `checkstyle.xml` in the repository root defines the ruleset (Google Java Style with project-specific tweaks).

