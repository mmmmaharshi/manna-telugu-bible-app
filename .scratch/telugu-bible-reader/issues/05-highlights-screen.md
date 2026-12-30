# 05 - Highlights screen

Status: resolved
Blocked by: 04

Spec: `.scratch/telugu-bible-reader/spec.md`

## Scope

- Complete the **Highlights screen** using the ticket 01 controller and ticket 04 app shell.
- Open it from the **Reader** top-bar action and return to the **Reader** preserving its state.
- List every **Highlight** in canonical Bible order, each row showing the Telugu reference (Book name, Chapter, Verse) and Telugu **Verse** text.
- Tapping a row opens the **Reader** at that Chapter and scrolls to the Verse.
- Provide a remove action on each row; removing updates **Reader** and the list immediately.
- Show an empty state when there are no **Highlights**.
- Material 3 Expressive components and tokens only; accessible labels and touch targets.

## Acceptance

- The app builds and all unit tests pass.
- Manual device or emulator check confirms ordered list, empty state, tap-to-jump, remove action, return to Reader, and highlight sync between screens.

## Notes

- Follow TDD for any new testable logic, plus `coding-standards` and `cyclomatic-complexity`.

## Comments

Resolved on integration branch `feat/manna-telugu-bible` (`8a4e3e5`, review fixes `21a58e8`). Review fixed a Highlights list key crash; manual device checks confirmed list, tap-to-jump, remove, empty state, and Back.
