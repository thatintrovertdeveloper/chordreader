---
name: Chord Reader
description: Material 3 songbook for fetching, reading, transposing, and saving chord charts.
colors:
  songbook-plum: "#6750A4"
  lavender-ink: "#D0BCFF"
  on-plum: "#FFFFFF"
  on-lavender: "#381E72"
  plum-mist: "#EADDFF"
  plum-deep: "#4F378B"
  plum-night: "#21005D"
  muted-violet: "#625B71"
  lavender-gray: "#CCC2DC"
  on-muted-violet: "#FFFFFF"
  on-lavender-gray: "#332D41"
  page-linen: "#FFFBFE"
  night-page: "#141218"
  ink: "#1C1B1F"
  night-ink: "#E6E0E9"
  music-stand: "#F3EDF7"
  night-music-stand: "#2B2930"
  slate-ink: "#49454F"
  night-slate: "#CAC4D0"
  outline-mist: "#CAC4D0"
  outline-night: "#49454F"
  chart-night-background: "#121212"
  chart-night-foreground: "#E6E1E5"
  chart-night-link: "#8AB4F8"
  chart-day-background: "#FFFBFE"
  chart-day-foreground: "#1C1B1F"
  chart-day-link: "#1A73E8"
  chart-android-background: "#F7FBF2"
  chart-android-foreground: "#1A1C18"
  chart-android-link: "#386A20"
typography:
  chart:
    fontFamily: "monospace"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "1.4"
  title-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "22sp"
    fontWeight: 400
    lineHeight: "28sp"
    letterSpacing: "0sp"
  title-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 500
    lineHeight: "24sp"
    letterSpacing: "0.15sp"
  title-small:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 500
    lineHeight: "20sp"
    letterSpacing: "0.1sp"
  body-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "24sp"
    letterSpacing: "0.5sp"
  body-medium:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 400
    lineHeight: "20sp"
    letterSpacing: "0.25sp"
  label-large:
    fontFamily: "Roboto, sans-serif"
    fontSize: "14sp"
    fontWeight: 500
    lineHeight: "20sp"
    letterSpacing: "0.1sp"
  about-body:
    fontFamily: "sans-serif"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "1.5"
rounded:
  extra-small: "4dp"
  small: "8dp"
  medium: "12dp"
  large: "16dp"
  extra-large: "28dp"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "12dp"
  lg: "16dp"
  xl: "24dp"
  xxl: "32dp"
components:
  top-app-bar:
    backgroundColor: "{colors.page-linen}"
    textColor: "{colors.ink}"
    typography: "{typography.title-large}"
  message-card:
    backgroundColor: "{colors.music-stand}"
    textColor: "{colors.ink}"
    typography: "{typography.body-medium}"
    rounded: "{rounded.medium}"
    padding: "{spacing.lg}"
  search-field:
    textColor: "{colors.ink}"
    typography: "{typography.body-large}"
    rounded: "{rounded.extra-small}"
    height: "56dp"
  chart-view:
    backgroundColor: "{colors.chart-night-background}"
    textColor: "{colors.chart-night-foreground}"
    typography: "{typography.chart}"
    padding: "{spacing.lg}"
  chord-popup:
    backgroundColor: "{colors.page-linen}"
    textColor: "{colors.ink}"
    typography: "{typography.title-large}"
    rounded: "{rounded.medium}"
    padding: "{spacing.lg}"
    width: "280dp"
  dialog:
    typography: "{typography.body-medium}"
    rounded: "{rounded.extra-large}"
    padding: "{spacing.xl}"
  text-button:
    textColor: "{colors.songbook-plum}"
    typography: "{typography.label-large}"
  settings-row:
    backgroundColor: "{colors.page-linen}"
    textColor: "{colors.ink}"
    typography: "{typography.body-large}"
    padding: "{spacing.lg}"
---

# Design System: Chord Reader

## Overview

**Creative North Star: "The Songbook"**

Chord Reader is a calm, functional, legible Material 3 songbook. The chord chart is the page: when a song is open, the reading view takes the full area and the app chrome recedes to a single top app bar. Everything else borrows stock Material 3 idioms rather than inventing a skin, so the only expressive surface is the chart text itself — monospace, user-sized, with colored underlined chord links that open fingering diagrams.

