# Readable font settings for mobile body text

*Research note, 30 December 2026. Scope: Android/Jetpack Compose reading app with Telugu scripture (Ramaneeyawin) and English/Latin UI (Google Sans).*

## Recommendation first

There is no single optimal value that fits every reader. The evidence supports a default range, a clear floor, and letting readers scale text. For this app:

- **Telugu scripture body:** Ramaneeyawin **18sp / 35sp** (acceptable start range 32–35sp), **0sp letter spacing**, weight **400**, start-aligned, `onSurface` on `surface`, at least **4.5:1** contrast. This is the strongest change from Material's Latin defaults.
- **English UI body:** keep Material defaults: Google Sans **16sp / 24sp / 0.5sp** (`bodyLarge`); use Material label styles for controls. Do not set body copy below **12sp**.
- **Layout:** **16dp** side padding on phones; **24dp** plus a **560dp** maximum content width on tablets and wide layouts; **12–16dp** between verse cards; touch targets at least **48dp**.
- **Scaling:** use `sp` for font size, line height, and letter spacing; use `dp` for padding, gaps, and measure. Support and test Android font scaling up to **200%**.

### Practical Compose table

| Use | Font | `fontSize` | `lineHeight` | `letterSpacing` | Weight | Other |
| --- | --- | --- | --- | --- | --- | --- |
| Telugu scripture body (Reader, Highlight preview) | Ramaneeyawin | `18.sp` | `35.sp` (range `32–35.sp`) | `0.sp` | `400` | Start-aligned; wraps freely; `onSurface` on `surface`; no fixed text height |
| Telugu Book name / chapter title | Ramaneeyawin | Material title size, e.g. `22.sp` | `36.sp` | `0.sp` | `400` | Use Material's Large-language title line height; no synthetic bold |
| English UI body and help text | Google Sans | `16.sp` | `24.sp` | `0.5.sp` | `400` | Material `bodyLarge`; start-aligned |
| English long-form reading pane, if one is added | Google Sans | `18.sp` | `27.sp` | `0.5.sp` | `400` | 1.5 line-height ratio |
| UI labels, buttons, tabs | Google Sans | Material `labelLarge` = `14.sp` | `20.sp` | Material token | `500` | Prefer Material defaults; minimum body size is `12.sp` |
| Verse number and metadata | Google Sans | `14.sp` (minimum `12.sp`) | `20.sp` (`16.sp` at 12sp) | Material token | `500` | Keep tabular if aligning numbers in a column |

| Layout or color rule | Compose value | Why |
| --- | --- | --- |
| Phone side padding | `16.dp` | Gives about 39–44 Latin or Telugu code points per line at 18sp on a 360dp phone; 24dp would shorten lines unnecessarily |
| Wide-screen side padding | `24.dp` | Keeps text off edges without squeezing the measure |
| Maximum content width | `560.dp`, centered | At 18sp this is about 69 average Google Sans characters; count actual characters during design review |
| Gap between verse cards | `12–16.dp` | Verses are separate blocks, so spacing separates them visually without a blank line |
| Prose paragraph gap | `18–27.dp` at 18sp (1–1.5em) | Equivalent to one blank line; match the paragraph spacing to the reading setting |
| Touch targets | `Modifier.heightIn(min = 48.dp)` or larger | Android design guidance requires at least 48dp targets; never use fixed heights that clip scaled text |
| Body contrast | At least `4.5:1`; aim near `7:1` | Use `onSurface`/`surface`; measure any secondary color before using it for scripture |
| Alignment | Start / left aligned, ragged right | Do not justify or center long scripture blocks |

*Unit rule:* `sp` scales with the user's font setting; `dp` does not. Android 14+ applies a non-linear curve to large text, so never assume 2× font scale equals 2× pixel size. `lineHeight` must also be in `sp`, not `dp`, or it will not follow scaled text.

## What the standards actually require

WCAG 2.2 is normative for web content, not directly for native Android apps. Android, Material, and Apple guidance use the same thresholds as accessibility benchmarks, so the WCAG levels below are still useful targets for this app.

