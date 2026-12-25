# What's new since v1.0 (draft for v2.0)

> **Draft.** v2.0 has not been released. The current release is v1.17.0 (December 23, 2026), and everything under "What's new" is already in it. This file is written by hand. The release workflow writes [CHANGELOG.md](CHANGELOG.md), so don't edit that one.

v1.0.0 came out on October 4, 2026 with one patch, Disable ads for Cinevi. v1.17.0 has 223 patches: 222 for 13 apps, and one that works on any app.

## Supported versions

| App | Patches | Versions |
|-----|:-------:|----------|
| TikTok | 172 | All of them: 48.3.2, 48.1.3, 48.0.2. 60 of them also support 47.6.3, 47.4.3 and 47.2.41 |
| Simple Time Tracker | 14 | 1.62, 1.60 |
| Tasks.org | 8 | 15.14.1 |
| The Battle Cats (EN) | 8 | 15.7.0 (experimental) |
| Conexión Lince UVM | 7 | 1.0.63 |
| Cinevi | 3 | 4.0.0 |
| Threads | 2 | 382.0.0.51.85 (experimental) |
| Etar | 2 | 1.0.59 (experimental) |
| Loop Habit Tracker | 2 | 2.3.2 (experimental) |
| Sticker.ly | 1 | 3.43.0 |
| Mercado Libre | 1 | 10.391.1 (experimental) |
| Wattpad | 1 | 11.28.1 (experimental) |
| Iris Gallery | 1 | 0.8.0 |
| Any app | 1 | Any |

"Supported" means the patch declares that version. It does not mean every patch was tried on a phone; see the checklist at the end.

## What's new

### TikTok (since v1.6.0)

Many of these start off. Turn them on inside TikTok, in Erudite settings or Hushfeed settings.

- **Settings:** the patches have their own settings inside TikTok, styled to match the app. They are sorted into six menus with submenus and icons, and you can search every setting from the main screen.
- **Feed:** filter out ads, Shop items, livestreams, stories and photo posts. Hide AI content, videos you've already seen, and the buttons and overlays you don't use. Block an author or mark a video "not interested" in one tap.
- **Playback:** choose the video quality and speed, keep playing in the background or in a small window, resume where you left off, advance automatically, and stop videos from looping.
- **Gestures:** choose what a double tap, a long press and a left swipe do.
- **Downloads:** save videos without the watermark, pick the quality, and save full-size photos and comment stickers.
- **Collections and favorites:** search, sort and pin collections, give them your own covers, and see how many videos each one has. Download or export a collection. Scan your favorites to export them, find duplicates and remove unavailable videos. Favorites that TikTok refuses for going too fast can be queued and retried.
- **Search bars:** for liked videos, favorite playlists, the videos in a collection, the collection picker, and the Activity and New followers lists in the Inbox.
- **Comments:** hide comments by word or account, sort and translate them, copy only the text, create stickers and keep your recent ones.
- **Inbox:** hide rows you don't use, group likes by comment, split the Activity list, and keep messages that the other person unsends.
- **Privacy:** ghost mode, no read receipts, app lock, cleaner share links, less telemetry, and empty answers when TikTok asks for your contacts, location or installed apps.
- **Look:** AMOLED dark theme, accent color, system font, interface scale, text sizes, and your own app name and icon.
- **App size:** optional patches remove unused languages, voice tools, creation tools and LIVE extras.
- **Account:** fixes for Google and Spotify sign-in in the patched app, and bulk cleanup of reposts, likes, favorites and comments.

### Simple Time Tracker (since v1.5.0)

- Material You colors for the app, dialogs, charts, notifications and widgets, with Material 3 bottom sheets and a navigation pill.
- AMOLED dark theme, true activity colors, and readable text on bright cards.
- Your own icons (XML, SVG, PNG or WebP) with search, your own font, more colors to pick from, and your phone's emojis.
- A Morphe row in Settings to turn the theme patches on and off.

### Tasks.org (new in v1.17.0)

- Material 3 Expressive and a pure black AMOLED theme.
- Your own font, app name and launcher icon, and an option to install it beside the store app.
- Hides the upgrade card, the donate banner and the "What's new" banner. Paid features stay locked.

### The Battle Cats (since v1.13.0)

