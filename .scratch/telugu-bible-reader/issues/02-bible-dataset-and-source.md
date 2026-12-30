# 02 - Bundled Telugu Bible dataset and production source

Status: resolved
Blocked by: 01

Spec: `.scratch/telugu-bible-reader/spec.md`

## Scope

- Obtain the Telugu dataset from `godlytalias/Bible-Database` (`Telugu/bible.json` for **Verses** and `Telugu/books.h` for the 66 Telugu **Book** names).
- Add a reproducible preprocessing step that converts the upstream data into a compact offline asset bundled in the app. Do not parse the upstream 11.7 MB JSON synchronously on the main thread at runtime.
- Implement the production Bible text source from ticket 01 over the bundled asset: ordered 66 **Books**, **Chapters** per **Book**, **Verses** per **Chapter**, 1-based displayed Chapter and Verse numbers, and normalized display whitespace in **Book** names. Verse text stays as supplied.
- Add a bundled-asset integrity test covering 66 **Books**, 1,189 **Chapters**, 31,102 **Verses**, Telugu **Book** names, and known references including Genesis 1:1 and John 3:16.
- Record the dataset attribution and GPLv3 note in the project README.

## Acceptance

- The production source implements the ticket 01 interface and returns the full Telugu Bible offline.
- The asset integrity test passes against the bundled asset.
- No network access is needed or added.
- Build and tests pass.

## Notes

- Follow TDD, `coding-standards`, and `cyclomatic-complexity`.
- Do not build the UI in this ticket.

## Comments

Resolved on integration branch `feat/manna-telugu-bible` (`9360b01`, `82cbecb`, merged `27d9db7`, review fixes `21a58e8`). Asset integrity tests pass; final build and unit tests passed.
