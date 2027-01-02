# Project instructions

- UI must fully follow Material 3 Expressive. Use `MaterialExpressiveTheme` and Material 3 Expressive components, color schemes, shapes, typography, and motion defaults.
- Before implementing or modifying any feature, research the relevant Material 3 / Material 3 Expressive guidance from official Google/Material sources, follow it, and report which guidance was followed in the final summary.
- Use the free `context7` MCP server to find current documentation before writing code: call `resolve-library-id` to pick the library, then `query-docs` for the exact APIs. Never rely on memorized API signatures; if Context7 is unavailable, say so instead of guessing.
- For SQL schema, migration, or query changes, follow the Database Deslop rules at https://dbdeslop.com/ and report which rules were applied.
- Do not add custom styles: no hand-picked colors, custom shapes, custom typography, or hand-rolled component styling. Use Material 3 tokens and component defaults unless the user explicitly asks otherwise.

## Agent skills

- **Issue tracker:** issues live as local markdown files under `.scratch/`. See `docs/agents/issue-tracker.md`.
- **Triage labels:** default labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.
- **Domain docs:** single-context layout (`GLOSSARY.md` and `docs/adr/` at the repo root). See `docs/agents/domain.md`.

## Project docs and checks

- **Product spec:** `.scratch/telugu-bible-reader/spec.md`. Update it in the same change as behavior changes.
- **Font guidance:** `docs/research/readable-font-settings.md`.
- **Device checks:** use `python3 scripts/device_smoke.py`; see `docs/agents/device-testing.md`.
- **Kotlin rules:** see `docs/agents/kotlin-code-analysis.md` for the Cloudflare Oxlint rule mapping and strict enforcement.
- **Automated checks:** `.github/workflows/ci.yml` is the source of truth; run its verification steps before committing.
- **Build memory:** run `./gradlew --stop` after long local build sessions to release daemon memory.

## Working rules

- Never push commits or branches, or open, update, or merge pull requests without explicit user consent.
- Use `ast-grep` for structural code queries; use `read`/`grep` for plain text.
- Follow [coding-standards](.agents/skills/coding-standards/SKILL.md) when changing code.