- Ad blocker, a stat inspector for cats, enemies and stages, and +10 and MAX upgrade buttons.
- Bulk Normal Ticket rolls, a battle HUD, deck screenshots and named deck notes.
- Your own Officers' Club card, startup logo and music.

### Conexión Lince UVM (since v1.7.0)

- AMOLED dark theme, with the ID QR code still readable in dark mode.
- Keeps you signed in, allows screenshots, and hides survey pop-ups and the forced update.
- Skips the splash animation and screen transitions.

### Cinevi

- Disable ads was the first patch, in v1.0.0. Since then: your own loading video (v1.3.0) and a purple theme (v1.8.0).

### Smaller sets

- **Threads:** hide ads, and share links without tracking parameters.
- **Mercado Libre and Wattpad:** share links without tracking parameters.
- **Etar:** rounded event chips and your own font.
- **Loop Habit Tracker:** Material You and rounded cards.
- **Sticker.ly:** AMOLED theme.
- **Iris Gallery:** move items to Samsung Secure Folder.
- **Any app:** a universal AMOLED dark theme.

## Breaking or removed

Nothing has been removed for v2.0 yet.

- **Decided:** the three published Cinevi patches (Disable ads, Custom loading video and Purple theme) stay.
- **Pending the owner's decision:** the other drop candidates in [AUDIT_V2.md](AUDIT_V2.md). Once they are decided, list here each removed patch or app version, why it went, and what to use instead.

Changes already made during v1.x:

- Sticker.ly moved from 3.37.0 to 3.43.0 in v1.13.0. The current patch no longer lists 3.37.0.
- In v1.9.1, the TikTok patches "Liked videos search" and "Favorite playlists search" became "Liked videos search V1" and "Favorite playlists search V1". "Liked videos search V2" is a separate, experimental patch.

## How 2.0.0 gets cut

semantic-release picks the version from the commits since the last tag. Editing a version number by hand, or merging this file, does not produce 2.0.0.

With `.releaserc` as it is now:

| Commit | Release |
|--------|---------|
| Any type with a `BREAKING CHANGE:` footer | Major (2.0.0) |
| `feat: ...` | Minor (1.18.0) |
| `fix:`, `perf:` or `bump:` | Patch (1.17.1) |
| `docs:`, `chore:`, `ci:` or `refactor:`, without a footer | None |
| `feat!: ...` without a footer | None. The default commit parser doesn't read the `!` |

The first row works because of the first entry in `releaseRules`:

```json
{ "breaking": true, "release": "major" }
```

Without it, a `feat:` or `fix:` commit with the footer only gave a minor or patch release. The rule has to be on the branch being released.

The rule does not cut 2.0.0 by itself. A commit still needs the footer, written like this:

```text
feat(scope): what changed

BREAKING CHANGE: what no longer works, and what to use instead
```

On `dev` that commit gives `v2.0.0-dev.1`; merging `dev` into `main` gives `v2.0.0`. Merge without squashing, or keep the footer in the squashed message. Don't start a line with `BREAKING CHANGE` in any other commit message, because the parser would count it.

The release types were checked by running the analyzer version in `package-lock.json` (`@semantic-release/commit-analyzer` 13.0.1) on sample messages with the rules in `.releaserc`. The version numbers and the `dev` and `main` steps were not: no release or dry run was done.

## Before releasing v2.0

- [ ] Decide on the remaining drop candidates in [AUDIT_V2.md](AUDIT_V2.md) and fill in "Breaking or removed".
- [x] Add the breaking rule to `.releaserc`.
- [ ] Check the version with a semantic-release dry run.
- [ ] Bring [TESTING.md](TESTING.md) up to date. It has no Tasks.org section and still lists TikTok 48.1.3 as the newest version.
- [ ] Test on a phone. None of the boxes in TESTING.md are ticked, and the development notes say several TikTok features were only checked by applying the patch and reading the bytecode.
  - [ ] Each app installs, opens and signs in after patching.
  - [ ] TikTok 48.3.2: the settings open, search finds a setting, and the feed, comments, Inbox, collections and downloads work.
  - [ ] One 47.x build of TikTok, if those versions stay.
  - [ ] Patches that change account data (Account cleanup, Remove unavailable favorites) on a spare account first.
  - [ ] Every version marked experimental: confirm it and remove the mark, or leave it.
- [ ] Check that the release on `dev` builds, and install its `.mpp` through Morphe.
- [ ] Update this file for anything that changed, and remove the draft notice.
