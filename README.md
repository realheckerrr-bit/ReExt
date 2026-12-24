<p align="center">
  <img src="TMessagesProj/src/main/res-appicons/mipmap-xxxhdpi/ic_launcher.webp" width="96" alt="Re:Ext">
</p>

<h1 align="center">Re:Ext</h1>

<p align="center">
  A third-party Telegram client for Android: <a href="https://github.com/exteraSquad/exteraGram">exteraGram</a> 13.2.2
  with the classic exteraGram 9.6.6 flat interface restored.
</p>

<p align="center">
  <a href="https://t.me/exteraGram"><img src="https://img.shields.io/badge/Channel-Telegram-blue.svg" alt="Channel"></a>
  <a href="https://t.me/exteraChat"><img src="https://img.shields.io/badge/Chat-Telegram-blue.svg" alt="Chat"></a>
  <a href="https://t.me/exteraReleases"><img src="https://img.shields.io/badge/Download-Telegram-blue.svg" alt="Download"></a>
  <a href="https://crowdin.com/project/exteralocales"><img src="https://img.shields.io/badge/Translate-Crowdin-green.svg" alt="Translate"></a>
  <a href="https://github.com/realheckerrr-bit/ReExt"><img src="https://img.shields.io/badge/Releases-GitHub-lightgrey.svg" alt="Releases"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-orange.svg" alt="License"></a>
</p>

## What it adds

- Plugins written in Python that can hook into the app, with their own settings and an SDK
  ([`plugins-pysdk`](plugins-pysdk/README.md)).
- A long list of interface and chat options that the official client does not have.

Releases are published on GitHub: <https://github.com/realheckerrr-bit/ReExt> (also on [@exteraReleases](https://t.me/exteraReleases)).

## Status

This README is a handover for the next agent. The full handover is [REEXT9.md](REEXT9.md).

- Branch: `reext-13.2.2-ui`
- HEAD: docs refresh on top of `4689d06c` (`Merge pull request #3`, audio cuts); agent branches
  `reext-13.2.2-ui-agent1`, `-agent2`, `-agent3` are pushed and merged via PRs #3, #2, #1.
