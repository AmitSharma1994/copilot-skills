# copilot-skills

A curated collection of reusable **VS Code Copilot skills** — on-demand, slash-invocable workflows that package domain knowledge (Git, system design, …) for AI coding agents. The "source code" of this repo *is* the skill Markdown; there is no application to build or run.

## Repository layout

```
.github/skills/<skill-name>/
  SKILL.md                  # entry point: frontmatter + workflow body
  references/*.md           # detailed, linked-not-embedded reference docs
.github/prompts/*.prompt.md       # single-task generators (/<name> slash commands)
.github/instructions/*.instructions.md  # auto-attached rules (applyTo glob)
```

Three customization types live here, all following **link-don't-embed** (depth lives in a skill's `references/`; prompts and instructions point to it rather than duplicating):

- **Skills** — multi-step, on-demand workflows. Existing: [git-workflow](.github/skills/git-workflow/SKILL.md), [system-design](.github/skills/system-design/SKILL.md), [kafka-messaging](.github/skills/kafka-messaging/SKILL.md), [redis-caching](.github/skills/redis-caching/SKILL.md).
- **Prompts** — single-task generators invoked via `/<name>`. Existing: [scaffold-kafka-producer](.github/prompts/scaffold-kafka-producer.prompt.md), [scaffold-kafka-consumer](.github/prompts/scaffold-kafka-consumer.prompt.md), [scaffold-cache](.github/prompts/scaffold-cache.prompt.md), [commit-message](.github/prompts/commit-message.prompt.md).
- **Instructions** — rules auto-attached when an edited file matches the `applyTo` glob. Existing: [kafka-producer](.github/instructions/kafka-producer.instructions.md) (`**/*Producer.java`), [kafka-consumer](.github/instructions/kafka-consumer.instructions.md) (`**/*Consumer.java`), [redis-caching](.github/instructions/redis-caching.instructions.md) (`**/*Cache*.java`).

## Authoring a skill (the core task here)

A skill is a folder under `.github/skills/` containing a `SKILL.md`. Follow the conventions already established in the two existing skills:

- **Frontmatter** (`---` YAML block) with these fields:
  - `name` — must match the folder name exactly (mismatch fails silently).
  - `description` — the discovery surface. Write `Use when asked to: …` followed by a `Triggers: "...", "..."` keyword list. If the agent can't match a trigger phrase, the skill is never loaded.
  - `argument-hint` — one concrete example of the expected argument.
  - `user-invocable: true` — exposes it as a `/<name>` slash command.
- **Body**: a `# Title`, a `## When to Use` list, a numbered `## Procedures`/`## Workflow` (each step links to its reference doc), and a closing `## Reference Files` link list.
- **References**: put depth in `references/*.md` and link with **relative** Markdown paths (`./references/foo.md`). Keep `SKILL.md` a concise playbook, not a wall of detail — link, don't embed.

When adding a skill, mirror the structure of [git-workflow/SKILL.md](.github/skills/git-workflow/SKILL.md) (simple procedural) or [system-design/SKILL.md](.github/skills/system-design/SKILL.md) (multi-stage workflow with a Mermaid flow and checklist).

## Authoring prompts and instructions

- **Prompt** (`.github/prompts/<name>.prompt.md`): frontmatter `description`, `name`, `argument-hint`, `agent`. Body is one focused task that **links to a skill's references** instead of restating procedure. Mirror [scaffold-kafka-consumer.prompt.md](.github/prompts/scaffold-kafka-consumer.prompt.md).
- **Instruction** (`.github/instructions/<name>.instructions.md`): frontmatter `description` (keyword-rich, on-demand discovery) + `applyTo` glob (auto-attach on matching files — use specific globs, never `"**"`). Keep it a short rule list linking to the owning skill. Mirror [kafka-consumer.instructions.md](.github/instructions/kafka-consumer.instructions.md).

## Conventions

- Markdown-only content; no code to compile, no tests to run, no dependencies to install. The `.venv/` in `.gitignore` is incidental — there is no Python code.
- Keep examples copy-pasteable and language-appropriate (fenced code blocks with a language tag).
- Use Mermaid (` ```mermaid `) for diagrams, GitHub-flavored tables for decision matrices.
- Validate after editing: `name` matches folder, frontmatter YAML is well-formed, and every `./references/*.md` link resolves to a real file.