| Standard | Level | What it says | Status for a native app |
| --- | --- | --- | --- |
| WCAG 2.2 SC 1.4.12 Text Spacing | AA | Content must not lose content or function when a user sets line height to at least **1.5×** font size, paragraph spacing to at least **2×** font size, letter spacing to at least **0.12×** font size, and word spacing to at least **0.16×** font size. This is an override baseline, not a required authored default. | Normative for web; adapt if the app offers spacing controls |
| WCAG 2.2 SC 1.4.3 Contrast (Minimum) | AA | Normal text: at least **4.5:1**. Large text: at least **3:1**. Large text is 18pt (about 24 CSS px) regular or 14pt (about 18.66 CSS px) bold. | Web norm; Android, Material, and Apple use the same 4.5:1 benchmark |
| WCAG 2.2 SC 1.4.6 Contrast (Enhanced) | AAA | Normal text: **7:1**; large text: **4.5:1**. | Good target for long-form body text |
| WCAG 2.2 SC 1.4.4 Resize Text | AA | Text can be resized to **200%** without assistive technology and without loss of content or function. | Web norm; Android and Material require 200% support |
| WCAG 2.2 SC 1.4.10 Reflow | AA | Content reflows without two-dimensional scrolling at a width equivalent to **320 CSS px**. | Web norm; maps to no horizontal scrolling for enlarged text |
| WCAG 2.2 SC 1.4.8 Visual Presentation | AAA | A mechanism is available for users to achieve: chosen foreground/background colors; line width no more than **80 characters or glyphs** (40 for CJK); no justification; line spacing at least **space-and-a-half**, paragraph spacing at least **1.5× line spacing**; **200%** resize without horizontal scrolling. | AAA web norm; use as a design ceiling, not a default layout recipe |

Two distinctions matter:

1. **1.4.12 and 1.4.8 require a user mechanism, not that authored text always uses the maximum spacing.** Authors are encouraged to allow spacing beyond the baseline, not treat it as a ceiling. For a native app, this means the layout must not clip or overlap when text and line height grow.
2. **The 80-character limit is a maximum in 1.4.8, not a target.** The recommended target is shorter; see the measure section below.

## Evidence and recommendations by property

### 1. Body font size

| Source | Guidance |
| --- | --- |
| Android mobile accessibility | "Don't make the body size any smaller than 12 sp. This guideline aligns with the Material typescale as a default." Specify font size in `sp`. |
| Material 3 tokens | `bodyLarge` is **16sp / 24sp**, weight 400; `bodyMedium` is 14sp / 20sp; `bodySmall` is 12sp / 16sp. |
| Apple HIG Typography | iOS default text size is **17pt**; minimum is **11pt**. The default Large Dynamic Type table sets Body at **17pt with 22pt leading**. |
| GOV.UK Design System | Body text is **19px** with **25px** line height at all screen sizes; the smaller body style is 16px / 20px and should be used sparingly. |
| USWDS | "For most text, including body copy, use at least an effective size of 16px." |
| Cai et al. (MobileHCI 2023) | 84 crowdworkers on mobile preferred font sizes about **9.8% larger** than the 17px desktop baseline, normalized to Times at **18.7px**. |
| Rello, Pielot & Marcos (CHI 2016) | Eye-tracking study of 104 participants on desktop: readability and comprehension improved up to **18–22pt**, and 18pt was the best balance. The authors recommend at least 18pt for text-heavy web body copy. This was a 17-inch monitor, not a phone, so use it as direction, not a direct sp conversion. |
| APH large-print guidelines | Large print uses **18pt** body, 20pt subheadings, and 22pt headings. This is a low-vision print standard, not a general phone default. |

