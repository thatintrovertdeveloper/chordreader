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

<!-- impeccable:design-map -->
Name: Chord Reader
Colors: primary: songbook-plum #6750A4; secondary: muted-violet #625B71; on-primary: on-plum #FFFFFF; primary-container: plum-mist #EADDFF; on-primary-container: plum-night #21005D (+25 more in the sidecar)
Fonts: monospace (chart); Roboto (title-large, title-medium, title-small, body-large, body-medium, label-large); sans-serif (about-body)
Type sizes: chart 16sp, title-large 22sp, title-medium 16sp, title-small 14sp, body-large 16sp, body-medium 14sp, label-large 14sp, about-body 16sp
Spacing: xs 4dp, sm 8dp, md 12dp, lg 16dp, xl 24dp, xxl 32dp
Radius: extra-small 4dp, small 8dp, medium 12dp, large 16dp, extra-large 28dp
North Star: "The Songbook"
Rules:
- The Three Schemes Rule. Chart reading colors come only from the selected chart scheme (Dark, Light, Android) or Material color roles; no ad-hoc hex values in screens and no fourth scheme.
- The Chord Is the Accent Rule. In the reading view the chord link color is the only accent; every other mark stays foreground or background.
- The Transient Lift Rule. Shadows and elevated tonal containers belong only to transient popups and dialogs; persistent surfaces stay flat.
Don't:
- Don't introduce iOS/Cupertino controls, bottom-only navigation ports, or off-spec dialogs.
- Don't add decorative gradients, neon, glassmorphism, or marketing ornament; don't revive the legacy orange/yellow selector colors or unused View-era drawables (`app_selector*`, `focused_shape`, `pressed_shape`).
- Don't use ad-hoc per-screen hex colors or add a fourth chart scheme.
- Don't replace the monospace chart with proportional text or remove chord underlines.
- Don't crowd the chart with persistent toolbars; commands live in the top bar overflow menu.
- Don't hard-code light-only or dark-only role colors in screens; use the theme's role tokens and the three chart schemes in `ColorScheme.java` / `colors.xml`.
Do:
- Do use Material 3 components and `MaterialTheme.colorScheme`, `MaterialTheme.typography`, and `MaterialTheme.shapes` roles; brand colors enter only through the light/dark schemes in `ChordReader/src/main/java/com/rotsenacob/materialchordreader/ui/theme/Theme.kt`.
- Do keep the chart reading view as a full-bleed monospace surface with colored underlined chord spans, 16dp padding, 1.4 line height, and user-selected 12–20sp text.
- Do apply the chosen chart reading scheme only to the chart view; all other chrome stays on Material roles.
- (+3 more)
Components (9): Top App Bar, Message Card, Search Field, Search Engine Menu, Chart Reading Surface, Chord Fingering Popup, Alert Dialog, Settings Row, Text Button
Map: ChordReader/src/main/java/com/rotsenacob/materialchordreader/ui/theme/Theme.kt
Full: .impeccable/design-full.md (read a section when you need its detail)
