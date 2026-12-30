# 03 - On-device local storage

Status: resolved
Blocked by: 01

Spec: `.scratch/telugu-bible-reader/spec.md`

## Scope

- Implement the local storage interface from ticket 01 using on-device Android storage with no accounts, sync, or network.
- Persist **Highlights** as stable Book/Chapter/Verse references and persist the last reading position including Book, Chapter, and Verse anchor.
- Add pure unit tests for the storage encoding and decoding: round trip for **Highlights** and reading position, empty storage, and missing or corrupt values falling back safely.

## Acceptance

- The production storage implements the ticket 01 interface.
- Encoding/decoding unit tests pass.
- Reading position and **Highlights** survive an app restart.
- Build and tests pass.

## Notes

- Follow TDD, `coding-standards`, and `cyclomatic-complexity`.
- Keep Android framework wiring thin; put testable logic in pure code.

## Comments

Resolved on integration branch `feat/manna-telugu-bible` (`1f6fc0b`, merged `8a0616d`, review fixes `21a58e8`). Codec tests pass; final build and unit tests passed.
