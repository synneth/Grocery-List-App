
## Workflow

This document describes the typical flow of work in the project, from creating a task to merging it into the main branch.

# 1. Create an issue
Every piece of work starts with an issue. Each issue must contain:
- A title and description according to the issue standard specified in [Issue standard](../conventions/git-issues.md).
- Appropriate labels and milestone assignments.

# 2. Create a new branch
A developer creates a new branch from main, connected to the issue. Branches are named according to the to the branch standard specified in [Branch standard](../conventions/git-branches.md).

# 3. Development and commit
Development happens on the feature branch. Work is commited regularly with clear commmit messages according to the commit standard specified in [Commit standard](../conventions/git-commits.md).
When pair programming, commits include Co-authored-by: footers.

# 4. Before pushing
Before pushing, the developers ensure that:
- All tests run successfully with mvn test.
- Code quality checks report no violations.

# 5. Push and open a pull request
The branch is pushed to the repository. 
A Pull Request (PR) is created and linked to the Issue with a closing keyword (e.g. Closes #52).
The PR description explains the changes, references relevant Issues, and notes any special considerations.

# 6. Review prosess
At least one other team member reviews the PR, and feedback is addressed before merging.
Before merging into main, all automated build and test jobs must complete successfully without errors.

# 7. Merge to main
Once approved, the branch is merged into main. The linked issue is automatically closed.

# 8. Release preparations
For each milestone (e.g., Release 2), issues and PRs must be completed and linked.
Documentation is updated in /docs/releaseX before tagging the release.