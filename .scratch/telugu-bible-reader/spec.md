# Manna - Telugu Offline Bible

Status: ready-for-agent

## Problem Statement

Telugu Bible readers want a simple Android app for reading the Telugu Bible without an internet connection and marking verses to revisit later. Existing Bible apps add search, notes, audio, accounts, and other tools that get in the way of plain reading and highlighting.

## Solution

Manna is an offline Android app built in the existing Jetpack Compose project. It reads the full Telugu Bible from a bundled dataset, labels Book names in Telugu, and keeps all controls in English. A reader can move through Books and Chapters, long-press a Verse to add or remove a **Highlight**, return to the last-read place on the next launch, and open a **Highlights screen** that lists every **Highlight** in Bible order, jumps to it, or removes it. The app requests no network access and does nothing beyond reading and highlighting.

## User Stories

1. As a Telugu Bible reader, I want the app to work with no internet connection, so that I can read scripture anywhere.
2. As a Telugu Bible reader, I want the app to request no network permission, so that I can trust that nothing leaves my phone.
3. As a Telugu Bible reader, I want to open the app and start reading immediately, so that I do not have to configure anything.
4. As a Telugu Bible reader, I want the first launch to open Genesis 1, so that I have a clear starting point.
5. As a Telugu Bible reader, I want the app to reopen at my last-read Book, Chapter, and scroll position, so that I can continue where I stopped.
6. As a Telugu Bible reader, I want all 66 Books, 1,189 Chapters, and 31,102 Verses available offline, so that the whole Bible is in the app.
7. As a Telugu Bible reader, I want Book names displayed in Telugu, so that the scripture labels match the language of the text.
8. As a Telugu Bible reader, I want the Verse text displayed in Telugu exactly as provided by the dataset, so that the scripture wording stays faithful to the source.
9. As a Telugu Bible reader, I want app controls and labels in English (for example Highlights, Remove, and chapter numbers), so that the interface controls are easy to recognize.
10. As a Telugu Bible reader, I want the top bar to show the current Book name and Chapter number, so that I always know where I am reading.
11. As a Telugu Bible reader, I want to tap the top bar to open a Book and Chapter picker, so that I can jump to any passage.
12. As a Telugu Bible reader, I want the picker to list all 66 Books in Bible order, so that I can find a Book quickly.
13. As a Telugu Bible reader, I want to choose a Chapter after choosing a Book, so that I can reach any Chapter in that Book.
14. As a Telugu Bible reader, I want previous and next Chapter buttons beside the Book and Chapter title, so that I can move through a Book one Chapter at a time.
15. As a Telugu Bible reader, I want previous disabled at Genesis 1 and next disabled at Revelation 22, so that navigation stops cleanly at the Bible boundaries.
16. As a Telugu Bible reader, I want a Chapter shown as readable numbered Verses, so that I can read and refer to each Verse.
17. As a Telugu Bible reader, I want to long-press a Verse to toggle a **Highlight** on it, so that I can mark it for later.
18. As a Telugu Bible reader, I want long-pressing an already highlighted Verse to remove its **Highlight**, so that I can unmark it from the **Reader**.
19. As a Telugu Bible reader, I want one consistent **Highlight** style covering the whole Verse, so that the app stays simple and predictable.
20. As a Telugu Bible reader, I want a **Highlight** to remain visible while I scroll and move between Chapters, so that I can see what I marked.
21. As a Telugu Bible reader, I want my **Highlights** saved on the device across app restarts, so that they are still there when I come back.
22. As a Telugu Bible reader, I want an action in the top bar to open the **Highlights screen**, so that I can see all my marked Verses in one place.
23. As a Telugu Bible reader, I want the **Highlights screen** to list every **Highlight** in Bible order, so that the list follows the order of scripture rather than the order I tapped.
24. As a Telugu Bible reader, I want each row on the **Highlights screen** to show the Telugu reference and Telugu Verse text, so that I can recognize the passage before opening it.
25. As a Telugu Bible reader, I want tapping a row on the **Highlights screen** to open the **Reader** at that Chapter and scroll to that Verse, so that I can read it in context.
26. As a Telugu Bible reader, I want a remove action on each row of the **Highlights screen**, so that I can unmark a Verse without hunting for it in the **Reader**.
27. As a Telugu Bible reader, I want removing a **Highlight** from either screen to update the other screen immediately, so that both screens stay in sync.
28. As a Telugu Bible reader, I want an empty state message on the **Highlights screen** when there are no **Highlights**, so that the empty list is understandable.
29. As a Telugu Bible reader, I want to return from the **Highlights screen** to where I was reading, so that I do not lose my place.
30. As a Telugu Bible reader, I want a loading indicator while the Bible text loads, so that the app does not show a blank or frozen screen.
31. As a Telugu Bible reader, I want a clear error message with a retry action if the Bible text cannot be loaded, so that I understand what went wrong.
32. As a Telugu Bible reader, I want the app named `Manna - Telugu Offline Bible` on my launcher, so that I can find it easily.
33. As a Telugu Bible reader, I want the app to follow Material 3 Expressive defaults, so that it looks and feels consistent with Android.
34. As a Telugu Bible reader using TalkBack, I want verses and buttons to have meaningful labels and states, so that I can read and highlight with a screen reader.
35. As a Telugu Bible reader, I want touch targets large enough to tap reliably, so that navigation and highlighting are not frustrating.
36. As a Telugu Bible reader, I want the app to keep working across configuration changes and app backgrounding, so that rotation or switching apps does not lose my reading position.
37. As a Telugu Bible reader, I want no search, notes, bookmarks, audio, sharing, daily verse, settings, or accounts, so that the app stays focused.

