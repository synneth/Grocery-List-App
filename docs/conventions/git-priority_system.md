# Team Standard — Priority (GitHub Projects “Priority” Field)

This document defines how we use **Priority** across Issues, Pull Requests, and the **GitHub Project** board to drive clear planning and execution.

---

## Canonical Source of Priority

- The **single-select `Priority` field on the GitHub Project** is the **source of truth**.
- We additionally mirror the selection with a repository **label** for search/filters:  
  `priority:Critical`, `priority:High`, `priority:Medium`, `priority:Low`, `priority:Optional`.
- Every tracked item must have **exactly one** priority value.

> Rationale: Single-select fields enable consistent grouping, filtering, and reporting on the Project board; mirroring with labels makes repository-level queries trivial while keeping the Project field canonical.

> If we later automate mirroring, the automation should always write the label from the Project field (never the reverse).
---

## Priority Levels and Operational Definitions

| Priority | Definition (When to use) | Typical SLA / Handling |
|---|---|---|
| **Critical** | The application **does not run** or a **core workflow is broken**. No reasonable workaround. | Triage immediately. Hotfix or block all other work. |
| **High** | App runs but **usage is significantly impeded** (major feature degraded). Workaround is painful or risky. | Schedule for the **next iteration** or work-in-progress interruption if user impact is high. |
| **Medium** | **Noticeable UX degradation** or limited scope defects; core workflows remain intact. | Prioritize within backlog; pull when capacity allows or when touching nearby code. |
| **Low** | **Minor / cosmetic** issues; does **not** block critical usage. | Opportunistic fixes; bundle with related changes. |
| **Optional** | **Nice-to-have** improvements or explorations; **not required** for delivery. | Candidate for closure if stale; implement only with spare capacity. |

> **Note on Severity vs. Priority.** Severity (how bad the defect is technically) can differ from Priority (when we choose to do it). We do **not** maintain a separate Severity scale; use the Priority definition above for planning.

---

## Usage Rules

- **Assign a Priority** when the issue/PR is created (or when the draft issue is promoted).  
- **Exactly one** priority per item.  
- **Re-evaluate** during triage and iteration planning; adjust if conditions change.  
- **Document justification** briefly in the issue body if the choice is not obvious (e.g., “Blocks checkout on iOS”).

---

## Examples

### Example A — Critical bug
**Issue**: *“Checkout fails on submit with 500 error”*  
**Why Critical**: Blocks revenue; no workaround; affects all users.  
**Project**: `Priority = Critical`  
**Labels**: `type:bug`, `priority:Critical`, `area:api`  
**Next step**: Immediate hotfix; assign on-call.

### Example B — High priority feature
**Issue**: *“Add inline quantity editor in list view”*  
**Why High**: Removes multiple clicks in a key flow; requested by instructors for demo.  
**Project**: `Priority = High`  
**Labels**: `type:feat`, `priority:High`, `area:ui`  
**Next step**: Commit to next iteration; include keyboard accessibility acceptance tests.

### Example C — Medium priority bug
**Issue**: *“Parser logs warning on empty quantity token”*  
**Why Medium**: Degraded UX (noise in logs), but import completes with default value.  
**Project**: `Priority = Medium`  
**Labels**: `type:bug`, `priority:Medium`, `area:parser`  
**Next step**: Fix when touching parser or in maintenance sprint.

### Example D — Low priority cosmetic
**Issue**: *“Menu text overlaps at 110% zoom”*  
**Why Low**: Cosmetic, easy workaround (zoom 100%), no data loss.  
**Project**: `Priority = Low`  
**Labels**: `type:bug`, `priority:Low`, `area:ui`  
**Next step**: Bundle with related layout work.

### Example E — Optional enhancement
**Issue**: *“Dark mode toggle animation polish”*  
**Why Optional**: Nice to have; does not affect core functionality or grading.  
**Project**: `Priority = Optional`  
**Labels**: `type:feat`, `priority:Optional`, `area:ui`  
**Next step**: Pick up if spare capacity; close if stale for > 60 days.

---

## Review & Housekeeping

- **During triage**: sanity-check `Priority` vs. impact and urgency.  
- **During planning**: ensure Critical/High items are scheduled before Medium/Low.  
- **Stale policy**: Optional/Low without activity for **60 days** should be closed or explicitly re-justified.

---

## Reference / Attribution

This is an **AI-generated summary** of official GitHub documentation about Projects fields, single-select fields, and best practices. See:  
- GitHub Docs — *About single-select fields*.  
- GitHub Docs — *Understanding fields* (Projects).  
- GitHub Docs — *Best practices for Projects*.  
- GitHub Docs — *Managing labels*.  