**Synthesis.** 16sp is Material's body default, and Android's hard floor for body size is 12sp; neither is a generous reading size. The design systems and mobile study cluster around **17–19** (px on web, sp on Android) for comfortable body text. **18sp** is a good default for scripture on Android: large enough to reduce effort, small enough to keep a useful line on a 360dp phone, and consistent with the mobile preference for slightly larger text. Reserve 12–14sp for labels and metadata, never for long-form reading.

### 2. Line height

- **WCAG 1.4.12** uses **1.5× font size** as the AA text-spacing baseline. **WCAG 1.4.8** uses space-and-a-half for its AAA user mechanism.
- **Material 3 Applying type** recommends a line-height ratio of about **1.5** for body and label styles and about **1.2** for larger title/headline/display styles. Material's `bodyLarge` token is 24sp at 16sp, exactly 1.5.
- **USWDS** says longer texts should have a line height of at least **1.5**, and its line-height token 5 (**1.62**) is "a good choice for most reading text, especially text meant for extended reading."
- **Google Fonts Knowledge** gives **115–150%** as the typical optimum for Latin script and suggests that on narrow mobile screens Latin text can sit near **130%**. It also says languages with many diacritics usually need more generous leading.
- **Apple's default Body** is 17pt / 22pt, about **1.29**. Platform defaults therefore do not all equal 1.5.
- **Zhu, Su & Dong (2021)** tested 115 participants on a 5.9-inch smartphone and found font size and line spacing both significantly affected reading time; medium and large Chinese text sizes were more comfortable with larger line spacing. This is CJK evidence, not a Telugu value, but it supports generous spacing on phones.
- **Telugu needs more room than Latin.** Material 3's language-height guidance classifies **Telugu as Large, about 30% taller**, and lists the Large-language `bodyLarge` line height as **31** against the default 24. Material warns that ignoring language height can cause overlapping text and broken UI. Google Fonts likewise lists Telugu among "tall" scripts that require extra line height.

Local font metrics explain why. `src/main/res/font/ramaneeyawin.ttf` has a 1024-unit em, an `hhea` line box of 1.656em, and an OS/2 typo line box of **1.723em**. At 18sp, the font's own typographic line box is about **31sp**. Setting 18sp text with Material's default 24sp line height gives only 1.33× and is below the font's natural line box.

**Synthesis.** For 16sp Material `bodyLarge`, use the Material Large-language token of **31sp** for Telugu. If body size is raised to 18sp, scale that token: \(31 \times 18 / 16 = 34.9\), so **35sp**. The acceptable range is **32–35sp**: 32sp clears the font's own 1.72em line box; 35sp follows Material's 1.94× Large-language ratio. Do not use the Latin 24sp line height for Telugu body text.

### 3. Line length (measure)

- **WCAG 1.4.8 (AAA):** no more than **80 characters or glyphs** (40 for CJK) when the user mechanism is applied. The Understanding document says long lines make it hard to keep one's place.
- **USWDS:** "Most lines of text should be **45–90 characters**... A good target for long texts is **66 characters**." It adds that greater line height can support somewhat longer measure.
- **GOV.UK:** use layouts that keep lines to **no more than 75 characters** on desktop.
- **Dyson & Haselgrove (2001):** on screen, **55 characters per line** supported effective reading at normal and fast speeds, produced the highest comprehension, and was read faster than short lines. The length was more effective than 100 characters and 25 characters.
- **Dyson & Kipping (1998):** **55-character** lines were judged easiest to read, while 100-character lines were read faster than 25-character lines; comprehension was constant. The authors noted that people's ease judgments and performance did not align.
- **Dyson (2004) review:** characters per line is the critical variable; short lines around 25 characters can slow reading, and very long lines can hurt comprehension.
- **Google Fonts Knowledge:** "anything from **45 to 75 characters** is widely regarded as a satisfactory length of line" for a single-column page. It also notes Material's older guidance of **40–60 characters** for body text on screen.
- **APH large print:** **39–43 characters** per line for low-vision print, and columns are discouraged.

