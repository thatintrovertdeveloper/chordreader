# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

Guitarists and singers who use chord charts on a phone or tablet while practicing, rehearsing, or performing, and need the song in their vocal range.

## Product Purpose

Fetch chord charts and tablatures from the web, save them, and display them as an easy-to-read chart with every chord highlighted. Users can transpose up or down in half-steps and apply a capo to fit a song to their vocal range. Success means a player can go from a web search to a clean, readable, correctly keyed chart in a few steps and keep it on the device.

## Positioning

Pulls chord charts from web search results inside the app, extracts a clean readable chart, highlights every chord, and lets the user transpose, capo, and save it offline. Extraction is heuristic rather than site-specific, so the user always reviews the text before confirming. Neighboring chord-chart apps either present raw web pages or act as static lyric/chord libraries; Chord Reader's mechanism is in-app fetch plus extraction plus key adjustment.

## Operating Context

Used on Android phones and tablets during practice, rehearsal, and performance, often in places where browsing the web is inconvenient. Workflow: search the web from the app (in-app WebView with a chosen search engine), identify the site, extract the chart, confirm or edit extracted text in a dialog, then read the chart with chord highlighting, open fingering diagrams from any chord, adjust transpose/capo, and save the result for later. Saved charts are managed in-app (open, edit, sort, delete).

## Capabilities and Constraints

- Native Android app: single module, minSdk 23, targetSdk 36.
- Kotlin + Jetpack Compose + Material 3 UI; chord parsing, domain model, persistence, and file helpers remain Java. No DI framework; do not add dependencies casually.
- Search engines selectable: Google, DuckDuckGo, Bing, Brave.
- Extraction is heuristic and can be brittle; chordie.com gets limited site-specific handling, and all other sites fall back to heuristics with a user-confirmed editable text dialog.
- Chord parsing happens on a background thread and produces highlighted, tappable chord ranges. Chords open a fingering popup with multiple variations.
- Transpose (half-steps) and capo are per-chart and persisted with the saved chart.
- Saved charts live in app-private internal storage (`getFilesDir()/chord_reader`); legacy external-files charts are migrated once, and public-storage paths are not used.
- Settings: text size (XS–XL), color scheme (Dark, Light, Android), note naming (English A/B/C, Northern European A/H/C, Southern European Do/Re/Mi), search engine, reset introduction.
- Free and open source, no ads. Fork lineage: Nolan Lawson's original ChordReader, then Marcel Klehr's fork, updated for current Android versions. License WTFPL.
- Terminology in the product: chord chart, tablature, transpose, capo, note naming, fingering, variation, saved files.

## Brand Commitments

- Name: Chord Reader.
- Free software, open source, no ads; attribution to original authors is expected.
- Repo voice is plain and utilitarian; existing About/changelog credits are preserved.

## Evidence on Hand

- Source code under `ChordReader/src/main/java/com/rotsenacob/materialchordreader/` and resources under `ChordReader/src/main/res/`.
- `README.md` — product description, build/run instructions, credits, license.
- `ChordReader/src/main/res/raw/about_body.htm` — original credits and changelog.
- Unit tests under `ChordReader/src/test/java/` covering chord regex parsing and note naming.
- No user research, testimonials, screenshots, or marketing assets are in the repo; do not fabricate them.

## Product Principles

1. Minimize steps from a web page to a clean, readable chart; extraction and confirmation stay forgiving and editable.
2. Chords are the visual anchor: every chord is highlighted, tappable, and linked to fingerings.
3. Fit the player's voice: transpose and capo are first-class, non-destructive, and saved with the chart.
4. Work offline on device: saved charts and their settings survive without network access.
5. Stay free, open, and dependency-light; preserve existing Java core behavior and brittle site extraction rather than widening scope.
