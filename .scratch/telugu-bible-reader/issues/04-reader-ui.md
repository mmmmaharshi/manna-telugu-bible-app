# 04 - Manna app shell and Reader UI

Status: resolved
Blocked by: 01, 02, 03

Spec: `.scratch/telugu-bible-reader/spec.md`

## Scope

- Replace the demo screen with the Manna app wired to the app state controller, production Bible text source, and production local storage.
- Update the manifest: launcher label `Manna - Telugu Offline Bible`, no `INTERNET` permission.
- Follow Material 3 Expressive strictly: `MaterialExpressiveTheme`, Material 3 components, tokens, shapes, typography, and motion defaults only; no custom styles.
- Build the **Reader**:
  - loading state while the bundled Bible loads; clear error state with retry
  - top bar with Telugu **Book** name and Chapter number; action to open the **Highlights screen**
  - **Book** and **Chapter** picker with the 66 Telugu **Book** names in order and that **Book**'s **Chapters**
  - previous and next **Chapter** actions, disabled at Genesis 1 and Revelation 22
  - scrollable Chapter with numbered Telugu **Verses**
  - long-press a **Verse** toggles a single-style **Highlight** using a Material 3 token
  - restore and save the last reading position, including scroll Verse anchor, across app restarts and configuration changes
  - accessibility semantics and content descriptions for controls and highlighted state; Material minimum touch targets
- Keep the **Highlights screen** wiring minimal if needed for navigation; full **Highlights screen** behavior is ticket 05.

## Acceptance

- The app builds and existing unit tests pass.
- Manual device or emulator check confirms reading, picker navigation, previous/next boundaries, long-press highlighting, restart resume, and no network permission.
- App UI follows `AGENTS.md` Material 3 Expressive rules.

## Notes

- Follow TDD for any new testable logic, plus `coding-standards` and `cyclomatic-complexity`.
- Use English labels for controls and Telugu for **Book** names, **Verses**, and references.

## Comments

Resolved on integration branch `feat/manna-telugu-bible` (`fab290f`, review fixes `21a58e8`). Manual device checks on Pixel 9a (Android 17) covered highlighting, restart persistence, scroll restore, picker, Chapter boundaries, light/dark screens, and Highlights flows; spoken TalkBack output was not checked.