**Synthesis.** For extended Latin reading, aim for **45–66 characters per line**, hard-cap at **80**, and avoid sustained lines below about **25–30 characters**. A phone cannot fit 66 Latin characters at 18sp, so on compact phones use the available width minus **16dp** side padding rather than adding wide margins. On tablets and landscape, cap the text container instead of letting lines run to the screen edge. `560dp` at 18sp Google Sans is about **69 characters** by a sample measurement (82-character sample averaged 0.449em per character); treat 560dp as a layout proxy and verify with rendered text. For Telugu, count **grapheme clusters or orthographic syllables**, not UTF-16 code units. I found no Telugu-specific optimal line-length study in these sources; use 45–66 clusters as a starting hypothesis for wide layouts and test with Telugu readers.

### 4. Paragraph spacing

- **WCAG 1.4.12 (AA):** users must be able to set spacing after paragraphs to at least **2× font size** without loss of content.
- **WCAG 1.4.8 (AAA):** paragraph spacing must be user-adjustable to at least **1.5× the line spacing**. Its explanation treats this as a blank line between paragraphs.
- **USWDS:** use at least **1em** of whitespace between paragraphs; more than 1.5em "disturbs the flow"; less than 0.5em is too little. Do not indent paragraphs; use whitespace before them.
- **APH large print:** block paragraphs with double spacing between paragraphs.

**Synthesis.** For running prose, use a blank-line gap of about **1em–1.5em** (18–27dp at 18sp) rather than first-line indents. For Manna's numbered verse cards, a minimum **12–16dp** gap or card padding is a practical equivalent, provided the layout can grow if a user spacing control is added. The 1.4.8 figures describe the outer limit users must be able to reach; they do not mean every screen should default to 1.5× line spacing between paragraphs.

### 5. Letter spacing (tracking)

| Source | Guidance |
| --- | --- |
| WCAG 1.4.12 | Users must be able to add letter spacing equal to **0.12× font size** without losing content. |
| Material 3 tokens | Latin `bodyLarge` uses **0.5sp** tracking; `bodyMedium` 0.25sp; `bodySmall` 0.4sp. |
| USWDS | Letter spacing is normally defined by the type designer and should not be modified; some exceptions exist for very small or very large text. |
| Apple HIG | System fonts adjust tracking dynamically by size; custom fonts should be tested for legibility. |
| W3C Indic Layout Requirements | In Indian languages, spacing "needs to be introduced after each **syllable** for correct representation," not between every character. |
| W3C i18n, complex scripts | Conjuncts are "never normally split apart" by operations including letter spacing and justification. Unicode 15.1 extended grapheme-cluster rules for Telugu to keep virama sequences together. |

**Synthesis.** Keep Material's **0.5sp** tracking for Google Sans Latin body text. Use **0sp** for Ramaneeyawin Telugu body text. The current `.telugu()` helper only swaps `fontFamily`, so it inherits `bodyLarge`'s 0.5sp tracking; that is a Latin token and should not be carried into Telugu scripture. If decorative Telugu tracking is ever added, add space only between complete orthographic syllables and test with real conjuncts. Never let tracking or justification break a conjunct or separate a vowel sign from its base. The WCAG 0.12em figure is an override requirement; if an in-app spacing control is added, test that value without clipping.

### 6. Font weight

- **Material 3** sets body text at **weight 400 (Regular)**; label styles use Medium.
- **Apple HIG:** "In general, avoid light font weights." Prefer Regular, Medium, Semibold, or Bold, and avoid Ultralight, Thin, and Light, which are hard to see at small sizes.
- **Android accessibility:** smaller or bold text is not a reason to lower contrast; body text still needs 4.5:1. Bold text at small sizes is harder to read, not a substitute for size.
- **USWDS:** avoid long sections of bold, italic, or uppercase text.
- The bundled **Ramaneeyawin** file exposes one Regular face. **Google Sans** is a variable font with a `wght` axis from 400 to 700.

**Synthesis.** Use **400** for all body text in both scripts. Use 500 for short headings and labels. Do not synthesize bold for Ramaneeyawin by applying `fontWeight = 700` to its single Regular face; use color, spacing, or a larger title size for emphasis. Highlighted verses should rely on the Material container color and keep body weight regular.

