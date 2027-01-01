# Project instructions

- UI must fully follow Material 3 Expressive. Use `MaterialExpressiveTheme` and Material 3 Expressive components, color schemes, shapes, typography, and motion defaults.
- Before implementing or modifying any feature, research the relevant Material 3 / Material 3 Expressive guidance from official Google/Material sources, follow it, and report which guidance was followed in the final summary.
- Use the `google-developer-knowledge` MCP server (`search_documents`, `get_documents`, `answer_query`) with the [retrieving-developer-knowledge](.agents/skills/retrieving-developer-knowledge/SKILL.md) skill to find the latest official Google documentation before writing Google or Android code. If MCP tools are unavailable, follow that skill's REST API fallback instead of relying on memory.
- For SQL schema, migration, or query changes, follow the Database Deslop rules at https://dbdeslop.com/ and report which rules were applied.
- Do not add custom styles: no hand-picked colors, custom shapes, custom typography, or hand-rolled component styling. Use Material 3 tokens and component defaults unless the user explicitly asks otherwise.

## Agent skills

- **Issue tracker:** issues live as local markdown files under `.scratch/`. See `docs/agents/issue-tracker.md`.
- **Triage labels:** default labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.
- **Domain docs:** single-context layout (`GLOSSARY.md` and `docs/adr/` at the repo root). See `docs/agents/domain.md`.

## Working rules

- Never push commits or branches, or open, update, or merge pull requests without explicit user consent.
- Use `ast-grep` for syntax and structure searches; use text search only when the user asks for plain text.
- Follow [coding-standards](.agents/skills/coding-standards/SKILL.md) on every code change.
- Before every commit, run a coding-standards audit against `.agents/skills/coding-standards/SKILL.md` and fix any findings.
- Use the `cyclomatic-complexity` skill on every code change.
- Apply the `plain-language` skill to every reply.