- CI: `.github/workflows/build-reext9-1322.yml` builds on every push to the branch (docs-only pushes are skipped) and publishes a GitHub release. The build step passes `GH_TOKEN` (from `github.token`) so the plugin-analyzer download can authenticate.
- Concurrency group `reext9-1322-<ref>` cancels in-progress runs when a newer push arrives.
- Last fully green run: run `51393808392` on `1d893ca1`; latest published release is
  **`v13.2.2-reext-22`** (Build #22).
- Current build: run **`51590240786`** on `4689d06c` (merged classic batch + PRs #1-#3) — tracked
  in issue #19. Merging further PRs cancels older in-progress runs by design.
- Known remaining tasks are tracked as GitHub issues #5-#19 and in [REEXT9.md](REEXT9.md).

## In-app updater

The app updates itself from the developer's GitHub releases (repo `realheckerrr-bit/ReExt`):

- Release lookup: `https://api.github.com/repos/realheckerrr-bit/ReExt/releases/latest`
- Releases page: `https://github.com/realheckerrr-bit/ReExt/releases`
- The CI workflow (`.github/workflows/build-reext9-1322.yml`) publishes, on every build, a release with
  tag `v13.2.2-reext-<run_number>` and name `Re:Ext v13.2.2 (Build #<n>)`, attaching the built APKs
  (files `TMessagesProj/build/outputs/apk/**/*.apk`).
- All builds share `versionName` 13.2.2, so newer builds are detected via the tag build number and the
  GitHub `published_at` time.
- App side: `com.exteragram.messenger.updater.GithubUpdater` fetches the latest release on a background
  thread, parses the version/build from the tag (`v<version>-reext-<build>`), and picks the APK asset
  matching one of the device's supported ABIs (`Build.SUPPORTED_ABIS`), falling back to the largest
  `.apk`.
- Newer detection: versionName semver-style first; if equal, a build installed through the updater
  (prefs `reext_updater`: `downloaded_build`, `downloaded_at`) wins via build number; otherwise the
  GitHub `published_at` is compared with the installed package's `lastUpdateTime`.
- Download: HTTP via `HttpURLConnection` with progress and cancel support; the APK is saved under
  `getExternalFilesDir("updates")` with the tag prefix to avoid stale asset collisions.
- `UpdateAppAlertDialog` gained a constructor taking `GithubUpdater.ReleaseInfo`. The done button shows
  "Download Now"/"Update Now" and switches to "Downloading N%..." while downloading. On completion the
  build is marked downloaded (`GithubUpdater.markBuildDownloaded`) and the APK is installed via the
  new `UpdaterUtils.installUpdate(Activity, File)` overload (standard install dialog/PackageInstaller
  flow). Dismissing the sheet cancels the download.
- `LaunchActivity.checkAppUpdate` now uses the GitHub flow; the 30-minute / 1-hour throttling is
  preserved. The legacy Telegram-channel check is kept as `checkAppUpdateOld`.
- Preferences screen: the Links section gained a "Check app update" row that forces an update check.

## Classic 9.6.6 UI restoration

The base is exteraGram 13.2.2; the flat 9.6.6 look is restored progressively, cut by cut, from the
forkgram-classic reference (https://github.com/forkgram/forkgram-classic). forkgram's cut list is in
`classic/MODERN_UI_CUTS.md`, `classic/DESIGN_FROZEN.txt` and `classic/PHASE2_BACKLOG.md` in that repo.

### Appearance defaults (9.6.6 look by default)

| Pref | Default |
|---|---|
| `iconPack` | `SOLAR` |
| `sectionRadius` | `0f` |
| `newLoadingStyle` | `false` |
| `newSliderStyle` | `false` |
| `gooeyAvatarAnimation` | `false` |
| `transitionAnimation` | `DEFAULT` |
| `glassOutlineStyle` | `HIDDEN` |
| `headerBlurStyle` | `DEFAULT` |
| `navigationDrawer` | `true` |
| `senderMiniAvatars` | `false` |
| `stickerSize` | `14.0f` |
| chat blur / liquid glass | off (`LiteMode` flags) |

### Applied cuts

- Flat chat header + classic header text metrics when glass is off.
- Flat blurred panels + flat bar fallback inside `ActionBar.setupGlass`.
- Squared popup corners.
- Flat folder tabs / suggestions bar; settings rows edge-to-edge.
- Top panel strip flattened + reply preview colours.
- Glass overflow menu removed.
- Drawer panel edges squared (rounding 0).
- 12dp bottom-sheet corners (restored from the 9.6.6 PNG assets) + flattened sheet input bars.
- Emoji panel gated to classic when glass is off.
- Classic 42dp profile header + gradient re-centred.
- Lock keypad restored (classic `#134`).
- Profile margins, media tabs, attach picker, blur scrim.
- `BottomSheetTabs` opaque fill + dp(10) tab corners; AutoDeleteMessagesActivity flat list + info cell;
  AboutLinkCell insets; AvatarDrawable profile back colour; PagerSlidingTabStrip 6dp classic pill;
  SenderSelectView round radius; GroupCreateFinalActivity flat header, 64dp avatar/geometries, zero sections.
- ChatEditActivity full conversion (#27) + AutoDeleteMessagesActivity flat list with manual header.
- Branding: Re:Ext in all locales, badge "Developer of Re:Ext", app id `com.reext.messenger`,
  version 13.2.2 / code 7303 (+ abi), APK naming `ReExt-<version>-...`.
- Classic batch `f1cde55a`: flat headers injected into ~60 activities via `BaseFragment` /
  `SimpleActionBar` / `ThemeBind`; `DialogsActivity` / `DialogsAdapter`, `DialogCell`,
  `CallLogActivity`, `ChannelAdminLogActivity`, `ManageLinksActivity`, `TwoStepVerificationActivity`,
  `SharedMediaLayout` (#25/#35/#42), `TopicsTabsView` (#34/#102), `FilterTabsView` (#79),
  `CaptionPhotoViewer` (#24), `PollVotesAlert` (#39), `PeerStoriesView` (#37),
  `DialogStoriesCell` (#80 partial), `Theme` (#112/#116), `LiteMode` (#107), `RecyclerListView`
  section radius 0, `SettingsActivity`, `PostsSearchContainer`.
- Settings cleanup (`f1cde55a`): removed the exteraCommunity card and community/channel/forum entries
  from `MainPreferencesActivity`, and the Support banner / Boosty / keeper / wallet / donate rows from
  `OtherPreferencesActivity`; underlying sheet classes kept for other entry points.
- Agent PR #2 (`b9aa701d`): `PhotoViewer` #24/#99/#123 plus new `PhotoViewerBlurDrawable`
  (classic mute chip, 48dp send button, flat editor toolbar, no liquid-glass skins, keyboard
  geometry, video control visibility).
- Agent PR #1 (`80d2040a`): `DialogStoriesCell` remaining #80/#82/#87, `AlertsCreator` classic inline
  `OpenUrlAlert2` dialog (#63), `SharedPhotoVideoCell2` #60 comment alignment.
- Agent PR #3 (`13e98e49`): `AudioPlayerAlert` (#120) and `ChatAttachAlertAudioLayout` (#119)
  classic audio UI — player panel height, my-list delete/unsave, `TL_getSavedMusic` retry, flat 56dp
  search bar with opaque backdrop/hairline, auto-refresh menu off by default, no embedded cover parsing.

### Remaining classic cuts

Known remaining work is tracked in GitHub issues #7-#17 (classic cuts + PhotoViewer follow-ups) and
#18 (device QA). Highlights:

- `ProfileActivity`, `DialogsActivity` and `ChatActivity` remaining clusters (glass remnants, header
  metrics, section handling).
- Remaining forkgram diffs across `ActionBar` components, attachment/picker layouts, `Components`,
  `Cells`, `Business` screens, settings/auxiliary activities, and stories/recorder.
- `PhotoViewer` skipped hunks (send icon compatibility, sticker-mode overload follow-up).
- Device visual QA and over-the-top update check (CI verifies compilation only).

The full per-file cut list and architecture constraints are in REEXT9.md.

### Constraints and deliberate deviations

- **Plugins reflection constraint**: the Python plugins engine resolves Java methods by reflection at
  runtime. Whole-file pinning (checking files out at the 12.1.1 baseline) is impossible: it would
  delete methods plugins look up by name. Every classic cut must be surgical, in place, and preserve
  method signatures.
- **`ChatMessageCell` is out of scope.** forkgram's own notes say classic keeps it un-pinned; the
  classic bubble look comes from the surrounding chrome. Do not spend effort reverting the bubble
  layer.
- **Glass colour tokens are not mass-swapped.** `Theme.fallbackKeys` maps `key_glass_*` tokens to
  standard keys; do not "clean up" those tokens.
- **Deliberate deviations** (measured, not restored):
  - `avatarCorners = 28f` (9.6.6 used 30; 28 on a 56dp avatar is already a full circle).
  - The pinned bar keeps a hard 1px divider where 9.6.6 had a ~2dp soft gradient.
  - `RecyclerListView.setSections()` uses padding 0 and `sectionRadius` defaults to 0.
  - `SimpleActionBar` has no forkgram `useClassicStyle`/`classicSolidHeader`; manual classic headers
    use `ThemeBind.backgroundColor(..., windowBackgroundGray)`.
  - Where forkgram files derive from the older 12.1.1 base, edits are adapted visually to our 13.2.2
    code instead of copying files wholesale.

## Editions

| Flavor | What is inside                                              | ABIs                                  |
|--------|-------------------------------------------------------------|---------------------------------------|
| `full` | Everything, including the Python runtime and plugins        | `armeabi-v7a`, `arm64-v8a`            |
| `lite` | The same client without Python, plugins and method hooking  | `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64` |

The second flavor dimension picks the ABI: `armv7`, `arm64`, `x86`, `x64`, or `afat` for a universal
ARM build. `beta` is a universal ARM build with beta naming.

## Building

### Requirements

- Android Studio with support for Android Gradle Plugin 9.1, or just JDK 17 and the command line
- Android SDK 36 and NDK 29.0.14206865
- Python 3.11 for the `full` flavor, on `PATH` as `python3.11` or set as `python.build` in
  `local.properties`

### Steps

1. Clone the repository with its submodules:
   ```bash
   git clone --recursive --shallow-submodules https://github.com/realheckerrr-bit/ReExt.git
   ```
   If you cloned without `--recursive`:
   ```bash
   git submodule update --init --recursive --depth=1
   ```
2. Create a file named `API_KEYS` in the repository root:
   ```bash
   APP_ID = 123456
   APP_HASH = "abcdef0123456789abcdef0123456789"
   MAPS_V2_API = your-google-maps-key
   
   SIGNING_KEY_PASSWORD = key-password
   SIGNING_KEY_ALIAS = key-alias
   SIGNING_KEY_STORE_PASSWORD = keystore-password
   ```
   Get your own `APP_ID` and `APP_HASH` at <https://core.telegram.org/api/obtaining_api_id> and a
   Maps key in the [Google Cloud console](https://console.cloud.com/google/maps-apis/credentials).
   Do not ship builds with someone else's keys.
3. [Generate a signing key](https://developer.android.com/studio/publish/app-signing#generate-key)
   and save the keystore as `TMessagesProj/config/exteraGram.jks`. Debug builds are signed with it
   too.
4. Build:
   ```bash
   ./gradlew :TMessagesProj:assembleFullArm64Debug
   ```
   The APK appears in `TMessagesProj/build/outputs/apk/`. Other variants follow the same pattern:
   `assembleLiteArm64Release`, `assembleFullAfatRelease`, `assembleFullBetaDebug`.

A `full` build compiles the plugins SDK from `plugins-pysdk/` and downloads a prebuilt plugin
analyzer from GitHub; the analyzer is cached in `Tools/temp` for offline builds.

## Translations

Telegram's own strings come from the
[official translations](https://translations.telegram.org/en/android/). Strings that exist only in
exteraGram are translated on [Crowdin](https://crowdin.com/project/exteralocales).

## Credits

- [Telegram for Android](https://github.com/DrKLO/Telegram) — the official client
- [exteraGram](https://github.com/exteraSquad/exteraGram) — the base client (13.2.2) and all its features
- [Forkgram Classic](https://github.com/forkgram/forkgram-classic) — the classic UI patches adapted for the flat 9.6.6 look
- [Catogram](https://github.com/Catogram/Catogram)
- [Nekogram](https://gitlab.com/Nekogram/Nekogram)
- [OwlGram](https://github.com/OwlGramDev/OwlGram)

## Developer

Re:Ext developer ID: `6835761412`

Custom emoji IDs (document IDs) are Telegram `document_id`s, e.g. the DEV badge uses `5359407509327085568L`.
These can be obtained via:
- Telegram Bot API `getCustomEmojiStickers`
- Message entities with `document_id` field
- Plugins such as `AnimatedEmojiSpan`/`AnimatedEmojiDrawable.getDocumentId()`
- Copying the emoji link/id from any message containing a custom emoji

## License

[GNU General Public License v3.0 or later](LICENSE), with
[additional terms](ADDITIONAL_TERMS.md) about attribution and the use of the exteraGram name and logo.
