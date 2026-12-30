# 01 - App state controller and interfaces

Status: resolved
Blocked by: none

Spec: `.scratch/telugu-bible-reader/spec.md`

## Scope

Build the pure-Kotlin core for Manna with TDD.

- Define the domain data types for **Book**, **Chapter**, **Verse**, **Highlight**, reading position, and screen state, using the vocabulary in `GLOSSARY.md`.
- Define the Bible text source interface (ordered **Books**, **Chapters** per **Book**, **Verses** per **Chapter**, lookup and counts) and the local storage interface (load/save **Highlights** and last reading position).
- Define the single app state controller that owns Reader and **Highlights screen** state and exposes immutable state plus actions:
  - start and load Bible data; loading, loaded, and error states with retry
  - first launch opens Genesis 1; later launches restore the saved Book, Chapter, and Verse anchor
  - open/close Book and Chapter picker; select **Book** and **Chapter**; previous/next **Chapter** with boundary disabling at Genesis 1 and Revelation 22
  - long-press toggles a whole-Verse **Highlight**
  - open/close **Highlights screen**; list **Highlights** in canonical Bible order with references and text
  - remove a **Highlight** from either screen
  - jump from a listed **Highlight** to its Chapter and Verse anchor; returning from the **Highlights screen** otherwise keeps Reader state
  - persist **Highlights** and reading position through the storage interface
- Add JVM unit test setup to the Gradle project and cover the controller through its public actions using in-memory fakes for both interfaces.
- Keep Compose and Android UI out of this ticket.

## Acceptance

- Unit tests cover every behavior listed in the spec's Testing Decisions for the controller.
- Tests assert observable state only, not private helpers.
- The project builds and the unit tests pass.

## Notes

- Follow TDD, `coding-standards`, and `cyclomatic-complexity`.
- Do not add the Compose UI, bundled dataset, or production storage in this ticket.

## Comments

Resolved on integration branch `feat/manna-telugu-bible` (initial merge `c7ff7d3`, review fixes `21a58e8`). Final `./gradlew assembleDebug testDebugUnitTest` passed with 26 tests.