### 7. Contrast

- **WCAG 1.4.3 (AA):** **4.5:1** for normal text; **3:1** for large text. Large means 18pt (about 24px) regular or 14pt (about 18.66px) bold.
- **WCAG 1.4.6 (AAA):** **7:1** for normal text; **4.5:1** for large text.
- **Android accessibility:** at least **4.5:1** between text and background; 3:1 for non-text elements such as icons.
- **Apple HIG:** 4.5:1 up to 17pt; 3:1 for 18pt or bold; check both light and dark appearances.
- **Material 3:** 4.5:1 for small text; 3:1 for large text. `onSurface` is the default typography color; `onSurfaceVariant` is a strong alternative; links also need an underline.

**Synthesis.** Treat all long-form body text, including 18sp regular scripture, as normal text requiring **4.5:1**; target **7:1** where the color scheme allows. Use `onSurface` on `surface` for scripture and `onSurfaceVariant` only after checking its measured contrast in both themes. Do not use `outline` for text. For a highlighted verse, verify the text/container pair (`onSecondaryContainer`/`secondaryContainer` or equivalent) rather than only the unhighlighted pair. WCAG thresholds are ratios, so a dark theme is not automatically compliant; test both themes.

### 8. Alignment and wrapping

- **WCAG 1.4.8:** text is **not justified** when the user mechanism is applied; full justification creates uneven word spacing and "rivers of white."
- **GOV.UK:** usually **left-align** body copy; do not justify it. Right alignment is for right-to-left languages.
- **USWDS:** set type **flush left** for a constant starting point; justified text is not a best practice.
- **W3C Indic Layout Requirements:** break at word boundaries where possible and keep listed punctuation marks with their associated text so a new line does not begin with them. Telugu is written left to right.

**Synthesis.** Use Compose's default **Start** alignment and let text wrap. Never use `TextAlign.Justify`, and do not center long verse blocks. Keep `softWrap = true`; do not set `maxLines` on scripture. Do not insert manual line breaks inside Telugu words or conjuncts; fix width or padding instead.

### 9. Scaling, units, and reflow

- **Android 14+** supports font scaling up to **200%** with a non-linear curve. Use `sp` for font sizes and **`lineHeight`**; do not use `sp` for padding or fixed view heights. The Android docs explicitly say `lineHeight` in `dp` will not scale and will look cramped next to `sp` text.
- **Material text resizing:** text and line height scale proportionally; padding and spacing between elements stay at 1×; layouts should reflow, scroll vertically, and avoid side-by-side buttons at large type. Material says UIs should support a minimum **200%** text increase.
- **WCAG 1.4.4:** 200% resize with no loss of content or function. **WCAG 1.4.10:** no two-dimensional scrolling at a 320 CSS-px-equivalent width. **WCAG 1.4.8:** 200% without horizontal scrolling.
- **Apple HIG Accessibility:** ideally allow at least **200%** enlargement, via Dynamic Type or custom UI.

**Synthesis.** Build layouts with wrapping text, `heightIn(min = ...)` rather than fixed heights, vertical scrolling, and no horizontal scroll for scripture. Test at 200% system font size on a small phone. Verse numbers should stay beside text, but if they crowd the text at large sizes, allow the row to grow or stack; never truncate scripture. Also verify that a 200% font setting does not clip tall Telugu matras or subjoined consonants: line height scales with the font, and `lineHeight` must be in `sp`.

## Applying this to a Telugu + English reading app

### Why Telugu is different from the app's current Latin defaults

