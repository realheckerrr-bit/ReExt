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
- HEAD: merge of PR #96 (classic flat scroll layouts for ChatEditType, ProxySettings and LinkEdit,
  issue #94, `b2679a7b`) on top of PR #95 (collapsed bio bottom fade, issue #93, `c77b49bb`), PR #91
  (Members tab in-place row refresh, issue #90, `66bc3faa`), docs PR #89 (`22eee0a8`), and PR #88
  (classic attach bottom strip, issue #82, `312e5cce`) on top of PR #86 (classic archive pull
  refresh, issue #85, `17f0075f`), PR #87 (updater installer crash fix, `937d0cc8`), PR #84 (classic
  location attach strip inset, issue #83, `31676147`), PR #80 (classic 42dp side controls, final #45
  slice, `7a2a4da8`), PR #79 (classic solid action-mode bar and button anchors, #45 slice 3,
  `5e30e5a8`), PR #77 (classic bottom action bar collapse, hide-bottom-button/channel-mute prefs and
  suggestions-in-menu, #45 slice 2, `d583a9ad`), PR #75 (remote official-user badges, #74), PR #70
  (dynamic remote config, #69), PR #72 (docs refresh), PR #68 (in-app updater fixes,
  stable/unstable channels, beta marking, #67), PR #64 (#63 classic bottom channel bar) and PR #66
  (#65 official source badges). Classic backlog PRs #22-#50, #55, #57, #59, #61 and #62 are merged
  into it, along with PRs #89, #91, #95 and #96. Issues #45, #82, #83, #85, #90, #93 and #94 are
  closed; #92 was closed as not planned.
- CI: `.github/workflows/build-reext9-1322.yml`. Pushes to `reext-13.2.2-ui` build and publish
  GitHub releases (docs-only pushes are skipped). Feature-branch `workflow_dispatch` runs are
  artifact-only and never publish a release. The build step passes `GH_TOKEN` (from `github.token`)
  so the plugin-analyzer download can authenticate.
- Release channel on main: repo variable `REEXT_RELEASE_CHANNEL` (currently `beta`) or the
  `workflow_dispatch` input `channel=auto|beta|stable`. Beta builds publish prereleases titled
  `Re:Ext v13.2.2 Beta (Build #N)`; stable builds publish non-prerelease releases titled
  `Re:Ext v13.2.2 (Build #N)`. All pre-channel releases (Build #4-#60) were retroactively marked
  prerelease and renamed `Beta`. Because pre-#67 updaters still call `/releases/latest` (which
  ignores prereleases and was returning 404), the first fixed-updater main build (Build #63, run
  `52154005709`, release id `499905598`) is kept as a non-prerelease release titled
  `Re:Ext v13.2.2 Beta (Build #63)` as a one-time legacy bootstrap (#71); Build #60 was restored to
  `prerelease=true` once #63 existed. The new updater still classifies #63 as beta from the `Beta`
  title/tag, so the stable channel hides it. Build #71 (`v13.2.2-reext-71`, release id `502352934`,
  published 2026-12-29) is also currently non-prerelease, so `/releases/latest` now returns Build #71
  with HTTP 200 while the newest release is Build #89 (prerelease).
- Concurrency group `reext9-1322-<ref>` cancels in-progress runs when a newer push arrives.
- Last fully green main run: `52822227759` on `b2679a7b` (merge of PR #96 for issue #94),
  which published **`v13.2.2-reext-89`** (`Re:Ext v13.2.2 Beta (Build #89)`, release id
  `504430051`, prerelease; APK `ReExt-13.2.2-full-arm64-v8a.apk`, size `87724057`, sha256
  `5a65ca886976dc1dbcfbe9e8bbf191d1d36ad9aacfbd618f6ebc01bd715efacb`). The preceding main pushes
  for PR #91 (`52822127828` on `66bc3faa`) and PR #95 (`52822177968` on `c77b49bb`) were cancelled
  by the concurrency group before they could publish. Previous green main run: `52774944339` on
  `312e5cce` (PR #88 / #82) published `v13.2.2-reext-81` (Build #81). Earlier runs:
  `52750097432` on `17f0075f` (PR #86 / #85) published `v13.2.2-reext-79` (Build #79);
  `52741595826` on `31676147` (PR #84 / #83) published `v13.2.2-reext-75` (Build #75);
  `52520813615` on `7a2a4da8` (PR #80 / #45) published `v13.2.2-reext-73` (Build #73).
  `/releases/latest` returns Build #71 (non-prerelease) while the newest release is Build #89
  (prerelease beta).
- Known remaining tasks: issue #18 (device visual QA + over-the-top update check) and the
  handover notes in [REEXT9.md](REEXT9.md). Issue #45 (deeper classic `ChatActivity` chrome
  parity) is closed after slices 1 (#63), 2 (PR #77), 3 (PR #79) and 4 (PR #80); #65, #67, #69,
  #71, #74, #82, #83, #85, #90, #93 and #94 are fixed, verified on main, and closed; #92 was closed
  as not planned because `PasscodeView` already matches 9.6.6. Closed classic-cut issues:
  #4-#17, #33, #36-#40, #45, #47, #49, #54, #56, #58, #60, #63, #82, #83, #85, #90, #93, #94; closed
  tracking audit #53 and final build check #19 (closed once the main builds went green).

## In-app updater and release channels

The app updates itself from the developer's GitHub releases (repo `realheckerrr-bit/ReExt`):

- Releases list: `https://api.github.com/repos/realheckerrr-bit/ReExt/releases?per_page=50`
  (`GithubUpdater.API_RELEASES`). `API_LATEST_RELEASE` is kept for compatibility but is not used at
  runtime because `/releases/latest` excludes prereleases.
- Releases page: `https://github.com/realheckerrr-bit/ReExt/releases`
- CI (`.github/workflows/build-reext9-1322.yml`) publishes releases only for the main branch
  (`reext-13.2.2-ui`), with tag `v13.2.2-reext-<run_number>`, attaching the built APKs
  (`TMessagesProj/build/outputs/apk/**/*.apk`). Feature-branch dispatches only upload the workflow
  artifact.
- Channels:
  - **Stable** (`unstableUpdates` off): only non-prerelease releases are eligible.
  - **Unstable / Beta** (`unstableUpdates` on): prereleases are included and the newest eligible
    release by version/build number is offered. Defaults to ON when the APK was built with
    `REEXT_BETA=true` (`ExteraConfig.unstableUpdates by BooleanPref(BuildVars.REEXT_BETA)`), otherwise
    OFF.
  - Toggle in Settings -> Links -> "Unstable updates". Toggling clears the pending release, resets
    the update-check throttle and posts `appUpdateAvailable`.
- Beta marking: `-PreextBuildNumber=<run_number>` / `-PreextBeta=true|false` become
  `BuildConfig.REEXT_BUILD_NUMBER` / `REEXT_BETA` (`BuildVars`). Settings header, app version text
  and update UI append "Beta" for beta builds; release titles use `Re:Ext v13.2.2 Beta (Build #N)`
  and `prerelease: true`. No stable release is offered while none exists
  (`ERROR_NO_STABLE_RELEASE` -> "No stable release is available yet...").
- Version/build parsing: release tag/name gives `versionName` + run-number build; newer detection
  compares versionName semver-style first, then the baked `REEXT_BUILD_NUMBER` against the release
  build (older installed builds with build 0 fall back to the updater's `downloaded_build` prefs or
  `published_at` vs package `lastUpdateTime`).
- Asset selection prefers an APK matching a device ABI (`Build.SUPPORTED_ABIS`), falling back to
  the largest `.apk`.
- Pending release: stored as JSON under prefs `reext_updater` key `pending_release`
  (`setPendingRelease` / `getPendingRelease` / `clearPendingRelease`). `getPendingRelease` hides
  entries that are not newer than the installed APK or are prereleases while unstable updates are
  off. The GitHub update banner (`UpdateLayout` bottom bar) shows the pending release and can start
  or cancel a download and opens `UpdateAppAlertDialog` once ready.
- Download validation: `GithubUpdater.downloadApk` writes a `.part` file and verifies expected size,
  GitHub SHA-256 `digest` (when present) and APK package name (`isUsableApk`) before renaming.
  `isApkReady` is the lightweight size/digest check used by UI paths.
- Install flow: `UpdaterUtils` checks `canRequestPackageInstalls()` on API 26+ and prompts via
  bulletin/AlertDialog before opening system install permission settings. A prefs flag
  (`reext_updater_install`: `install_in_progress`) lets `UpdateReceiver` relaunch the app after the
  installer completes; failures surface an alert/notification. The old
  `installUpdate(Activity, File)` overload remains for the Telegram update path.
- `LaunchActivity.checkAppUpdate` uses the GitHub flow with the existing 30-minute / 1-hour
  throttling; the legacy Telegram-channel check is kept as `checkAppUpdateOld`.
- Settings -> Links rows: "Unstable updates" (channel toggle) and "Check app update" (force check).
- All historic builds share `versionName` 13.2.2; Build #4-#60 releases were retroactively marked
  prerelease / renamed `Beta`.
- Legacy updater bridge (#71): `/releases/latest` must return a non-prerelease release because
  Build #60 and older only call that endpoint. Build #63 (main run `52154005709`, release id
  `499905598`, APK sha256 `37da8ef0624283a2c45c7dd0a37d3d8c6ff20677599df41bb95382f8b6d76f4a`) is
  patched to `prerelease=false` while keeping the `Beta` title, so old clients stop getting 404
  and are offered the fixed build; Build #60 (release id `499871766`) was restored to
  `prerelease=true`. New updater code treats `Beta` in name/tag as beta (`looksLikeBetaRelease`
  in `parseRelease`), so stable channel filtering stays correct. `/releases/latest` currently
  resolves to Build #71 (`v13.2.2-reext-71`, release id `502352934`, also currently non-prerelease)
  rather than Build #63; the newest release is Build #89 (prerelease).

## Official badges and dynamic remote config

- Official Re:Ext source badges: Telegram channels `5704846399` and `5956064263` get a client-side
  Official badge (`BadgesController`, PR #66 / issue #65). The badge uses document
  `5253643754979494754` with `null` text so the localized `OfficialChannel` bulletin with the
  channel title is shown, without a supporter/upgrade button. Channels are treated as extera-like
  via `isExtera`. This is cosmetic only and does not grant Telegram server-side verification.
- Dynamic config: the orphan branch `reext-config` hosts `reext.json` plus a schema/refresh README.
  It is deliberately separate from `reext-13.2.2-ui` so config edits never trigger the APK workflow.
  - Fetch order: `https://raw.githubusercontent.com/realheckerrr-bit/ReExt/reext-config/reext.json`,
    `https://github.com/realheckerrr-bit/ReExt/raw/reext-config/reext.json`,
    `https://cdn.jsdelivr.net/gh/realheckerrr-bit/ReExt@reext-config/reext.json`.
  - Client: `com.exteragram.messenger.config.ReExtRemoteConfig` validates JSON and
    `schemaVersion == 1`, caches raw JSON + `last_success`/`last_attempt` in prefs
    `reext_remote_config`, limits the body to 256 KB, single-flights fetches, and exposes typed
    dotted-path getters (`getString`, `getBoolean`, `getInt`, `getLong`, `getStringList`) plus
    `officialChannels` helpers and change listeners.
  - Refresh: on app start (`ExteraServices` -> `ReExtRemoteConfig.init()`) and on returning to the
    foreground (`ApplicationLoader`) when the cached copy is older than 6 hours; failed fetches
    retry after 10 minutes; offline/invalid edits keep the last good or baked-in defaults.
  - `officialChannels`: omitted key = baked-in default channels above; explicit `[]` disables
    official channel badges; each entry takes `id`, optional `documentId` (default
    `5253643754979494754`) and optional `text` (`null` = localized OfficialChannel bulletin,
    `{name}` = channel title placeholder). `BadgesController` consumes this dynamically and
    refreshes badges on config change.
  - `officialUsers` (#74): Telegram users that get a client-side official Re:Ext user badge. Each
    entry takes `id` (positive numeric user ID), optional `documentId` (default
    `5253643754979494754`) and optional `text` (`null` = localized `ReExtOfficialUser` bulletin,
    `{name}` = user name placeholder). Omitted or empty = no remote user badges. For `TLRPC.User`
    the remote badge takes precedence in `BadgesController.getBadge` / `getDefaultBadge`; its tap
    bulletin has no supporter/donate button; user IDs are not added to the generic `isExtera(id)`
    helper (channel/developer only) and do not grant supporter/developer status. Older builds
    ignore the unknown key.
  - Config edits go directly into `reext.json` on `reext-config`; commits there do not trigger the
    APK workflow.
  - Settings -> Links -> "Refresh remote config" forces a fetch and reports updated / up to date /
    failed.
  - Scope: data only (cosmetic badges and future content/flags). Never code, downloads, installs,
    or plugin configuration.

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
- Classic backlog batch PRs #22-#44:
  - #23 (`b34a04a2`) business screens flat layouts (#14); #24 (`4221fa43`) cells diffs (#13);
    #25 (`9bfbf0c8`) ActionBar components (#10); #26 (`207200e9`) components diffs (#12);
    #27 (`61d4c998`) settings and auxiliary activities (#15); #28 (`5eff662c`) classic dialogs flat UI
    (#9); #29 (`ecab3199`) PhotoViewer send icon + 3-arg `enableStickerMode` (#17);
    #30 (`46f3399a`) story recorder and caption cuts (#16); #31 (`2d70fd18`) attachment picker and
    preview cuts (#11); #32 (`e2606331`) flat profile story bottom bar (#7); #34 (`b2ba2836`) settings
    drawer/links routing fix (#33); #35 (`d4ecbbb8`) full-width flat chat input bar + chat chrome cuts
    (#8); #41 (`34fea121`) compose shadow, classic pull-down bottom panel, bot keyboard background
    (#36); #42 (`5b26a536`) classic message-panel send/voice controls (#37); #43 (`b713d129`) settings
    gray header, QR share flat controls, account hint, profile gifts anchoring (#40); #44 (`47a1f3c3`)
    RichEditor and RichEditorToolbar flat cuts (#39).
  - #22 (`7b8d26e5`) exposes `hasClassicSolidHeader` for `BaseFragmentSimpleGlass` (CI fix).
  - #46 (`fd754a1a`) classic flat chat chrome controls (#38): flat `BotCommandsMenuContainer` +
    mention panel, inline 48dp channel-bar icons and classic Start button, solid 42dp chat side
    controls, flat action-mode text buttons, underline hashtag tabs, flat topics tabs; 13.2.2 public
    APIs and Extera select/long-press-forward features preserved.
  - #48 (`4a49d185`) drops the `PERFORMANCE_CLASS_LOW` gate on `TextMessageEnterTransition` and
    flattens the four `CommunitySheet` lists with `setSections(0, 0, false)` (#47).
  - #50 (`be1f6d05`) `ContactAddActivity` classic flat white `ScrollView` form (#49): 60dp avatar
    (Extera corner helper), 20dp name/status header, underlined `EditTextBoldCursor` fields, inline
    info text + share-phone checkbox, classic photo rows; notes kept with `contactNoteLengthLimit`,
    `MediaDataController.getEntities` entities and `addContact(user, note, ...)`.
  - #55 (`5367efae`, issue #54): solid `LPhotoPaintView` editing toolbar (#148) and classic
    `TextMessageEnterTransition` landing position.
  - #57 (`af8f7ae1`, issue #56): classic profile rating-badge offsets and collectible gift pattern
    anchor.
  - #59 (`8cbaf4c4`, issue #58): `CaptionContainerView` classic flat emoji panel (removed
    `glassDesignForEmojiView = true`).
  - #61 (`72dc9d7f`, issue #60): `ProfileActivity` restored the classic static saved-music row
    (`musicRow`/`VIEW_TYPE_MUSIC`, `ProfileMusicView.setStaticMode(true)`, tap opens
    `onSavedMusicClick()`), wired through click/`isEnabled`/`getItemViewType`/`fillPositions` and
    `updateColors`, and removed the hidden modern header `musicView`/`balanceView` overlay wiring.
    Extera `NowPlayingCard`/now-playing rows stay independent; `ProfileBalanceView` and
    `ProfileWalletCardDialog` classes remain in the tree.
  - #64 (`6637f673`, issue #63, slice 1 of #45): restored classic bottom channel bar geometry in the
    existing 13.2.2 layout (51dp / 67dp dynamic bar height with classic controls/spacing).
  - PR #66 (issue #65): client-side official Re:Ext badges for Telegram channels `5704846399` and
    `5956064263` (later driven dynamically by the `reext-config` remote config in PR #70 / #69).
  - #77 (`d583a9ad`, issue #45 slice 2): classic bottom action area behavior — outer
    `bottomOverlayChatHost` wrapper around `bottomChannelButtonsLayout` preserves inner-bar
    visibility gates and side effects while hiding visuals; `hideBottomButton` and
    `hideChannelMuteButton` prefs in `ChatsPreferencesActivity`; suggested posts move into the
    channel header submenu (`open_subscriber_suggestions`) and close the bottom bar; collapsed
    bottom area maps into the input island/layout and layout/draw collapse helpers.
  - PR #75 (issue #74): remote-driven official Re:Ext user badges (`officialUsers` in remote config).
  - PR #79 (`5e30e5a8`, issue #45 slice 3): classic solid action-mode bar/button anchors in
    `ChatActivity` (flat action overlay, blue/classic action text button placement, transition
    guards for the collapsed action panel).
  - PR #80 (`7a2a4da8`, issue #45 slice 4): classic 42dp page-down/mention/search side-control
    views (`ChatActivitySideControlsButtonsLayout`, `ChatActivityClassicSideControlView`,
    `ChatActivityBlurredRoundButton`) with classic 46x61 / 66x61 frames, 42dp solid circles,
    200ms slide/stack formulas, page-down counter progress and mention text badge, replacing the
    modern glass side-control controller in the classic path. #45 closed.
  - PR #84 (`31676147`, issue #83): `ChatAttachAlertLocationLayout.getDefaultBottomInset()` reserves
    the actual attach-type strip height (`getTypeButtonsHeight()`, 84dp in classic mode) plus 8dp
    so location cards clear the classic bottom strip.
  - PR #86 (`17f0075f`, issue #85): `DialogsActivity.toggleArchiveHidden` refreshes archive pull
    state when the archive row is absent, matching forkgram classic `[classic] #124`.
  - PR #87 (`937d0cc8`): fixed the updater installer crash when opening the installer from the
    update sheet.
  - PR #88 (`312e5cce`, issue #82): replaced the modern glass attach strip/floating capsule in
    `ChatAttachAlert` with the classic flat 84dp bottom strip, classic `AttachButton` and
    `AttachBotButton` rendering, seven canonical attach lotties, and classic `Theme` attach
    drawables/aliases. All Re:Ext/Extera tabs, counters, premium badges, attach bots, poll-attach
    mode, camera FAB behavior, preferences and public/protected API signatures are preserved.
  - PR #91 (`66bc3faa`, issue #90): `SharedMediaLayout` re-binds visible Members tab rows in place
    via `AndroidUtilities.updateVisibleRows()` when the same `chatInfo` refreshes with the same
    nonzero member count, so taps survive `UPDATE_MASK_STATUS`; real member-count changes still use
    `AndroidUtilities.notifyDataSetChanged()`.
  - PR #95 (`c77b49bb`, issue #93): `AboutLinkCell` restored the classic 12dp `gradient_bottom`
    shadow under collapsed bios, fading with `(1 - expandT)^2` while expanding and following the
    theme colour through `ThemeBind` and `updateColors()`.
  - PR #96 (`b2679a7b`, issue #94): converted `ChatEditTypeActivity`, `ProxySettingsActivity` and
    `LinkEditActivity` from `SectionsScrollView` cards to classic flat plain `ScrollView` layouts
    with manual classic solid headers (the protected `getScrollViewForSimpleGlass()` override
    signatures are preserved and return `null`). Restored classic white/gray containers, selector
    rows, dividers, flat 64dp ProxySettings input rows, and the LinkEdit approve-cell
    checked/unchecked animation while preserving all existing fields, validation, secret toggle,
    paste/share, proxy type switching, join/save/link/subscription rows and public/protected
    signatures.

### Remaining classic cuts

All original classic-cut issues #7-#17, #33-#40, #45, #47 and #49 are closed, as are the
follow-up cuts #54, #56, #58, #60, #63, #82, #83, #85, #90, #93 and #94 (PRs #55, #57, #59, #61,
#64, #84, #86, #88, #91, #95 and #96), and the final build check #19. Issue #92 (PasscodeView
keypad) was closed as not planned because the existing `PasscodeView` already matches 9.6.6.
Tracking audit issue #53 is closed; the only remaining open item is:

- **#18**: device visual QA and over-the-top update check (CI verifies compilation only).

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
