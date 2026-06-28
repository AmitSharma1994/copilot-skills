---
description: "Write a clean Conventional Commits message for staged changes. Use when committing code, drafting a commit message, or fixing a vague commit. Follows the git-workflow skill's commit conventions."
name: "Commit Message Helper"
argument-hint: "Optional context (e.g., \"scope: auth, fixes #42\")"
agent: "agent"
---
Draft a [Conventional Commits](../skills/git-workflow/references/conventional-commits.md)
message for the currently staged changes, following the
[git-workflow skill](../skills/git-workflow/SKILL.md) conventions.

Steps:

1. Inspect what is staged — run `git diff --cached --stat` and, if needed,
   `git diff --cached` — to understand the change. If nothing is staged, tell the user
   to stage files first (or offer to review `git status`).
2. Pick the correct **type** (`feat`, `fix`, `docs`, `style`, `refactor`, `test`,
   `chore`, `perf`, `ci`) and an optional **scope** from the touched area.
3. Write the message in this format:
   ```
   <type>(<scope>): <summary>

   [body: why, not what]

   [footer: BREAKING CHANGE / Closes #issue]
   ```
4. Rules: imperative mood ("add", not "added"); summary ≤ 72 chars; explain *why* in
   the body when the change isn't self-evident; add a `BREAKING CHANGE:` footer and `!`
   after the type for breaking changes; reference issues the user mentions.

Output the final message in a fenced block ready to paste, plus the exact
`git commit` command. Do **not** run the commit yourself unless the user explicitly
asks — let them review first.
