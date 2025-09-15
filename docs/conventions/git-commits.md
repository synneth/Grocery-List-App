# Team Standard — Commits (Conventional Commits 1.0.0)

## Format

**Header** (single line):

```
<type>(<scope>)!: <short imperative summary>
```

Then:

1. **Blank line**
2. **Body** — explain *what* and *why*, not *how* (include rationale, trade-offs, and relevant links).
3. **Blank line**
4. **Footers** — one per line, e.g.:
   - `Fixes #123`
   - `Refs #123`
   - `BREAKING CHANGE: <impact>`
   - `Co-authored-by: Name <email>`

> **Note:** A breaking change MAY be signaled by adding `!` to the header after the type/scope and/or by including a `BREAKING CHANGE:` footer.

## Types

Only **feat** and **fix** have formal SemVer meaning.

| Type     | Meaning                                 | SemVer impact |
|----------|------------------------------------------|---------------|
| `feat`   | New user-visible feature                 | **MINOR**     |
| `fix`    | Bug fix                                  | **PATCH**     |
| `docs`   | Documentation only                       | —             |
| `style`  | Formatting, no behavior change           | —             |
| `refactor` | Code change without behavior change    | —             |
| `perf`   | Performance improvement                  | —             |
| `test`   | Add/modify tests only                    | —             |
| `build`  | Build system, dependencies               | —             |
| `ci`     | CI configuration/scripts                 | —             |
| `chore`  | Maintenance tasks                        | —             |
| `revert` | Revert a prior commit                    | —             |

## Rules

- Prefer **one logical change per commit**.
- Use a **precise scope** (e.g., `api`, `parser`, `ui`, `storage`, `build`).
- Use **`Fixes #<issue>`** to auto-close on merge; use **`Refs #<issue>`** for non-closing references.
- For breaking changes add **`!`** after the header type/scope **and/or** a **`BREAKING CHANGE:`** footer (include the impact and migration notes).
- Add co-authors via **`Co-authored-by: Name <email>`** footers when pair/mob programming.

## Examples

```
feat(api): add PUT /items/{id}
Fixes #123
```

```
fix(parser): handle empty quantity tokens
Refs #231
```

```
feat(model)!: rename Item.price to unitPrice

BREAKING CHANGE: JSON field renamed; clients must update
```

---

**Reference / Attribution**  
This document is an **AI-generated summary** of the official Conventional Commits **v1.0.0** standard. See the source: https://www.conventionalcommits.org/en/v1.0.0/
