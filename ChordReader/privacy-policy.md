# Chord Reader Privacy Policy

Effective date: 2026-12-17

This policy applies to Chord Reader for Android. In this policy, "we" means the project maintainer published under the GitHub account `thatintrovertdeveloper`.

Chord Reader finds chord charts on the web, extracts them on your device, highlights the chords, and lets you transpose, apply a capo, and save charts for offline use.

## Information the app handles

### Search queries you enter

When you tap **Search**, the app adds the word `chords` to the text you entered and opens a URL on the search engine you selected: Google, DuckDuckGo, Bing, or Brave. That search engine receives your query and ordinary web-request information such as your IP address and user agent. The app does not send your query to a server that we operate, and it does not use queries for advertising.

The selected search engine's privacy policy governs its handling of the request:

- [Google Privacy Policy](https://policies.google.com/privacy)
- [DuckDuckGo Privacy Policy](https://duckduckgo.com/privacy)
- [Microsoft Privacy Statement](https://www.microsoft.com/en-us/privacy/privacystatement)
- [Brave Privacy Policy](https://brave.com/privacy/)

### Third-party web pages

Search results and chord-chart sites open inside the app's WebView. Those sites may set cookies or local storage under their own privacy policies. Chord Reader does not read, upload, or share those cookies with us.

### Saved charts and app settings

Saved chart text is stored in app-private internal storage. Transpose/capo values and your recent search queries are stored in a local SQLite database. Settings such as text size, theme, note naming, and selected search engine are stored in local preferences. None of this data is uploaded.

Saved chart files are included in Android cloud backup and device-to-device transfer when you have those Android features enabled. The SQLite database and preferences are not included by the app's backup rules.

## What the app does not do

- No account, sign-in, or user profile
- No analytics, advertising, crash-reporting, or data-collection SDK
- No in-app purchases, subscriptions, or payment processing
- No user-generated content posting
- No access to contacts, camera, microphone, location, call logs, SMS, or device identifiers
- No sale or sharing of personal information for advertising

The manifest declares only `INTERNET` and `WAKE_LOCK`. `WAKE_LOCK` keeps the screen on while you read a chart.

## Your choices

- Choose which search engine receives your query from the search-bar menu.
- Delete saved charts from the app's **Manage Files** screen.
- Remove all local data, including search history, by clearing the app's storage in Android Settings.
- Saved charts work offline; web search requires an internet connection.

## Children

Chord Reader is not directed to children under 13 and does not knowingly collect personal information from them.

## Contact

Questions about this policy can be filed as an issue at [github.com/thatintrovertdeveloper/chordreader/issues](https://github.com/thatintrovertdeveloper/chordreader/issues).

## Changes

We may update this policy when the app's behavior changes. The effective date at the top identifies the current version.