The interface is quiet by design: tonal surfaces on the Material baseline purple palette, no ornament unrelated to reading or navigation, and transient surfaces lifted only when they interrupt the chart (dialogs, the chord fingering popup, blocking progress). Confirmed anti-references: iOS/Cupertino styling, flashy gradients or marketing-page ornament, cluttered dashboards competing with the chart, and per-screen color overrides outside Material color roles and the three established chart reading schemes.

**Key Characteristics:**

- Chart-first reading surface: full-area monospace text on its own selected background, with colored underlined chord links.
- Stock Material 3 structure and controls: `TopAppBar`, `OutlinedTextField`, `AssistChip`, `AlertDialog`, `Slider`, `ListItem`, `RadioButton`, `Checkbox`, `DropdownMenu`.
- Mostly flat tonal layering; shadows and tonal elevation are reserved for transient surfaces.
- Material baseline purple light/dark schemes plus three user-selectable chart reading schemes (Dark, Light, Android).
- Sparse utilitarian chrome: one top bar with an overflow menu, 16dp gutters, no persistent sidebars or extra toolbars.

## Colors

Quiet Material baseline purple; in the reading view the chart's link color is the only saturated accent.

### Primary

- **Songbook Plum** (#6750A4) and its dark-mode counterpart **Lavender Ink** (#D0BCFF): M3 primary role; section headers, About links, focused controls, and text-button labels in light mode.
- **On-Primary White** (#FFFFFF) on Songbook Plum; **On-Lavender** (#381E72) on Lavender Ink.
- **Plum Mist** (#EADDFF): light primary container and dark on-primary-container.
- **Plum Deep** (#4F378B): dark primary container.
- **Plum Night** (#21005D): on-primary-container in light mode.

### Secondary

- **Muted Violet** (#625B71) light / **Lavender Gray** (#CCC2DC) dark; **On-Muted-Violet** (#FFFFFF) / **On-Lavender-Gray** (#332D41). Part of the M3 scheme; not explicitly referenced by Compose screens.

### Neutral

- **Page Linen** (#FFFBFE) light surface/background; **Night Page** (#141218) dark surface/background.
- **Ink** (#1C1B1F) light on-surface/on-background; **Night Ink** (#E6E0E9) dark on-surface/on-background.
- **Music Stand** (#F3EDF7) light surface-variant; **Night Music Stand** (#2B2930) dark surface-variant — used by the message card.
- **Slate Ink** (#49454F) light on-surface-variant; **Night Slate** (#CAC4D0) dark on-surface-variant — supporting text and fingering text.
- **Outline Mist** (#CAC4D0) light outline; **Outline Night** (#49454F) dark outline — field borders, dividers, About horizontal rules.

### Chart Reading Schemes

Three explicit schemes, chosen in Settings and applied only to the chart reading surface:

- **Dark**: background `#121212`, foreground `#E6E1E5`, chord links `#8AB4F8`.
- **Light**: background `#FFFBFE`, foreground `#1C1B1F`, chord links `#1A73E8`.
- **Android**: background `#F7FBF2`, foreground `#1A1C18`, chord links `#386A20`.

### Named Rules

**The Three Schemes Rule.** Chart reading colors come only from the selected chart scheme (Dark, Light, Android) or Material color roles; no ad-hoc hex values in screens and no fourth scheme.

**The Chord Is the Accent Rule.** In the reading view the chord link color is the only accent; every other mark stays foreground or background.

## Typography

**Display / Body / Label Fonts:** System Roboto through the Material 3 default type scale; no custom font files. The chart uses the system monospace family (`FontFamily.Monospace`).

The chart is the typographic centerpiece: monospace with user-selectable text size (12, 14, 16, 18, or 20sp; default 16sp), 1.4 line height, 16dp padding, and chords rendered in the active scheme's link color with underline. UI text uses only `MaterialTheme.typography` roles.

### Hierarchy

- **Chart** (monospace, 12–20sp user-selected, 1.4 line height): chord chart text and underlined, tappable chord links.
- **Title Large** (`titleLarge`, 22sp/28sp regular): chord name in the fingering popup.
- **Title Medium** (`titleMedium`, 16sp/24sp medium): progress dialog title and message info glyph.
- **Title Small** (`titleSmall`, 14sp/20sp medium): settings section headers (primary color) and transpose/capo slider labels.
- **Body Large** (`bodyLarge`, 16sp/24sp regular): selectable radio-list labels in settings dialogs.
- **Body Medium** (`bodyMedium`, 14sp/20sp regular): message card, chord popup fingering text (on-surface-variant), supporting text, and About HTML body (line-height 1.5).
- **Label Large** (`labelLarge`, 14sp/20sp medium): M3 text buttons and chip labels.

## Layout

Single-window `Scaffold` with a `TopAppBar` on every screen; content consumes Scaffold padding. The main screen has two modes: **Searching** (message card + search row + WebView, or centered message + search when the WebView is not yet visible) and **Viewing** (full-area chart view).

- 16dp horizontal gutters for the message card, search row, and chart text; 8dp vertical gaps around the message card; 4dp vertical padding on the search row.
- Chart text is full-bleed inside its surface with 16dp padding and vertical scroll; no card wrapper.
- Chord popup is a fixed 280dp-wide surface with 16dp padding, positioned below the tapped chord and clamped to window bounds; fingering text scrolls within a 160dp max height.
- Scrollable dialog bodies cap at 400dp height; chart confirmation text field is at least 160dp tall with 8–12 lines.
- Settings is a single `LazyColumn` of full-width `ListItem` rows under section headers, with 8dp-padded dividers; settings choice dialogs use 8dp vertical rows of radio options.
- Spacing rhythm: 4 / 8 / 12 / 16 / 24 / 32dp. No custom breakpoints or adaptive panes yet; phone-first single column.

## Elevation & Depth

Mostly flat, tonal layering. Persistent surfaces sit directly on the background or use surface-variant containers. Elevation and shadow appear only on transient surfaces that interrupt reading.

- Message card: flat surface-variant container, no shadow.
- Chord fingering popup: `Surface` with 6dp tonal elevation and 8dp shadow elevation.
- Blocking progress dialog: `Surface` with 6dp tonal elevation.
- Other dialogs use stock Material 3 `AlertDialog` defaults.

**Shadow Vocabulary**

- `chord-popup` — 6dp tonal elevation + 8dp shadow elevation; transient fingering surface.
- `progress-dialog` — 6dp tonal elevation; blocking loading surface.

### Named Rules

**The Transient Lift Rule.** Shadows and elevated tonal containers belong only to transient popups and dialogs; persistent surfaces stay flat.

## Shapes

Stock Material 3 shape scale from `MaterialTheme.shapes`: extra small 4dp, small 8dp, medium 12dp, large 16dp, extra large 28dp. The message card and chord popup use the medium (12dp) shape; alert dialogs use the extra-large (28dp) dialog shape. Text buttons are pill-shaped by Material 3 default, and the outlined search field uses the default outlined rounded rectangle. The chart reading surface is rectangular and unclipped.

Icons in Compose chrome are text glyphs (`⌕`, `⋮`, `←`, `▾`, `✓`, `ⓘ`) sized 22–24sp inside stock `IconButton`s rather than vector assets.

## Components

**Top App Bar.** Stock M3 `TopAppBar`. Main screen shows the app title on the left, a search glyph action while viewing a chart, and an overflow (`⋮`) menu containing Search, Transpose, Save, Edit, Stop, Refresh, Open File, Manage Saved Files, Settings, and About. A `HorizontalDivider` separates chart actions from library/navigation actions. Secondary screens show a back glyph (`←`) navigation icon. Disabled/contextual commands are omitted rather than shown disabled.

**Message Card.** Full-width tonal `Surface` in surface-variant with medium shape and 16dp padding, inset 16dp horizontally and 8dp vertically. Shows a 24dp circular progress indicator (2dp stroke) while loading or an info glyph, a 12dp gap, then `bodyMedium` message text. Clickable messages (chart ready / intro prompts) use the default ripple and fill the card.

**Search Row.** A single-line `OutlinedTextField` with placeholder "Enter song/artist name", leading search glyph, keyboard Search action, and a trailing search `IconButton` when text is non-empty. Suggestions open in a `DropdownMenu` below the field (up to 8 filtered queries, 90% width). Beneath it, an `AssistChip` labeled "Search with …" with a `▾` glyph opens an engine `DropdownMenu` (Google, DuckDuckGo, Bing, Brave) with a trailing `✓` on the current engine.

**Chart View (signature).** Full-area `Box` filled with the active chart scheme's background. A single monospace `Text` holds the chart with every chord span colored in the scheme's link color and underlined; text is 16dp padded, vertically scrollable, and sized 12–20sp from user preference (default 16sp, line-height 1.4). Tapping a chord opens the fingering popup anchored below the chord; popup position clamps inside window bounds.

**Chord Fingering Popup.** `Surface` 280dp wide with medium shape, 6dp tonal elevation, 8dp shadow elevation, and 16dp padding. Header is `titleLarge` with the printable chord name; an 8dp spacer separates it from `bodyMedium` fingerings in on-surface-variant, scrollable up to 160dp. Multiple fingerings are listed as "Var. N: …"; none shows "No guitar fingering available." Focusable popup dismisses on outside tap or Back.

**Dialogs.** Stock M3 `AlertDialog` with `TextButton` confirm/dismiss actions. Titles cover Intro, Confirm/Edit Chart, Save File, Overwrite File, Open File, Manage Saved Files, Delete Saved Files, Transpose, and Settings choices. Confirm/Edit Chart embeds a multiline `OutlinedTextField` (min 160dp, 8–12 lines). Open File lists selectable rows with `RadioButton` and a sort toggle button (A-Z / Date). Manage Saved Files lists `Checkbox` rows with a Delete All text button top-right. Transpose uses two `Slider`s (transpose −6..+6, capo 0..6) with a centered signed value readout. Blocking progress is a custom non-dismissible `Dialog` with a surface, 24dp padding, circular indicator, `titleMedium` title, and `bodyMedium` message.

**Settings List.** `LazyColumn` of full-width clickable `ListItem`s. Section headers ("Appearance", "Configuration") use `titleSmall` in primary color with 16dp start, 16dp top, 4dp bottom padding; a `HorizontalDivider` with 8dp vertical padding separates sections. Rows show a title and supporting current value; Reset Introduction has a trailing `Checkbox`. Choice dialogs use `RadioButton` rows; note naming rows pair a `bodyLarge` name with a `bodyMedium` on-surface-variant explanation.

**About.** WebView rendering raw HTML with injected CSS matching the theme: sans-serif system font, 1.5 line height, 8dp top / 16dp side / 24dp bottom padding, transparent background, on-surface text, primary links, outline horizontal rules. External http/mailto/market links leave the app; a circular progress indicator sits top-center with 32dp top padding while loading.

## Do's and Don'ts

### Do:

- **Do** use Material 3 components and `MaterialTheme.colorScheme`, `MaterialTheme.typography`, and `MaterialTheme.shapes` roles; brand colors enter only through the light/dark schemes in `ui/theme/Theme.kt`.
- **Do** keep the chart reading view as a full-bleed monospace surface with colored underlined chord spans, 16dp padding, 1.4 line height, and user-selected 12–20sp text.
- **Do** apply the chosen chart reading scheme only to the chart view; all other chrome stays on Material roles.
- **Do** keep persistent surfaces flat with tonal layering; reserve elevation and shadow for transient popups and dialogs (chord popup 6dp tonal + 8dp shadow; progress dialog 6dp tonal).
- **Do** rely on stock M3 touch targets (at least 48dp for `IconButton`s, `ListItem`s, chips, radios, checkboxes) and respect system Back and edge-to-edge insets.
- **Do** keep chord alignment monospace so chord links sit accurately above lyrics.

### Don't:

- **Don't** introduce iOS/Cupertino controls, bottom-only navigation ports, or off-spec dialogs.
- **Don't** add decorative gradients, neon, glassmorphism, or marketing ornament; don't revive the legacy orange/yellow selector colors or unused View-era drawables (`app_selector*`, `focused_shape`, `pressed_shape`).
- **Don't** use ad-hoc per-screen hex colors or add a fourth chart scheme.
- **Don't** replace the monospace chart with proportional text or remove chord underlines.
- **Don't** crowd the chart with persistent toolbars; commands live in the top bar overflow menu.
- **Don't** hard-code light-only or dark-only role colors in screens; use the theme's role tokens and the three chart schemes in `ColorScheme.java` / `colors.xml`.
