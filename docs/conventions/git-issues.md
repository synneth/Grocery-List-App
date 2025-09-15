# Team Standard — Issues (GitHub Issues)

> **Status / Disclaimer:** GitHub **Discussions are not enabled** in this repository yet. Use **Issues** for actionable, scoped work. When Discussions are enabled later, use them for open-ended ideation/Q&A and **convert to an Issue** when there is a clear, actionable next step.

---

## When to Open an Issue

Open an issue for any **discrete unit of work**:
- **Bug** — a defect with steps to reproduce.
- **Feature** — user-visible enhancement.
- **Task/Chore** — internal maintenance, refactor, dependency updates.
- **Question-to-Action** — a question expected to lead to a concrete change.

> Prefer Discussions (once enabled) for exploratory Q&A; convert to an Issue when acceptance criteria exist.

---

## Title Convention

**Syntax**

```
[<type>] <area>: <imperative summary>
```

- `<type>` ∈ `{bug, feat, chore, docs, refactor, perf}` (extend sparingly).
- `<area>` is a precise scope: `parser`, `ui`, `api`, `infra`, `build`, …
- Summary is **imperative**, ≤ 80 chars, no trailing period.

**Examples**
- `[bug] parser: crash on empty token`
- `[feat] ui: inline quantity editor`
- `[chore] build: bump jackson to 2.18.x`

---

## Body Structure

Include the following sections (concise and factual):

**Context** — what is requested and why (user story, rationale, links).  
**Definition of Done / Acceptance Criteria** — observable behavior or state; tests/verification; docs updated if needed.  
**For Bugs** — steps to reproduce; expected vs. actual; environment (OS, commit, runtime); minimal repro if possible.  
**Constraints / Risks / Links** — performance, security, migrations, feature flags; related issues/PRs.

---

## Metadata (labels, owner, project)

- **Type/Area labels:** `type:bug|feat|chore|docs|refactor|perf`, and `area:<scope>`.
- **Priority**: use the **Project field `Priority`** with values `Critical | High | Medium | Low | Optional` (see *Team Standard — Priority*). Mirror with labels `priority:Critical`…`priority:Optional` **exactly one** per item.
- **Assignee:** exactly one responsible owner.
- **Milestone/Project:** set when relevant to release/sprint or for inclusion on the project board.

**Examples**
- Bug: `type:bug`, `area:parser`, `priority:Critical` (Project `Priority = Critical`)
- Feature: `type:feat`, `area:ui`, `priority:High` (Project `Priority = High`)

---

## Linkage (Issues ⇄ PRs ⇄ Commits)

- In the **PR description**, use closing keywords to auto-close on merge:  
  `Fixes #123`, `Closes #123`, or `Resolves #123`.
- Use `Refs #123` for non-closing references (design docs, related work).
- Keep **one logical change per PR**; squash-merge retains closing keywords.

**End-to-end example**

```
Title: [bug] parser: crash on empty token
Labels: type:bug, area:parser, priority:Critical
Project: Priority = Critical

Context
Importing CSV with empty quantity token causes NPE in QuantityParser.

Definition of Done
- [ ] Gracefully handle empty/whitespace/null quantity tokens.
- [ ] Unit tests cover empty and whitespace inputs.

Bugs
Repro: 1) Import items.csv (row 7 has empty quantity). 2) App crashes.
Expected vs. actual: Expected skip or default=0; actual NPE in parse().
Environment: macOS 15, Java 21, commit abc1234.

Constraints / Links
Consider backward compatibility with exports. Refs #231.

PR
Fixes #321
```

---

## Review & Triage

- Assign `Priority` on creation; adjust during triage/planning.  
- Critical/High items preempt Medium/Low unless explicitly deferred.  
- Optional/Low items older than **60 days** without activity should be closed or re-justified.

---

## Reference / Attribution

This document is an **AI-generated summary** of official GitHub documentation and conventional workflows:
- GitHub Docs — *About issues* and *Using issues*.
- GitHub Docs — *Linking a pull request to an issue* and *Using keywords in issues and pull requests*.
- GitHub Docs — *About Projects* and *Understanding fields (single-select)*.
- GitHub Docs — *Managing labels*.