1. **Material's default `bodyLarge` is calibrated for Latin.** It sets 16sp / 24sp / 0.5sp. For Telugu, Material's own language-height table says the script category is **Large (~30% taller)** and gives `bodyLarge` a **31** line-height token. The local Ramaneeyawin font's natural line box is 1.66–1.72em, so 24sp at 16sp (1.5×) is shorter than the font's own line box.
2. **The app currently inherits those Latin metrics.** `src/main/kotlin/Theme.kt` defines `MannaTypography = Typography(fontFamily = GoogleSansFamily)`, and `.telugu()` only copies `fontFamily = TeluguFontFamily`. In `src/main/kotlin/com/example/composedemo/manna/ReaderScreen.kt`, verse text uses `MaterialTheme.typography.bodyLarge.telugu()`. That means scripture currently gets 16sp text, 24sp line height, and 0.5sp tracking from the Latin token. The research recommendation is a dedicated Telugu body style with the metrics in the table above, not merely a font-family swap.
3. **Ramaneeyawin has a single Regular face.** Do not request bold or italic for it. Keep weight 400. Use Material color roles for highlight emphasis.
4. **Telugu clusters are not single code points.** A consonant cluster with a virama and subscript consonant, plus a vowel sign, is one orthographic syllable made of several code points. Keep the whole cluster together. For line-length checks, count grapheme clusters or orthographic syllables, not `String.length`.

### Mixed-script UI rules

- **Keep styles on complete runs, not individual code points.** Use Ramaneeyawin for Telugu scripture, Telugu Book names, and Telugu references; use Google Sans for English controls, verse numbers, and English help text. If one string genuinely mixes scripts, split it with `AnnotatedString` spans or choose a font fallback order at the run level; do not apply Telugu tracking to Latin or Latin tracking to Telugu.
- **Verse numbers** are UI, not scripture: Google Sans, Material `labelLarge`/`labelMedium`, at least 12sp. They can be tabular if you want stable alignment.
- **Top bar and picker titles** in Telugu need the taller Large-language line height too. Material's Large-language `titleLarge` line-height token is 36 at 22sp, so use about `36.sp` and `0.sp` tracking; fixed-height app bars that assume a 28sp line height can clip tall Telugu titles.
- **Font fallback:** Ramaneeyawin covers basic Latin and digits in addition to Telugu, so a Telugu-styled string that contains Latin will not automatically fall back to Google Sans. Use Google Sans explicitly for UI/English runs. This is also why script separation at the style level is cleaner than relying on fallback.

### Current-code gaps to keep in mind (no code changed here)

- Latin body metrics are applied to Telugu scripture: line height 24sp at 16sp and tracking 0.5sp.
- `fontWeight` / `fontStyle` on `.telugu()` should stay at the font's Regular face; requesting bold can trigger synthetic styling.
- Verse rows use `14.dp` vertical padding and a `56.dp` minimum height; these are layout values, not typography values. If the Telugu body becomes 18sp / 35sp, keep the row flexible and check that row height and spacing still look right at 200% font scale.
- Dark-theme contrast was not measured here; verify the actual Material color pairs after any style change.

## Evidence strength and limitations

- **Normative for web:** WCAG 2.2 SC 1.4.3, 1.4.4, 1.4.10, 1.4.12 (AA) and 1.4.6, 1.4.8 (AAA). Native Android apps are not directly governed by WCAG, though the thresholds are the common accessibility benchmark.
- **First-party platform guidance:** Android accessibility and Android 14 font-scaling docs; Material 3 type tokens and text-resizing guidance; Apple HIG; GOV.UK and USWDS design systems; APH large-print guidelines. These are authoritative for their platforms or domains, not necessarily empirical optima.
- **Peer-reviewed or conference evidence:** Dyson & Haselgrove (2001), Dyson & Kipping (1998), Dyson (2004), Rello et al. (2016), Cai et al. (2023), Zhu et al. (2021). The line-length studies mostly used Latin text on desktop screens. Cai et al. studied mobile readers in English. The Chinese-language smartphone studies support taller line spacing and larger type generally but do not establish Telugu values.
- **No direct Telugu reading-speed study was found in these sources.** The Telugu recommendations are a synthesis of Material's script-specific line-height category, the bundled font's own metrics, and general body-size and line-length evidence. Test the 18sp / 35sp / 0sp recommendation with Telugu readers and with real scripture containing long words and stacked conjuncts.
- **Local font measurements** were taken with `fontTools` from the bundled files on 30 December 2026; they describe font metrics, not user performance. The 560dp character estimate used Google Sans 400 at 18sp on an 82-character English sample and is an approximation.