## Implementation Decisions

- The app replaces the existing demo in the current Android Compose project, is phone-first, keeps the existing minimum SDK and package identity, and updates its launcher label to `Manna - Telugu Offline Bible`.
- A single pure-Kotlin app state controller owns all screen state and handles all actions: load data, restore position, open and close the picker, pick a Book or Chapter, go to the previous or next Chapter, toggle a **Highlight**, remove a **Highlight**, open and close the **Highlights screen**, jump to a listed **Highlight**, and retry after a load error. Compose screens only render this state and forward actions.
- The controller reads scripture through a Bible text source interface and persists data through a local storage interface. Tests substitute small in-memory implementations; production uses the bundled dataset and on-device storage.
- The Bible dataset comes from the `godlytalias/Bible-Database` Telugu data: 66 Books, 1,189 Chapters, 31,102 Verses in canonical order, plus the 66 Telugu Book names from the same dataset. The upstream 0-based JSON offsets are converted so displayed Chapter and Verse numbers are 1-based. Book names are normalized for display whitespace. Verse text is kept as supplied.
- A preprocessing step converts the downstream dataset into a compact offline asset bundled in the APK, so the app does not parse the full upstream file synchronously on the main thread. Loading happens off the main thread with explicit loading and error states.
- Bible data is read-only and never modified at runtime.
- **Highlights** have one whole-Verse style and identity by Book, Chapter, and Verse in canonical order. They are stored on the device as stable references; listing order is always canonical, never insertion order.
- The last reading position stores the Book, Chapter, and a Verse anchor for restoring scroll position. First launch defaults to Genesis 1. Returning from the **Highlights screen** keeps the **Reader** state; jumping from a **Highlight** moves the **Reader** to that Verse.
- Storage is local to the device and survives app restarts. No account, sync, or network storage exists. The app declares no `INTERNET` permission and makes no network calls.
- The top bar shows the Telugu Book name and Chapter number and opens the picker. The picker lists the 66 Telugu Book names in order, then the Chapters of a selected Book. Previous and next Chapter actions are disabled at the Bible boundaries.
- Long-press on a Verse toggles its **Highlight**. The **Highlights screen** is reached from a top-bar action, lists rows in canonical order with a Telugu reference (Book name, Chapter, Verse), Telugu Verse text, and a remove action; tapping a row jumps to that Verse.
- UI uses `MaterialExpressiveTheme` and Material 3 Expressive components, color tokens, shapes, typography, and motion defaults only. No hand-picked colors, custom shapes, custom typography, or hand-rolled component styling. The highlight uses a Material 3 color token.
- Accessibility: verse rows and icon buttons have content descriptions or semantics, the highlighted state is exposed to accessibility services, and touch targets meet Material minimum sizes.
- The existing project README records the dataset attribution and the dataset's GPLv3 statement.

## Testing Decisions

- A good test checks observable behavior through a public seam, not private helpers, Compose internals, or styling. Tests should fail if the behavior breaks, even if the implementation changes.
- Highest seam: the app state controller. JVM unit tests drive it through its public actions and assert its exposed state, using an in-memory Bible text source and in-memory local storage.
- Controller coverage: first launch at Genesis 1, restore after relaunch, Book and Chapter selection, previous/next Chapter and boundary disabling, toggle **Highlight** on and off, canonical ordering of the **Highlights screen**, remove from either screen, jump from a listed **Highlight**, returning from the **Highlights screen**, empty **Highlights screen**, loading and load-error retry, and persistence writes followed by reload.
- The local storage encoding has round-trip unit tests for **Highlights** and reading position, including empty storage and corrupt or missing values falling back safely.
- One bundled-asset integrity test checks 66 Books, 1,189 Chapters, 31,102 Verses, Telugu Book names, and a few known Verse references including Genesis 1:1 and John 3:16.
- No test dependencies or tests exist yet in the repo. Establish JVM unit tests with the project's Gradle setup and run them with the debug unit test task. No prior art exists.
- Compose rendering and device scroll behavior are verified manually on a device or emulator; automated UI tests are not required.

## Out of Scope

- Search, notes, bookmarks, audio playback, sharing, daily verse, settings, accounts, or cloud sync.
- Multiple Bible translations or downloading new translations.
- Multiple highlight styles, color picking, or highlighting part of a Verse.
- Editing or correcting the dataset text.
- Automated Compose UI or instrumentation tests.
- App store publishing, signing, or release deployment.

## Further Notes

- The app is named `Manna - Telugu Offline Bible`; the domain vocabulary lives in `GLOSSARY.md` (`Book`, `Chapter`, `Verse`, `Highlight`, `Reader`, `Highlights screen`).
- Dataset source: `godlytalias/Bible-Database` Telugu data, derived from Wordproject; the repository README states GNU GPLv3 and no separate license file exists. Record this attribution and license note in the project README.
- Project instructions in `AGENTS.md` require Material 3 Expressive defaults and no custom styling, coding standards on every change, cyclomatic-complexity checks, plain-language replies, and ast-grep for syntax or structure searches.
- Issue tracker is local markdown under `.scratch/`; triage labels use the default vocabulary.
