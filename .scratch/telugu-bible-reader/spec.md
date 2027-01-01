# Holy Manna - Offline Telugu Bible

Status: ready-for-agent

## Problem Statement

Telugu Bible readers want a simple Android app for reading the Telugu Bible without an internet connection and marking verses to revisit later. Existing Bible apps add search, notes, audio, accounts, and other tools that get in the way of plain reading and highlighting.

## Solution

Manna is an offline Android app built in the existing Jetpack Compose project. It reads the full Telugu Bible from a bundled dataset and uses Telugu for all interface text, controls, labels, and accessibility descriptions. A reader can move through Books and Chapters, long-press a Verse to add or remove a **Highlight**, return to the last-read place on the next launch, and use bottom navigation tabs for **Read**, **Highlights**, and **Settings**. The **Highlights screen** lists every **Highlight** in Bible order, jumps to it, or removes it. The **Settings screen** has a persisted dark-theme toggle and a persisted font-size slider that changes Verse text only. The app requests no network access.

## User Stories

1. As a Telugu Bible reader, I want the app to work with no internet connection, so that I can read scripture anywhere.
2. As a Telugu Bible reader, I want the app to request no network permission, so that I can trust that nothing leaves my phone.
3. As a Telugu Bible reader, I want to open the app and start reading immediately, so that I do not have to configure anything.
4. As a Telugu Bible reader, I want the first launch to open Genesis 1, so that I have a clear starting point.
5. As a Telugu Bible reader, I want the app to reopen at my last-read Book, Chapter, and scroll position, so that I can continue where I stopped.
6. As a Telugu Bible reader, I want all 66 Books, 1,189 Chapters, and 31,102 Verses available offline, so that the whole Bible is in the app.
7. As a Telugu Bible reader, I want Book names displayed in Telugu, so that the scripture labels match the language of the text.
8. As a Telugu Bible reader, I want the Verse text displayed in Telugu exactly as provided by the dataset, so that the scripture wording stays faithful to the source.
9. As a Telugu Bible reader, I want all app controls and labels in Telugu, so that the whole interface matches the language of the scripture.
10. As a Telugu Bible reader, I want the top bar to show the current Book name and Chapter number, so that I always know where I am reading.
11. As a Telugu Bible reader, I want to tap the top bar to open a Book and Chapter picker, so that I can jump to any passage.
12. As a Telugu Bible reader, I want the picker to list all 66 Books in Bible order, so that I can find a Book quickly.
13. As a Telugu Bible reader, I want to choose a Chapter after choosing a Book, so that I can reach any Chapter in that Book.
14. As a Telugu Bible reader, I want previous and next Chapter floating action buttons on the **Reader**, so that I can move through a Book one Chapter at a time.
15. As a Telugu Bible reader, I want previous hidden at Genesis 1 and next hidden at Revelation 22, so that navigation stops cleanly at the Bible boundaries.
16. As a Telugu Bible reader, I want a Chapter shown as readable numbered Verses, so that I can read and refer to each Verse.
17. As a Telugu Bible reader, I want to long-press a Verse to toggle a **Highlight** on it, so that I can mark it for later.
18. As a Telugu Bible reader, I want long-pressing an already highlighted Verse to remove its **Highlight**, so that I can unmark it from the **Reader**.
19. As a Telugu Bible reader, I want one consistent **Highlight** style covering the whole Verse, so that the app stays simple and predictable.
20. As a Telugu Bible reader, I want a **Highlight** to remain visible while I scroll and move between Chapters, so that I can see what I marked.
21. As a Telugu Bible reader, I want my **Highlights** saved on the device across app restarts, so that they are still there when I come back.
22. As a Telugu Bible reader, I want bottom navigation tabs for **Read**, **Highlights**, and **Settings**, so that I can switch between the main screens in one tap.
23. As a Telugu Bible reader, I want the **Highlights screen** to list every **Highlight** in Bible order, so that the list follows the order of scripture rather than the order I tapped.
24. As a Telugu Bible reader, I want each row on the **Highlights screen** to show the Telugu reference and Telugu Verse text, so that I can recognize the passage before opening it.
25. As a Telugu Bible reader, I want tapping a row on the **Highlights screen** to open the **Reader** at that Chapter and scroll to that Verse, so that I can read it in context.
26. As a Telugu Bible reader, I want a remove action on each row of the **Highlights screen**, so that I can unmark a Verse without hunting for it in the **Reader**.
27. As a Telugu Bible reader, I want removing a **Highlight** from either screen to update the other screen immediately, so that both screens stay in sync.
28. As a Telugu Bible reader, I want an empty state message on the **Highlights screen** when there are no **Highlights**, so that the empty list is understandable.
29. As a Telugu Bible reader, I want to return from the **Highlights screen** to where I was reading, so that I do not lose my place.
30. As a Telugu Bible reader, I want a loading indicator while the Bible text loads, so that the app does not show a blank or frozen screen.
31. As a Telugu Bible reader, I want a clear error message with a retry action if the Bible text cannot be loaded, so that I understand what went wrong.
32. As a Telugu Bible reader, I want the app named `Holy Manna - Offline Telugu Bible` on my launcher, so that I can find it easily.
33. As a Telugu Bible reader, I want the app to follow Material 3 Expressive defaults, so that it looks and feels consistent with Android.
34. As a Telugu Bible reader using TalkBack, I want verses and buttons to have meaningful labels and states, so that I can read and highlight with a screen reader.
35. As a Telugu Bible reader, I want touch targets large enough to tap reliably, so that navigation and highlighting are not frustrating.
36. As a Telugu Bible reader, I want the app to keep working across configuration changes and app backgrounding, so that rotation or switching apps does not lose my reading position.
37. As a Telugu Bible reader, I want no search, notes, bookmarks, audio, sharing, daily verse, or accounts, so that the app stays focused.
38. As a Telugu Bible reader, I want a **Settings screen** with a dark-theme toggle, so that I can switch between light and dark themes.
39. As a Telugu Bible reader, I want my dark-theme choice saved on the device, so that it applies on the next launch and while loading or on error.
40. As a Telugu Bible reader, I want a font-size slider in **Settings** that changes only Verse text, so that I can read comfortably without changing other labels or headings.
41. As a Telugu Bible reader, I want RamaneeyaWin used for all app text, so that the app uses the requested Telugu font everywhere.
42. As a Telugu Bible reader, I want status and navigation bar icons to match the selected theme, so that system icons stay readable.
43. As a Telugu Bible reader, I want to swipe right on the **Reader** for the previous Chapter and swipe left for the next Chapter, so that I can change Chapters without tapping the FABs.
44. As a Telugu Bible reader, I want an About action on the right side of the **Settings** app bar that opens an About screen with developer details and Bible sources, so that I can see who made the app and where the scripture text comes from.