## Practical test checklist

- [ ] Telugu verse at 18sp / 35sp / 0sp, weight 400, start aligned; no clipped matras or collisions between lines.
- [ ] At 200% system font size on the smallest supported phone, text wraps, scripture is never truncated, and the screen scrolls vertically only.
- [ ] At 16dp phone side padding, lines are roughly 35–45 Telugu clusters or 39–44 Latin code points at 18sp; no line runs longer than 80 glyphs on tablets.
- [ ] Tablet/landscape content is capped at 560dp and centered, with 24dp side padding.
- [ ] Longest Telugu words in the dataset do not overflow or break inside a conjunct; no justification and no centered blocks.
- [ ] Body and highlighted-verse text pass at least 4.5:1 in light and dark themes; secondary text is measured, not assumed.
- [ ] English UI labels stay on Google Sans Material tokens and never fall below 12sp for body copy.

## Sources

### Standards and first-party guidance

1. W3C, *Understanding WCAG 2.2: Text Spacing (SC 1.4.12)* — https://www.w3.org/WAI/WCAG22/Understanding/text-spacing.html
2. W3C, *Understanding WCAG 2.2: Contrast (Minimum) (SC 1.4.3)* — https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html
3. W3C, *Understanding WCAG 2.2: Contrast (Enhanced) (SC 1.4.6)* — https://www.w3.org/WAI/WCAG22/Understanding/contrast-enhanced.html
4. W3C, *Understanding WCAG 2.2: Resize Text (SC 1.4.4)* — https://www.w3.org/WAI/WCAG22/Understanding/resize-text.html
5. W3C, *Understanding WCAG 2.2: Reflow (SC 1.4.10)* — https://www.w3.org/WAI/WCAG22/Understanding/reflow.html
6. W3C, *Understanding WCAG 2.2: Visual Presentation (SC 1.4.8)* — https://www.w3.org/WAI/WCAG22/Understanding/visual-presentation.html
7. W3C, *WCAG 2.2 Recommendation* — https://www.w3.org/TR/WCAG22/
8. W3C, *Indic Layout Requirements* — https://www.w3.org/TR/ilreq/
9. W3C i18n, *Typographic character units in complex scripts* — https://www.w3.org/International/questions/qa-indic-graphemes
10. Unicode Consortium, *The Unicode Standard, Chapter 12: South and Central Asian Scripts (Telugu)* — https://www.unicode.org/versions/Unicode17.0.0/core-spec/chapter-12/
11. Material Design 3, *Typography: Type scale & tokens* — https://m3.material.io/styles/typography/type-scale-tokens
12. Material Design 3, *Typography: Applying type* — https://m3.material.io/styles/typography/applying-type
13. Material Design 3, *Writing and text: Text resizing* — https://m3.material.io/foundations/writing/text-resizing
14. Android Developers, *Accessibility: Design for vision* (mobile foundations) — https://developer.android.com/design/ui/mobile/guides/foundations/accessibility
15. Android Developers, *Android 14 features: Non-linear font scaling to 200%* — https://developer.android.com/about/versions/14/features#non-linear-font-scaling
16. Android Developers, *Grids and units* — https://developer.android.com/design/ui/mobile/guides/layout-and-content/grids-and-units
17. Android Developers, *Support user-scalable content* — https://developer.android.com/develop/ui/compose/accessibility/scalable-content
18. AndroidX, *TypeScaleTokens.kt* (Compose Material 3 source) — https://github.com/androidx/androidx/blob/androidx-main/compose/material3/material3/src/commonMain/kotlin/androidx/compose/material3/tokens/TypeScaleTokens.kt
19. Apple, *Human Interface Guidelines: Typography* — https://developer.apple.com/design/human-interface-guidelines/typography (Markdown: https://developer.apple.com/design/human-interface-guidelines/typography.md)
20. Apple, *Human Interface Guidelines: Accessibility* — https://developer.apple.com/design/human-interface-guidelines/accessibility (Markdown: https://developer.apple.com/design/human-interface-guidelines/accessibility.md)
21. GOV.UK Design System, *Type scale* — https://design-system.service.gov.uk/styles/type-scale/
22. GOV.UK Design System, *Paragraphs* — https://design-system.service.gov.uk/styles/paragraphs/
23. GOV.UK Design System, *Layout* — https://design-system.service.gov.uk/styles/layout/
24. GOV.UK Design System, *Font override classes* — https://design-system.service.gov.uk/styles/font-override-classes/
25. U.S. Web Design System, *Typography* — https://designsystem.digital.gov/components/typography/
26. U.S. Web Design System, *Measure (line length)* — https://designsystem.digital.gov/design-tokens/typesetting/measure/
27. U.S. Web Design System, *Line height* — https://designsystem.digital.gov/design-tokens/typesetting/line-height/
28. American Printing House, *Research-Based Guidelines for the Development of Documents in Large Print* (PDF, 2022) — https://media.aph.org/app/uploads/2022/04/Research-Based-Large-Print-Guidelines.pdf (landing page: https://www.aph.org/resources/large-print-guidelines)
29. Google Fonts Knowledge, *Choosing a suitable line height* — https://fonts.google.com/knowledge/using_type/choosing_a_suitable_line_height
30. Google Fonts Knowledge, *Language support in fonts* — https://fonts.google.com/knowledge/using_type/language_support_in_fonts
31. Google Fonts Knowledge, *Understanding measure/line length* — https://fonts.google.com/knowledge/using_type/understanding_measure_line_length

