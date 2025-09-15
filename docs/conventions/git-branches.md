# Team Standard — Branches (GitHub Flow)

This document defines how we create, name, and merge branches under **GitHub Flow**.

---

## Overview (GitHub Flow)

- Create a **short‑lived branch per issue or tightly scoped change**.
- Branch **from the default branch** (usually `main`).
- **Open a PR early** (use a *draft PR* while work is ongoing).
- **Keep the branch up to date** with `main` (rebase or merge as appropriate).
- **Merge fast** once reviewed and checks pass; then **delete the branch**.

> GitHub Flow favors small, continuous changes and frequent integration via pull requests.

---

## Naming Convention

**Pattern**
```
<type>/<issue-number>-<kebab-summary>
```

- `<type>` ∈ `{feat, fix, docs, chore, refactor, perf, build, ci}`.
- `<issue-number>` is the GitHub issue ID (omit only if no issue exists).
- `<kebab-summary>` is a terse, lower‑case, hyphen‑separated description.

**Examples**
- `feat/123-quantity-editor`
- `fix/231-empty-token-crash`
- `chore/310-ci-cache`

**Rules**
- Lowercase only; **hyphens** as separators; avoid spaces and punctuation.
- Keep names **short and specific** to the single change/issue.
- Prefer **one logical change per branch**.

---

## Working on the Branch

- Keep commits small and meaningful; prefer **squash merge** to keep `main` linear.
- Keep the branch current with `main`:
  ```bash
  # rebase (preferred for clean history)
  git fetch origin
  git rebase origin/main
  # OR merge (if required by policy)
  git merge origin/main
  ```

---

## Pull Requests

- Open a **draft PR** as soon as the branch is pushed; convert to **ready for review** when stable.
- In the PR body, reference the related issue with closing keywords so the issue **auto‑closes on merge**:
  ```text
  Fixes #<issue-number>
  Closes #<issue-number>
  Resolves #<issue-number>
  ```
- Require green CI and at least one review before merging (per repo policy).

> Note: Closing keywords work when the PR is merged into the default branch.

---

## Merge & Delete

- **Squash merge** (recommended) or merge commit per repository settings.
- After merge, **delete the branch** on GitHub; also prune locally:
  ```bash
  git branch -d <type>/<issue-number>-<kebab-summary>
  git push origin --delete <type>/<issue-number>-<kebab-summary>
  git fetch -p
  ```

---

## End‑to‑End Example

**Given** issue **#123** “Add inline quantity editor”

1. Create branch
   ```bash
   git switch main && git pull --ff-only
   git switch -c feat/123-quantity-editor
   ```
2. Commit work
   ```bash
   git add .
   git commit -m "feat(ui): inline quantity editor

Refs #123"
   git push -u origin feat/123-quantity-editor
   ```
3. Open PR with body
   ```text
   [feat] ui: inline quantity editor

   - Single‑click converts cell to input
   - Enter saves; Esc cancels
   - ARIA roles preserved; tests added

   Fixes #123
   ```
4. Keep branch current, address review, then **Squash and merge**.
5. Delete branch (remote + local) after merge.

---

## Anti‑Patterns

- Long‑running “catch‑all” branches.  
- Mixing unrelated changes in a single branch.  
- Omitting the issue number (when one exists).  
- Relying on “Fixes #123” in commit messages only (use the **PR body**).

---

## Reference / Attribution

This document is an **AI‑generated summary** of the official **GitHub Flow** documentation and related GitHub Docs pages:

- GitHub Docs — *Understanding the GitHub flow*: https://docs.github.com/en/get-started/using-github/github-flow
- GitHub Docs — *Linking a pull request to an issue*: https://docs.github.com/en/issues/tracking-your-work-with-issues/linking-a-pull-request-to-an-issue
- GitHub Docs — *Using keywords in issues and pull requests*: https://docs.github.com/en/issues/tracking-your-work-with-issues/using-keywords-in-issues-and-pull-requests