## Implementation Decisions

- The app replaces the existing demo in the current Android Compose project, is phone-first, keeps the existing minimum SDK, uses package identity `com.maharshi.mannabible`, and uses the launcher label `Holy Manna - Offline Telugu Bible`.
- A single pure-Kotlin app state controller is retained by an `AndroidViewModel` across configuration changes so rotation does not reload the bundled Bible or close the picker or transient screen; it owns all screen state and handles all actions: load data, restore position, open and close the picker, pick a Book or Chapter, go to the previous or next Chapter, toggle a **Highlight**, remove a **Highlight**, switch between the **Reader**, **Highlights screen**, and **Settings screen**, jump to a listed **Highlight**, change the theme mode, change the Verse font size, and retry after a load error. Compose screens only render this state and forward actions. Theme mode is exposed as its own state flow so it is known before Bible data finishes loading and on load error.
- Screen transitions are managed by a KStateMachine state machine with typed events: Loading, Error, Reader, BookPicker, ChapterPicker, Highlights, and Settings. The ChapterPicker state carries the selected Book and its Chapter numbers as state data. The controller derives `ActiveScreen` from the active machine state and ignores navigation events the current state does not handle.
- The controller reads scripture through a Bible text source interface and persists data through a local storage interface. Tests substitute small in-memory implementations; production uses the bundled dataset and on-device storage.
- The Bible dataset comes from the `godlytalias/Bible-Database` Telugu data: 66 Books, 1,189 Chapters, 31,102 Verses in canonical order, plus the 66 Telugu Book names from the same dataset. The upstream 0-based JSON offsets are converted so displayed Chapter and Verse numbers are 1-based. Book names are normalized for display whitespace. Verse text is kept as supplied.
- A preprocessing step converts the downstream dataset into a compact offline asset bundled in the APK, so the app does not parse the full upstream file synchronously on the main thread. Loading happens off the main thread with explicit loading and error states.
- Bible data is read-only and never modified at runtime.
- **Highlights** have one whole-Verse style and identity by Book, Chapter, and Verse in canonical order. They are stored on the device as stable references; listing order is always canonical, never insertion order.
- The last reading position stores the Book, Chapter, and a Verse anchor for restoring scroll position. First launch defaults to Genesis 1. Switching tabs back to **Read** keeps the **Reader** state; jumping from a **Highlight** moves the **Reader** to that Verse.
- Theme mode defaults to **Light** until the reader toggles **Dark theme** in the **Settings screen**; toggling stores **Dark** or **Light** on the device and restores it on later launches. Missing or corrupt stored values fall back to Light. The activity window background is set to the saved theme before Compose content, with the system launch preview disabled, so dark theme does not flash light on launch. System bar icon appearance follows the active theme.
- Storage is local to the device and survives app restarts. No account, sync, or network storage exists. Android cloud backup and device-to-device transfer are disabled in the manifest and data extraction rules. The app declares no `INTERNET` permission and makes no network calls.
- The top bar shows the Telugu Book name and Chapter number and opens the picker. The picker lists the 66 Telugu Book names in order, highlights the current Book with a tonal row and check, scrolls to it when the Book picker opens, The Book picker opens full screen and lists Books with అన్నీ / పాత నిబంధన / కొత్త నిబంధన filter chips; there is no Book search input. It then shows the Chapters of a selected Book as a grid of numbered ToggleButton controls with the current Chapter checked and a back button that returns to the Book list. The Reader top bar exposes an explicit picker icon button. Previous and next Chapter actions are floating action buttons with chevron icons and tooltips on the Reader, placed bottom-left and bottom-right. A FAB is shown only when its Chapter move is available: Previous is hidden at Genesis 1 and Next is hidden at Revelation 22. Both use default FAB tokens. A horizontal swipe on the Reader also changes Chapter: right swipe goes to Previous, left swipe goes to Next, with a short drag threshold and no effect at Bible boundaries.
- Long-press on a Verse opens a menu with **Highlight** (or **Remove highlight**) and **Copy verse** actions; choosing Highlight toggles its **Highlight**, and Copy verse copies the Verse with its Book, chapter, and verse reference followed by the Verse text to the clipboard. The **Highlights screen** is reached from the **Highlights** bottom tab. It lists rows in canonical order with a Telugu reference (Book name, Chapter, Verse), Telugu Verse text, and a remove action; the Verse text sits below the reference and remove header and spans the full card width; tapping a row jumps to that Verse. Removing a Highlight by its Remove action or by swiping the card shows an Undo snackbar that restores the Highlight. The **Settings screen** is reached from the **Settings** bottom tab and shows only a **Dark theme** toggle using a list row and switch, plus a font-size slider for Verse text only; there is no offline setting because the app is always offline. The slider ranges from 12sp to 28sp in 2sp steps, defaults to 18sp, scales the Verse line height proportionally, and persists across launches; missing, corrupt, non-finite, or out-of-range stored sizes fall back to 18sp and are clamped and snapped to the 2sp steps. Verse numbers, headings, and other text keep their Material typography sizes. The **Settings** app bar has a trailing Info icon button that opens the **About screen** using a small top app bar with a back arrow; the About screen uses Material 3 list cards and headings to show the developer Manohar Maharshi with GitHub link, Bible sources godlytalias/Bible-Database and Wordproject with external links, and the GPLv3 attribution; Back from About returns to **Settings**. System Back from **Highlights** or **Settings** returns to **Read**.
- UI uses `MaterialExpressiveTheme` and Material 3 Expressive components, color tokens, shapes, typography, and motion defaults only. RamaneeyaWin is the explicitly requested Telugu font and is applied to every Material typography style and all app text. Telugu zero letter spacing and generous line height are set on every Material typography style in `MannaTypography`: body text is 16sp/31sp at regular weight 400 and titles use a 36sp line height. The Reader uses 16dp side padding, a 560dp maximum content width centered on wide screens, and tonal rounded verse cards: each Verse is its own card with a separate Telugu verse number column before the verse text, normal cards use the lowest surface container token, and highlighted verses use the secondary container. Screen titles, section headings, loading, error, empty-state, and picker headings use Material typography Emphasized variants. Loading, error, and empty-state illustration containers use MaterialShapes expressive shapes. Tab changes use the default screen switch with no custom transition animation, and the app adds no custom animations to verse highlighting or FAB visibility. Haptic feedback uses Material defaults for meaningful actions: long-press for the verse menu, toggle on/off for highlights and the dark-theme switch, confirm for copy, chapter, picker, and retry actions, segment ticks for tabs, filters, book selection, and picker opening, and gesture-end for chapter navigation and highlight jumps. Bottom navigation uses Material Symbols rounded icons (filled when selected, outlined otherwise) from the `symbols-material-vectors-rounded` library. Screen titles, section headings, picker headings, and empty/error titles expose Material heading semantics; the verse card exposes one long-pressable label with its verse text and highlight state, Book rows expose selected state, and the font-size slider exposes its Telugu label and current sp value to TalkBack. Loading content is announced as a polite live region, interactive controls keep Material minimum touch targets, chapter toggles use a minimum height instead of a fixed height so large text does not clip, and the Settings, Highlights empty-state, and error screens scroll so their controls stay reachable in landscape and at large font scales. The launcher icon is a strict Android adaptive icon: 108dp gradient background around theme primary (#7459AE to #5C4694) and transparent vector foreground layers with soft gradients, subtle shadows, and a light glow around the Circle + Book artwork and Telugu “బైబిల్” text inside the 66dp safe zone, plus a white monochrome layer for Android 13+ themed icons. No hand-picked colors, custom shapes, or hand-rolled component styling. The highlight uses a Material 3 color token.
- Color schemes use fixed Material 3 schemes (Expressive light, baseline dark), not wallpaper-based dynamic colors, so the app follows the system light/dark theme or the in-app dark-theme toggle rather than the wallpaper.
- Accessibility: verse rows and icon buttons have content descriptions or semantics, the highlighted state is exposed to accessibility services, and touch targets meet Material minimum sizes.
- The existing project README records the dataset attribution and the dataset's GPLv3 statement.

## Testing Decisions

- A good test checks observable behavior through a public seam, not private helpers, Compose internals, or styling. Tests should fail if the behavior breaks, even if the implementation changes.
- Highest seam: the app state controller. JVM unit tests drive it through its public actions and assert its exposed state, using an in-memory Bible text source and in-memory local storage.
- Controller coverage: first launch at Genesis 1, restore after relaunch, Book and Chapter selection, previous/next Chapter and boundary disabling, toggle **Highlight** on and off, canonical ordering of the **Highlights screen**, remove from either screen, jump from a listed **Highlight**, switching between Reader, **Highlights screen**, and **Settings screen** while keeping Reader state, empty **Highlights screen**, loading and load-error retry, theme toggle persistence across relaunch, saved theme available while loading and on error, Verse font-size persistence, clamping, and relaunch restore, and persistence writes followed by reload.
- The local storage encoding has round-trip unit tests for **Highlights** and reading position, including empty storage and corrupt or missing values falling back safely.
- One bundled-asset integrity test checks 66 Books, 1,189 Chapters, 31,102 Verses, Telugu Book names, and a few known Verse references including Genesis 1:1 and John 3:16.
- No test dependencies or tests exist yet in the repo. Establish JVM unit tests with the project's Gradle setup and run them with the debug unit test task. No prior art exists.
- Compose rendering and device scroll behavior are verified manually on a device or emulator; automated UI tests are not required.

## Out of Scope

- Search, notes, bookmarks, audio playback, sharing, daily verse, accounts, or cloud sync.
- A theme selector beyond the light/dark toggle (no follow-system option in the UI).
- Multiple Bible translations or downloading new translations.
- Multiple highlight styles, color picking, or highlighting part of a Verse.
- Editing or correcting the dataset text.
- Automated Compose UI or instrumentation tests.
- App store publishing, signing, or release deployment.

## Further Notes

- The app is named `Holy Manna - Offline Telugu Bible` on the launcher with package `com.maharshi.mannabible`; the domain vocabulary lives in `GLOSSARY.md` (`Book`, `Chapter`, `Verse`, `Highlight`, `Reader`, `Highlights screen`, `Settings screen`).
- Later explicit requests made the app fully Telugu: all interface text, controls, and accessibility labels are Telugu, and all typography uses RamaneeyaWin. Bottom navigation has Telugu-labelled Read, Highlights, and Settings tabs, and **Settings** has a persisted dark-theme toggle and a Verse-only font-size slider. The top-bar Highlights action and Back button were replaced by the bottom tabs; system Back still returns to the Reader.
- Dataset source: `godlytalias/Bible-Database` Telugu data, derived from Wordproject; the repository README states GNU GPLv3 and no separate license file exists. Record this attribution and license note in the project README. The pinned upstream data merges 2 Chronicles 35:27 into 35:26 with a stray marker and leaves 35:27 blank; `tools/generate_bible_asset.py` splits it back into verses 26 and 27 using the same upstream wording and rejects any blank verse text when generating the asset.
- Project instructions in `AGENTS.md` require Material 3 Expressive defaults and no custom styling, coding standards on every change, cyclomatic-complexity checks, plain-language replies, and ast-grep for syntax or structure searches.
- Issue tracker is local markdown under `.scratch/`; triage labels use the default vocabulary.