### Peer-reviewed and conference studies

32. Dyson, M. C., & Haselgrove, M. (2001). The influence of reading speed and line length on the effectiveness of reading from screen. *International Journal of Human-Computer Studies, 54*(4), 585–612. https://doi.org/10.1006/ijhc.2001.0458
33. Dyson, M. C., & Kipping, G. J. (1998). The effects of line length and method of movement on patterns of reading from screen. *Visible Language.* https://journals.uc.edu/index.php/vl/article/view/5671
34. Dyson, M. C. (2004). How physical text layout affects reading from screen. *Behaviour & Information Technology, 23*(6), 377–393. https://doi.org/10.1080/01449290410001715714
35. Rello, L., Pielot, M., & Marcos, M.-C. (2016). Make it big! The effect of font size and line spacing on online readability. *CHI '16.* https://doi.org/10.1145/2858036.2858204
36. Cai, T., Niklaus, A. G., Kerr, B., Kraley, M., & Bylinskii, Z. (2023). Preferred reading formats for mobile devices: Results from readability studies. *MobileHCI '23 Companion.* https://doi.org/10.1145/3565066.3608706
37. Zhu, S., Su, X., & Dong, Y. (2021). Effects of the font size and line spacing of simplified Chinese characters on smartphone readability. *Interacting with Computers, 33*(2), 177–187. https://doi.org/10.1093/iwc/iwab020

### Local project evidence

- `src/main/res/font/ramaneeyawin.ttf`: inspected with `fontTools`; 1024 units/em; `hhea` ascender 1069, descender −597, line gap 30; OS/2 typo ascender 1069, descender −635, line gap 60; one Regular face.
- `src/main/res/font/google_sans.ttf`: inspected with `fontTools`; 1000 units/em; `hhea`/OS/2 line box 1.252em; variable `wght` axis 400–700.
- `src/main/kotlin/Theme.kt`: `MannaTypography` and `.telugu()` definitions.
- `src/main/kotlin/com/example/composedemo/manna/ReaderScreen.kt`: verse row uses `MaterialTheme.typography.bodyLarge.telugu()`.
