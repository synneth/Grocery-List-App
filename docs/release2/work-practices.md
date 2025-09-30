# Work Practices

## Task Management
- **Issues are the starting point for all work.**
Every coding task, bug fix, documentation update, or technical improvement must be created as an Issue in GitHub
- Issues follow the team´s standard for **title. description and labels.**
- Once work begins, it is always linked to a **dedicated branch** named after the Issue. 

## Branches
- Each task (Issue) has its own branch
- Branches are linked to Issues through Pull Requests (PRs) using closing keywords (`Fixes #42`, `Closes #42`, etc.).  
- See the [branch naming conventions](../conventions/git-branches.md) for detailed rules.

## Milestones
- **Milestones** in GitHub are used to group tasks related to a specific delivery or release.  
- All Issues that belong to a delivery must be linked to the correct Milestone (e.g., `Release 2`).  

## Pair Programming
- The team works using **pair programming whenever possible**, but not for every task. 
- When pairing, two developers collaborate on the same task with the following roles:  
  - **Driver** — writes the code.  
  - **Navigator** — reviews the approach, asks questions, and ensures code quality. 
- Roles are switched regularly to ensure shared understanding.  
- Commits must document collaboration using the *Co-authored-by* footer:  

```text
Commit message in imperative form
Co-authored-by: Name <email>
Co-authored-by: Name <email>