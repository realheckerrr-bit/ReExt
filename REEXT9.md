# ReExt9 - Handover (as of 2026-12-31)

> Full 9.6.6-UI exteraGram-style app is being built as **ReExt9 v13.2.2** = exteraGram **13.2.2 source + classic 9.6.6 UI**.

## Current position

- Branch: `reext-13.2.2-ui`
- HEAD: merge of PR #96 (classic flat ScrollView layouts for ChatEditType, ProxySettings and
  LinkEdit, issue #94, `b2679a7b`) on top of PR #95 (collapsed bio bottom fade, issue #93,
  `c77b49bb`), PR #91 (Members tab in-place row refresh, issue #90, `66bc3faa`), docs PR #89
  (`22eee0a8`), and PR #88 (classic attach bottom strip, issue #82, `312e5cce`) on top of PR #86
  (classic archive pull refresh, issue #85, `17f0075f`), PR #87 (updater installer crash fix,
  `937d0cc8`), PR #84 (classic location attach strip inset, issue #83, `31676147`), PR #80 (classic
  42dp side controls, final #45 slice, `7a2a4da8`), PR #79 (classic solid action-mode bar and button
  anchors, #45 slice 3, `5e30e5a8`), PR #77 (classic bottom action bar collapse + hide prefs +
  suggestions-in-menu, issue #45 slice 2, `d583a9ad`), PR #75 (remote official-user badges, issue
  #74, `2a013f29`), PR #70 (dynamic remote config, issue #69), PR #72 (docs refresh), PR #68
  (updater/channels/beta, issue #67, merged `3cf07e6c`), PR #64 (classic bottom channel bar, #63)
  and PR #66 (official source badges, #65). Classic backlog PRs #22-#50, #55, #57, #59, #61 and #62
  are merged into it, along with PRs #89, #91, #95 and #96. Issues #45, #82, #83, #85,
  #90, #93 and #94 are closed; #92 was closed as not planned; see the 2026-12-27/31 sections below
  for the full details.
- Release channel on main: repo variable `REEXT_RELEASE_CHANNEL=beta` (fallback `beta`);
  `workflow_dispatch` accepts `channel=auto|beta|stable`. Main-branch pushes publish releases;
  feature-branch runs are artifact-only. Beta builds publish prereleases titled
  `Re:Ext v13.2.2 Beta (Build #N)`. All releases up to Build #60 were retroactively marked
  prerelease / renamed `Beta`. Main run `52154005709` published Build #63 (`v13.2.2-reext-63`,
  release id `499905598`), kept non-prerelease as the one-time legacy bridge (#71) while its title
  still contains `Beta`; Build #60 (release id `499871766`) was restored to `prerelease=true`.
  Build #71 (`v13.2.2-reext-71`, release id `502352934`, published 2026-12-29) is also currently
  marked non-prerelease, so `/releases/latest` now returns Build #71 with HTTP 200 instead of 404
  (Build #63 remains the non-prerelease legacy bootstrap); new updater code classifies any `Beta`
  name/tag as beta anyway, and the newest release is Build #89 (prerelease).
- Last green main run `52822227759` on `b2679a7b` (merge of PR #96 for issue #94) finished green
  and published `v13.2.2-reext-89` (`Re:Ext v13.2.2 Beta (Build #89)`, prerelease Beta, release id
  `504430051`, APK `ReExt-13.2.2-full-arm64-v8a.apk`, size `87724057`, sha256
  `5a65ca886976dc1dbcfbe9e8bbf191d1d36ad9aacfbd618f6ebc01bd715efacb`). Main push runs for PR #91
  (`52822127828`) and PR #95 (`52822177968`) were cancelled by the concurrency group. Earlier main
  runs for this batch are recorded in the 2026-12-27/31 sections below.
- Final build check #19 and audit issue #53 are closed, and #45 (deeper classic `ChatActivity`
  chrome architecture parity) is closed after slices 1 (#63), 2 (PR #77), 3 (PR #79) and 4
  (PR #80). Issues #65, #67, #69, #71, #74, #82, #83, #85, #90, #93 and #94 are fixed, verified on
  main, and closed; #92 (PasscodeView keypad) was closed as not planned because the existing
  `PasscodeView` already matches 9.6.6. The only open follow-up is #18 (device visual QA +
  over-the-top update check).
- Agent branches from the first batch (merged via PRs #1-#3): `reext-13.2.2-ui-agent1`,
  `-agent2`, `-agent3`. All issue branch worktrees/branches from the classic backlog batch,
  follow-up cuts, #65, #67, #69 and #74 were removed/deleted after merge. The orphan `reext-config`
  branch intentionally has no issue branch/worktree; its local worktree is removed after config
  updates.
- Base commit (vendored source): `fd545b87` `ReExt9: vendor exteraGram 13.2.2 source as the new base (classic 9.6.6 UI to be applied on top)`
- Fallback branch: `reext-9.6.6-port` (9.6.6 base + badges/inline-math work, older signed APKs)

### How the 13.2.2 base was vendored (2026-12-07 session)

1. Stopped the CI run that cloned upstream `exteraSquad/exteraGram` (`47889922442` — cancelled).
2. Vendored the full upstream **v13.2.2** source tree (`b4d852f4`, tag `v13.2.2`) into the repo:
   - cleared tracked files via `git rm -rq .`,
   - copied `.ref-13.2.2` → repo root (excluded `.git`), `/E /XD .git`,
   - recreated **21 gitlinks** via `git ls-tree -r HEAD | grep ^160000` + `git update-index --add --cacheinfo 160000,<sha>,<path>`,
   - forced-added 3 files wrongly ignored by upstream `.gitignore` (`**.patch`):
     `TMessagesProj/jni/gram-wallet/wallet-engine.patch`,
     `TMessagesProj/jni/prebuild/patches/ffmpeg/0001-*.patch`,
     `TMessagesProj/jni/prebuild/patches/ffmpeg/0002-*.patch`,
   - restored `.github/` from `/tmp/reext-preserve-1322`.
3. Branding: `TMessagesProj/src/main/res/values/extera.xml` → `<string name="exteraAppName" translatable="false">ReExt9</string>`.
4. APK naming: `TMessagesProj/build.gradle` `outputFileName.set("ReExt9-${APP_VERSION_NAME}-${appTypeFlavorName}${buildTypePrefix}-${abi}.apk")`.
5. Workflow now builds **in place** (no upstream clone):
   `.github/workflows/build-reext9-1322.yml` → `chmod +x gradlew`, `:TMessagesProj:assembleFullArm64Release`, apksigner verify, artifact `ReExt9-13.2.2-full-arm64`, release `v13.2.2-reext-N`.
6. Fixed `gradle/actions/setup-gradle` `validate-wrappers: false` (Gradle 9.4.1 wrapper jar not in allowlist).

## Stage 1 shipped (2026-12-07)

The in-repo 13.2.2 build is green — the toolchain risk called out below never materialised:

- Run `47896243988` on `64cdbd77`: **success** in 20m41s, all 14 steps green
  (Android SDK/NDK/CMake → Build signed full arm64 release → apksigner verify → artifact → release).
- Release **`v13.2.2-reext-4`** (marked Latest) ships
  `ReExt9-13.2.2-full-arm64-v8a.apk`, 87,687,871 bytes,
  sha256 `ed073ee96e7a078e9d5c56d451e3b45bd066f8ea33f89187eb1c9401cd1879d3`.
  (The older `build-reext9.yml` path produced a 42 MB APK on `reext-9.6.6-port`; the 13.2.2
  full build is roughly twice the size, mostly the native/python payload.)
- Old failure `47894640582` (exit 126) is fixed and superseded; `gradlew` exec bit is restored.

## Stage 2 shipped — classic 9.6.6 appearance defaults (2026-12-09)

Commit `eb9a843b` flips the preference defaults that were listed in the old plan table, so a fresh
install already starts in the 9.6.6 look. Run `48357092991` on `eb9a843b` is **green** (30m06s, all
14 steps) and published release **`v13.2.2-reext-5`** (Latest):
`ReExt9-13.2.2-full-arm64-v8a.apk`, 87,688,131 bytes,
sha256 `cdd96880cc672cff0c0a1e367261bfb750d97650a87577a8625891cf80e960b7`.

| Pref | 13.2.2 default | now (9.6.6) |
|---|---|---|
| `iconPack` | `IconPackType.DEFAULT` | `IconPackType.SOLAR` |
| `navigationDrawer` | false | **true** |
| `headerBlurStyle` | `PROGRESSIVE` | `DEFAULT` |
| `glassOutlineStyle` | `GLARE` | `HIDDEN` |
| `newLoadingStyle` | true | false |
| `newSliderStyle` | true | false |
| `sectionRadius` | `DEFAULT_SECTION_RADIUS_DP` | `0f` |
| `gooeyAvatarAnimation` | true | false |
| `senderMiniAvatars` | true | false |
| `transitionAnimation` | `SPRING` | `DEFAULT` |
| `stickerSize` | 12.0f | 14.0f |
| `avatarCorners` | 28.0f | 28.0f (intentional, see below) |
| `newSwitchStyle` | true | true (no change) |

`avatarCorners`: 9.6.6 used 30.0f, but 13.2.2 has the same radius formula
(`avatarCorners * size / 56`, `ExteraConfig.getAvatarCorners`) with a slider range of 0..28 and a
backup validator that rejects > 28. 28 on a 56dp avatar is already a full circle, so 30 would render
identically while leaving an unrepresentable value in the UI/backup path — hence 28.

Drawer navigation is genuinely wired in 13.2.2: `LaunchActivity.syncDrawerContainerEnabled()`,
`DrawerContainer`, `ActionBar`, `DialogsActivity` all branch on `ExteraConfig.getNavigationDrawer()`,
and `DialogsActivity` hides the bottom tabs when it is on. `MainTabsActivity` still hosts the tabs,
so this is a real mode switch, not a dead pref.

Still to do for a convincing 9.6.6 revert (none of it started):
- `LiteMode.kt` `FLAG_CHAT_BLUR` (256) / `FLAG_LIQUID_GLASS` (1<<18) — default them off / force off.
- `BlurredBackgroundDrawable.updateColors()` — force opaque background, no stroke/shadow/outline.
- Glass: `org.telegram.utils.glass.GlassEngine` / `GlassSettings` — bypass entirely.
- Profile header layout (13.2.2 redesign) — real porting work, no pref flag exists.
- Visual QA of the drawer mode, icon pack and section radius on device.

## Build requirements for the in-repo 13.2.2 build (CI)

- JDK 21 (temurin), Python 3.11, Android SDK:
  - `platform-tools`, `platforms;android-37`, `build-tools;36.0.0`, `ndk;29.0.14206865`, `cmake;4.0.0` (second attempt `--channel=3`).
- Host apt: `ninja-build`, `librsvg2-bin`, `webp`, `pkg-config`.
- Keystore/secret: `REEXT_KEYSTORE_B64` (base64 of `TMessagesProj/config/reext.jks`, alias `reext`, pass `reextpass`).
- `API_KEYS` file at repo root:
  ```
  APP_ID=4
  APP_HASH="014b35b6184100b085b0d0572f9b5103"
  MAPS_V2_API=""
  SIGNING_KEY_STORE_PASSWORD=reextpass
  SIGNING_KEY_ALIAS=reext
  SIGNING_KEY_PASSWORD=reextpass
  ```
- Keystore is decoded to `TMessagesProj/config/exteraGram.jks`.
- `local.properties`: `sdk.dir=$ANDROID_HOME`.

## Toolchain (13.2.2 upstream contract)

- Root `build.gradle`: AGP `9.1.1`, Kotlin `2.3.20`, KSP `2.3.14`, `com.chaquopy.python` `17.0.2`, baselineprofile plugin `1.5.0`.
- Gradle wrapper: `gradle-9.4.1`.
- `TMessagesProj/build.gradle`: compileSdk `37`, buildTools `36.0.0`, ndk `29.0.14206865`, minSdk 24, targetSdk 36, cmake `4.0.0+`, flavors `lite`/`full` × `x86`/`arm64`/`x64`/`afat`, `jniLibs.srcDirs = ['jni','jniLibs']`.
- `full` flavor → Chaquopy python 3.11 + `TMessagesProj/gradle/extera-python.gradle`, pip installs bs4/debugpy/lxml/packaging/pillow/requests/PyYAML, `Tools/download_analyzer.py` downloads plugin analyzer.
- `settings.gradle` requires submodules `TMessagesProj/lib/jlatexmath/jlatexmath` and `TMessagesProj_Modules/media/core_settings.gradle` (gitlinks created OK).
- Version: `APP_VERSION_NAME=13.2.2`, `APP_VERSION_CODE=7303` → versionCode `7303*10 + abiVersionCode` (e.g. arm64=73035), which is above the old ReExt9 build's 33625 → installable as an update.

## Verified completeness (important)

- Source tree is complete; no missing closed-source modules. The `editor`/`preferences`/`translationProvider` imports resolve to top-level declarations inside `TMessagesProj/src/main/java/com/exteragram/messenger/ExteraConfig.kt` lines 200-202 etc.
- `com/exteragram/messenger/ExteraConfig.kt` lines 200-202:
  ```
  const val CONFIG_NAME = "exteraconfig"
  val preferences: SharedPreferences = PreferencesUtils.getPreferences(CONFIG_NAME)
  val editor: SharedPreferences.Editor = preferences.edit()
  ```
- extera prefs files seen: `exteraconfig` (ExteraConfig), `aiConfig` (AiConfig), `pillstackconfig` (PillStackConfig), `mainconfig` (Telegram MAIN_CONFIG).
- `ExteraConfig.reloadConfig()`, `ExteraConfig.getEditor()` used by backup code — all exist in the file.
- No `.github/workflows` in upstream ref — they only exist in our repo now.

## Login blocker: `API_ID_PUBLISHED_FLOOD` (2026-12-09)

The 13.2.2 build installs and reaches the phone-number screen, but confirming the number (or
starting QR login) returns Telegram's **`API_ID_PUBLISHED_FLOOD`** dialog and drops back to the
number screen. The cause is the credential, not the app: `APP_ID=4` /
`APP_HASH=014b35b6184100b085b0d0572f9b5103` is the published exteraGram/Telegram-fork pair, and
Telegram throttles/invalidates auth calls made with it.

Fix (both workflows, `build-reext9.yml` and `build-reext9-1322.yml`): `API_KEYS` is now generated from
the `REEXT_API_ID` / `REEXT_API_HASH` repository secrets, and the build fails early with a clear error
if they are absent. Create your own pair at <https://my.telegram.org> → API development tools (app
title/name arbitrary, platform Android), then:

```bash
gh secret set REEXT_API_ID   --body "<your api_id>"
gh secret set REEXT_API_HASH --body "<your api_hash>"
```

Debugging notes for the next session: the phone connects fine (`ping 149.154.167.51` works), the app
process stays alive at the login screen, and the error surfaces as an in-app `AlertDialog` (title
`ReExt9`, message `API_ID_PUBLISHED_FLOOD`), so `uiautomator dump` is enough to read server errors
without any app-side logging.

## Reference: where the remaining revert work lives

- `LiteMode.kt`: `FLAG_CHAT_BLUR` (256) / `FLAG_LIQUID_GLASS` (1<<18) gating glass & blur. 9.6.6 had none → default them off / force off when classic mode on.
- `BlurredBackgroundDrawable.updateColors()` (in `org.telegram.ui.Components.blur3.drawable`) → force opaque background, zero stroke/shadow/outline for the classic flat look.
- Glass: `org.telegram.utils.glass.GlassEngine` + `GlassSettings`; `GlassUiHelper` already treats `GlassOutlineStyle.HIDDEN` as “no outline”.
- Profile header: 13.2.2 redesign (`AvatarContainer`/`RichMessageLayout`-era) — needs porting of the 9.6.6 profile layout; no pref flag found → real revert work.
- Bottom navigation: `MainTabsActivity` hosts the tabs; the classic drawer is the `navigationDrawer` pref (`LaunchActivity.syncDrawerContainerEnabled`, `DrawerContainer`, `ActionBar`, `DialogsActivity`).
- Icons: `res-solar`, `res-remix`, `res-tabs` source sets already present.

## Known good results on branch `reext-9.6.6-port` (context)

- Release #9 green: `ReExt9-13.2.2-arm64-v8a-release.apk` (42.16 MB) via `build-reext9.yml` with persistent keystore (`REEXT_KEYSTORE_B64` secret, SHA-256 `86:06:D1:...:10:0D`) + Maven Central mirror.
- Badge wiring (`BadgesController.appendBadge` → DialogCell/ChatMessageCell/ProfileActivity) commit `ff7b5612`.
- Inline math wiring commit `1b3ffa65`.
- Commits on the 9.6.6-port side: `c5b800d1, e60b0176, 58defa3f, e97c22f3, ecf826b2, ff7b5612, 1b3ffa65`.

## Open items / next actions (for the next agent)

1. CI remains the only build path (the workflow builds pushes to `reext-13.2.2-ui`, except
   docs-only pushes, and `workflow_dispatch` runs on feature branches; main-branch successful runs
   publish `v13.2.2-reext-<run_number>`, feature-branch runs are artifact-only). Verify a branch
   with dispatch, merge, then confirm the main push run is green and its release is published;
   `/releases/latest` currently resolves to Build #71 (non-prerelease) while the newest release is
   Build #89 (prerelease).
2. Remaining UI verification is tracked in #18 (device visual QA + over-the-top update check);
   #53's follow-up audit and #45 (classic `ChatActivity` chrome) are closed.
3. Visual QA on device: drawer mode vs bottom tabs, solar icon coverage, flat sections, no glass outlines.
4. If a change turns out to be too divergent, the previous signed APK is always available:
   `v13.2.2-reext-4` (stage-1 build) and the `reext-9.6.6-port` artifacts.

## Architecture constraints established 2026-12-21 (read before planning more UI work)

These three findings correct earlier assumptions in this document and shrink the remaining scope.

1. **Whole-file pinning is impossible here.** forkgram-classic gets its UI by checking files out at
   the Telegram 12.1.1 baseline (`tools/classic/restore-frozen.sh`). We cannot copy that technique:
   the Python plugins engine resolves Java methods *by reflection at runtime* — e.g.
   `plugins-pysdk/src/file_utils.py` calls `ChatMessageCell.getClass().getDeclaredMethod("getFileIcon")`.
   Reverting a file to 12.1.1 deletes methods plugins look up by name, so plugins break at runtime
   rather than at compile time. Every classic cut must therefore be a **surgical in-place re-skin
   that preserves method signatures**.
2. **`ChatMessageCell` is out of scope.** forkgram's own device-checked notes (`MODERN_UI_CUTS.md`,
   the 12.9.7 bump section) say classic keeps `ChatMessageCell` *un-pinned* — pinning it froze modern
   poll v2 for no redesign gain — and "device-checked, the bubbles still read as classic". The classic
   bubble look comes from the surrounding chrome, not from the bubble layer. `bubbleRadius` defaults
   to 17 in both 13.2.2 and 9.6.6, confirming radius is not the difference. Do not spend effort
   reverting the bubble/cell layer.
3. **Glass colour tokens are already safe.** `Theme.fallbackKeys` maps them to standard keys
   (`key_glass_defaultText` → `key_chat_messagePanelText`) and is consulted in four `getColor` paths.
   Remaining `key_glass_*` usages are therefore *not* bugs and must not be mass-swapped. Only change
   one where 9.6.6 demonstrably used a different key — as with the reply preview, which used
   `key_windowBackgroundWhiteGrayText`, not the input-text colour.

### forkgram's authoritative cut list (reference only)

`classic/DESIGN_FROZEN.txt` pins: drawer + side menu, `ChatActivity`, `ChatActivityEnterView`,
`EmojiView`, `ChatAttachAlert`, `ChatAttachAlertPollLayout`, `ShareAlert`, `ProfileActivity`,
`ActionBar`/`ActionBarLayout`/`BaseFragment` (semi-pin), `DialogCell` (semi-pin). It *deletes*
`ChatActivityTopPanelLayout`, `ChatReplyContainer`, `ChatAttachAlertEmojiLayout` — we cannot delete
those, since our un-pinned `ChatActivity` references them, so they get neutralised in place instead.
Its "squared corners (#7)" section is a precise mechanical recipe and has been applied.

### Applied since this doc's original handover

Blur/glass defaults off; profile header ported to the 42dp classic layout; folder tabs un-clipped;
dialogs suggestions bar flattened; settings rows un-sectioned; chat header flat + classic text
metrics; squared popup corners (`alert2`/`alert3`, icon-pack remaps dropped); blur drawable flat;
central flat-bar fallback in `ActionBar.setupGlass`; chat top panel flattened; reply preview colours;
profile gradient re-centred on 42dp; classic 12dp sheet corners restored from the 9.6.6 9-patch plus
flat sheet input bars. Rebranded to **Re:Ext** (`exteraAppName` drives every AppName
string via `LocaleUtils.getAppName()`).

Updateability verified: `APP_PACKAGE=com.reext.messenger` unchanged, `APP_VERSION_CODE=7303` →
`7303*10 + 5 = 73035` for arm64 (above the old 33625), same `REEXT_KEYSTORE_B64` signing key.

### Protected features — do not strip while cutting UI

- **Monet / Material You dynamic colour** (also shipped by forkgram-classic). Verified intact
  2026-12-21: assets `monet_light/dark/black.attheme`; `MonetAccentHelper` builds accents from
  `MonetUtils.getSystemAccentColor()`; the live wallpaper receiver is registered in
  `LaunchActivity` (~785, unregistered ~7354); `ThemeActivity` shows the Monet accent rows and
  their divider. It gates **only** on `Build.VERSION.SDK_INT >= S`, so it is independent of the
  glass/blur flags this port turns off. Keep `LaunchActivity`, `MonetUtils.kt`,
  `MonetAccentHelper.java` and `Theme.java` out of the classic cuts. Note `Theme.fallbackKeys`
  is what keeps glass tokens readable — do not "clean up" those tokens either.
- **Python plugins engine** — see constraint 1 above; preserve method signatures.

### Still open

- Device QA of everything above — **not possible locally**; CI is the only build path and it verifies
  compilation, not appearance. "Identical UI / no bugs" cannot be asserted without an install.
- Updateability has been verified on paper only (package, versionCode, signing key); an actual
  over-the-top install has not been performed.

### forkgram's pin list is fully audited (2026-12-21)

Every entry in `classic/DESIGN_FROZEN.txt` has now been either cut or checked:

| file | outcome |
|---|---|
| drawer / side menu | `DRAWER_ROUNDING_MAX_DP` 24 → 0 (`bbf39aba`); extera extras kept |
| `ChatActivity` | flat header + classic metrics, top panel, reply colours, overflow menu |
| `ChatActivityEnterView` | shapes already classic; emoji `glassDesign` gated (`a9dc8afc`) |
| `EmojiView` | glass pills removed, palette gated (`a9dc8afc`) |
| `ChatAttachAlert` | 12dp sheet corners + flat input bars (`0b047f9f`, `a69fd78d`) |
| `ChatAttachAlertPollLayout` | **clean** — no radius/glass/outline code at all |
| `ShareAlert` | 12dp corners, header overlay, flat bars |
| `ProfileActivity` | 42dp classic header, gradient re-centred |
| `ActionBar`/`ActionBarLayout`/`BaseFragment` | central flat-bar fallback in `setupGlass` |
| `DialogCell` | **clean** — only the thumb's own round radius |
| `ChatActivityTopPanelLayout` | neutralised in place (flat full-width strip) |
| `ChatReplyContainer` | neutralised in place (classic reply colours) |
| `ChatAttachAlertEmojiLayout` | **clean** — no radius/glass/outline code at all |

The three forkgram *deletes* cannot be deletes here (our un-pinned `ChatActivity` references them), so
they are neutralised in place instead — see constraint 1.

### Emoji panel (resolved 2026-12-21)

Two real defects, both invisible to a grep for "glass":

1. `ChatActivityEnterView` passed `windowInsetsInAppController != null` as `EmojiView`'s
   `glassDesign` argument. That tracks the **in-app keyboard controller**, not the glass setting, so
   with glass off the search field still took `getGlassIconColor(0.06f)` instead of
   `key_chat_emojiSearchBackground` and the icons took glass tints. Now gated on
   `GlassEngine.getCurrentGlassSettings()`.
2. `EmojiView.setBlurredBackgroundDrawableFactory` overwrote the backspace / search / `typeTabs` /
   sticker-settings buttons' **ripple selectors** with persistent 18dp glass pills
   (`emojiViewButton` provider = `multAlpha(key_windowBackgroundWhite, 0.76)`). 9.6.6 had only
   `Theme.createSelectorDrawable(color, RIPPLE_MASK_CIRCLE_20DP, dp(18))` there. The method now
   returns early when glass is off — signature preserved for the plugins engine.

Note `glassDesign` also feeds `super(context, resourcesProvider, glassDesign)` (the tabs strip) and
the icon selectors, so gating it fixes those too. `getGlassIconColor` reads `key_glass_defaultIcon`,
which `Theme.fallbackKeys` resolves — readable, but the *alpha* differs from the classic key, which
is why it still looked wrong.

Device-QA watch item: the early return in `setBlurredBackgroundDrawableFactory` is global, so the
story-recorder emoji panel also loses its glass button pills when glass is off. PR #59 (`8cbaf4c4`,
issue #58) removed `CaptionContainerView`'s `glassDesignForEmojiView = true`, so that panel now takes
the classic flat palette/keys too; check the backspace/search buttons over a bright camera preview.

### Story-recorder caption emoji panel (resolved 2026-12-26, issue #58)

`CaptionContainerView` had `glassDesignForEmojiView = true`; an earlier note here wrongly called that
intentional. forkgram-classic #24 removes it, and PR #59 (`8cbaf4c4`) removed the flag so the story
caption emoji panel uses the classic flat palette instead of the light glass one.

### Sheet corners live in the PNG, not in code (resolved 2026-12-21)

The earlier note that `ChatAttachAlert`/`ShareAlert` had "no verified classic value to copy" was
wrong about where the value lives. 9.6.6 has no `setRadius` for the sheet because the corner is
baked into `res/drawable-*/sheet_shadow_round.9.png`. Measuring that asset (decode PNG, find the
alpha=128 edge, least-squares circle fit) gives:

| asset | corner radius | fit error |
|---|---|---|
| 9.6.6 `sheet_shadow_round` | **12dp** (37.11px @xxhdpi / 3) | 0.08px |
| 13.2.2 `sheet_shadow_round` | **24dp** (72.23px @xxhdpi / 3) | 0.14px |

Upstream doubled the radius in the bitmap itself. The stretch and padding markers are **identical**
in both versions (single central stretch run; padding L6 R7 T10 B1 dp), so restoring the 9.6.6
bitmaps changes only the corner curve and shifts no layout. Restored all four densities in
`0b047f9f`; this covers **all 19 sheets** that consume the drawable, `ChatAttachAlert` included via
`BottomSheet`. It was the only `sheet_*` asset that differed between the branches.

Companion code radii that clip against that same silhouette followed it to 12dp: the three
`emojiViewChildBg.setRadius(dp(29), dp(29), ...)` sites (ShareAlert 1833, ChatAttachAlert 2183/3104)
and ShareAlert's header overlay `r` (was `dp(25)`).

`a69fd78d` then flattened the sheet input bars. They are `BlurredBackgroundDrawable`s tinted toward
`key_chat_messagePanelBackground` (see `BlurredBackgroundProviderImpl.inputFieldShareAlert`), so the
`dp(22)` radius plus 7-9dp drawable padding drew them as floating rounded islands. 9.6.6 had no such
containers. Bottom-anchored bars → `setRadius(0)`/`setPadding(0)`; the view padding still insets
content. **Exception:** `ChatAttachAlert.topCommentContainer` is `MATCH_PARENT` with no margins inside
a container padded only by `backgroundPaddingLeft` (`containerView.setPadding(backgroundPaddingLeft,
0, backgroundPaddingLeft, 0)`), so it is flush with the sheet top and takes `dp(12)` top corners
rather than going square. Check that alignment before flattening any other sheet-top bar.

Note `setRadius(tl, tr, br, bl, forceBottomZero)` zeroes the bottom radii when the flag is true, so
the device-rounded-corner values passed at ChatAttachAlert 2183 only reach `shaderRadii`.

### Checked and already classic — do not "fix" these

Verified 2026-12-21; each was suspected modern chrome and turned out fine:

- **Emoji tab strip**: `EmojiTabsStrip.isGlassDesign` is `final`, set only by constructor, and all
  four call sites use overloads defaulting it to `false`. 9.6.6 has no such flag. Already classic.
- **Section radius**: `ExteraConfig.sectionRadius` defaults to `0f` and `sanitizeSectionRadius`
  keeps 0, so sections were already unrounded; only the 12dp inset was modern (now zeroed).
- **Drawer enablement**: `navigationDrawer` defaults `true` and `bottomNavigationBarMode` is `HIDE`,
  so the classic side menu is already the default navigation.
- **Avatar corners**: `avatarCorners = 28f` at size 56 yields radius = size/2, i.e. a circle — the
  classic shape, not a squircle.
- **extera drawer extras** (account picker, theme toggle, proxy button, rounded unread badges) are
  extera features rather than Telegram redesign chrome; rounded badges are classic anyway. Keep.
- **Glass colour tokens**: handled by `Theme.fallbackKeys` (see constraint 3).
- **Emoji search box**: `box.setBackground(Theme.createRoundRectDrawable(dp(18),
  key_chat_emojiSearchBackground))` — 9.6.6 line 682 is the same radius and key. The added
  `setClipToOutline`/`setOutlineProvider(…dp(18))` clip to that same shape, so they are harmless.
- **`ChatActivityEnterView` shapes**: the audio/video button is `size=40, r=20`, `SendButton`'s
  `setRadius(dp(22))` is a circle at its normal size, and the record lock/period drawables use
  `DEFAULT_HEIGHT/2`. All circles/pills already. Its panel background is flat
  `key_chat_messagePanelBackground`; `ChatActivity` creates no glass surface for it.
- **`ChatActivityBlurredRoundButton`**: radius is `BUTTON_SIZE/2f` — a circle, the classic shape.
- **`DialogCell`**: the only `addRoundRect` uses the thumb image's own `getRoundRadius()`. No
  modern chrome.

### Lock keypad (resolved 2026-12-21, `[classic] #134`)

`PasscodeView` is **not** on forkgram's pin list, so the cut must be re-applied after every bump.
13.2.2 wrapped all 12 keys in QR-screen glass: a `GlassSourceBitmap` blur source, a `QrGlassButton`
wrapper drawing `QrGlass.drawSheenRound` + `drawRim(RIM_BIG)`, and `setClipChildren(false)` on two
containers because the rim reached ~2dp past the button bounds.

9.6.6 (our reference branch, line 755) uses `frameLayout.setBackgroundResource(R.drawable.bar_selector_lock)`
— an oval `#78ffffff` ripple, transparent at rest — and has no `setClipChildren` at all. Restored that
and deleted 131 lines: the six glass fields, `createGlass`, `QrGlassButton`, the `onSizeChanged`
low-res copy, the `onDraw` glass blit, and nine now-unused imports.

Note: forkgram's own note says "flat `createSimpleSelectorRoundRectDrawable` keys". Our 9.6.6 evidence
says `bar_selector_lock`. **Use the 9.6.6 value** — that branch is this project's visual truth.

### Branding and credits (2026-12-21)

- Every user-visible `exteraGram` title in `values/extera.xml` is now `Re:Ext` (14 strings).
- `LocaleUtils.getAppName()` fallback returns `Re:Ext`.
- `MainPreferencesActivity` Links section gained **Developer → @h3cknn**
  (`https://github.com/realheckerrr-bit`) and **Credits**, a dialog naming exteraGram as the base and
  forkgram classic as the source of the restored interface, each button opening its own repo.
  **Source Code** now opens `https://github.com/realheckerrr-bit/ReExt`.
- `SessionCell` / `SessionBottomSheet` accept `"re:ext"` as well as `"exteragram"`, otherwise our own
  sessions lose their app icon once the reported name changes.

**Left intact on purpose** (attribution, not titles): the GPL copyright headers, `AppIcon.AUTHOR_SELF`
and the `"exteraGram"` icon-author strings in `GeneratedAppIcons` (extera made those icons),
`AppUtils.getVersionText()`'s "based on @exteraGram" line, and real Telegram handles
(`@exteraGram`, `@exteraForum`, `@exteraDevLog`, `@exteraOwner`, `@exteraPlugins`).

### Pinned bar / `blockpanel` — measured, deliberately not restored (2026-12-21)

forkgram pins `blockpanel.{mdpi,hdpi,xhdpi,xxhdpi}.png`; our tree has only `blockpanel_shadow.webp`,
which **nothing references** (dead asset). Measured:

| asset | mdpi | xxhdpi | meaning |
|---|---|---|---|
| 9.6.6 `blockpanel.png` | 2×50 | 6×150 | 9-patch, ~48dp content — the whole 50dp pinned bar incl. its top shadow |
| 9.6.6 `blockpanel_shadow.png` | 1×2 | 3×6 | 1dp × 2dp soft gradient strip |
| ours `blockpanel_shadow.webp` | 1×11 | 3×51 | 11dp vs 17dp — mismatched across densities, but unused |

The structures differ fundamentally: 9.6.6 adds `pinnedMessageView` straight to `contentView` at a
fixed 50dp with the 9-patch as its background; 13.2.2 puts it in `ChatActivityTopPanelLayout`, an
animated multi-entry container (pinned + group call + pending requests) at 48dp per entry. A
fixed-height 9-patch cannot back that without breaking the animation.

`ChatActivityTopPanelLayout` **already carries a ReExt9 cut** — `setRadius(0)` and bounds pinned to
the clip, so the bar is a full-width flat strip, not a floating pill. The only residual delta is
that 13.2.2 separates entries with a hard 1px `Theme.forcedDividerPaint` line where 9.6.6 had a ~2dp
soft gradient. **Deliberate deviation**: restoring the gradient means either restructuring the
animated panel or replacing the per-entry divider draw, neither verifiable without a device.
Revisit only with device QA in hand.

### GitHub in-app updater (added 2026-12-23, superseded by the 2026-12-27 section below)

`com.exteragram.messenger.updater.GithubUpdater` (new file) implements the in-app updater backed by
the developer's GitHub repo `realheckerrr-bit/ReExt`:

- Lookup: `https://api.github.com/repos/realheckerrr-bit/ReExt/releases/latest`
  (constants `OWNER=realheckerrr-bit`, `REPO=ReExt`; releases page
  `https://github.com/realheckerrr-bit/ReExt/releases`).
- CI (`.github/workflows/build-reext9-1322.yml`) publishes, on every build, a release with tag
  `v13.2.2-reext-<run_number>` and name `Re:Ext v13.2.2 (Build #<n>)`, attaching the built APKs
  (files `TMessagesProj/build/outputs/apk/**/*.apk`). All builds share versionName 13.2.2, so newer
  builds are detected via the tag build number and the GitHub `published_at` time.
- Version/build are parsed from the tag (`v<version>-reext-<build>`); the version is also read from
  the release name/tag.
- Asset selection prefers an APK whose name contains one of the device's supported ABIs
  (`Build.SUPPORTED_ABIS`), falling back to the largest `.apk`.
- Newer detection (`ReleaseInfo.isNewerThanInstalled`): versionName semver-style first; if equal,
  a build installed through the updater (prefs `reext_updater`: `downloaded_build`, `downloaded_at`)
  wins via build number; otherwise the GitHub `published_at` is compared with the installed
  package's `lastUpdateTime`.
- Download: HTTP via `HttpURLConnection` with progress and cancel support; the APK is saved under
  `getExternalFilesDir("updates")` with the tag prefix to avoid stale asset collisions
  (`getDownloadedApk`).
- `UpdateAppAlertDialog` gained a constructor taking `GithubUpdater.ReleaseInfo`
  (`UpdateAppAlertDialog(Activity, GithubUpdater.ReleaseInfo, int)`). The done button shows
  "Download Now"/"Update Now" and switches to "Downloading N%..." while downloading
  (`AppUpdateDownloading`). On completion the build is marked downloaded
  (`GithubUpdater.markBuildDownloaded`) and the APK is installed via the new
  `UpdaterUtils.installUpdate(Activity, File)` overload (standard install dialog/PackageInstaller
  flow). Dismissing the sheet cancels the download.
- `LaunchActivity.checkAppUpdate` now uses the GitHub flow; the 30-minute / 1-hour throttling is
  preserved. The legacy Telegram-channel check is kept as `checkAppUpdateOld`.
- Preferences screen: the Links section gained a "Check app update" row
  (`PreferenceItem.CHECK_UPDATES`) that forces an update check.
- The workflow build step now passes `GH_TOKEN: ${{ github.token }}` so the plugin-analyzer
  download can authenticate (fixes the CI failures caused by GitHub rate limits).

## 2026-12-24 - classic batch, settings cleanup, agent PR workflow, GitHub issues

- `f1cde55a`: classic UI batch (flat headers in ~60 activities via `BaseFragment` /
  `SimpleActionBar` / `ThemeBind`, `DialogsActivity` / `DialogsAdapter`, `DialogCell`,
  `CallLogActivity`, `ChannelAdminLogActivity`, `ManageLinksActivity`, `TwoStepVerificationActivity`,
  `SharedMediaLayout`, `TopicsTabsView` #34/#102, `FilterTabsView` #79, `CaptionPhotoViewer` #24,
  `PollVotesAlert` #39, `PeerStoriesView` #37, `DialogStoriesCell` #80 partial, `Theme` #112/#116,
  `LiteMode` #107, `RecyclerListView` section radius 0, `SettingsActivity`, `PostsSearchContainer`)
  and removal of the exteraCommunity card / community entries from `MainPreferencesActivity` plus
  the Support / Boosty / keeper / wallet / donate rows from `OtherPreferencesActivity` (sheet classes
  kept for other entry points).
- PR #1 (`80d2040a`, agent3): `DialogStoriesCell` remaining #80/#82/#87, `AlertsCreator` classic
  inline `OpenUrlAlert2` dialog (#63), `SharedPhotoVideoCell2` #60 comment alignment.
- PR #2 (`b9aa701d`, agent2): `PhotoViewer` #24/#99/#123 and new `PhotoViewerBlurDrawable` (classic
  mute chip, 48dp send button, flat editor toolbar ripples/70dp items, no liquid-glass skins,
  keyboard geometry, video control visibility).
- PR #3 (`13e98e49`, agent1): `AudioPlayerAlert` #120 (panel height helper, my-list unsave/delete,
  noforwards sync, `TL_getSavedMusic` retry) and `ChatAttachAlertAudioLayout` #119 (classic flat 56dp
  search bar with opaque backdrop/hairline, auto-refresh menu off by default, no embedded-cover
  parsing).
- Workflow: agent branches use the `reext-13.2.2-ui-agentN` suffix, are pushed to GitHub and merged
  through PRs; local `reext-13.2.2-ui` is reset/synced to `origin/reext-13.2.2-ui` after merges.
  The local `remote.origin.fetch` refspec was repaired to the standard branches refspec.
- Backlog now tracked in GitHub issues #5-#19: #5 README refresh (done via PR #20), #6 this
  handover, #7-#17 remaining classic cuts (ProfileActivity, ChatActivity, DialogsActivity, ActionBar,
  attachments, Components, Cells, Business, settings/auxiliary activities, stories/recorder,
  PhotoViewer follow-ups), #18 device QA + over-the-top update check, #19 final CI build check.
  Known issue #4 was a closed Quickdraw tracker.
- CI: run `51590240786` in progress on `4689d06c` (final head after docs PRs remains docs-only, so it
  does not cancel the build). Docs-only pushes are skipped by the workflow paths-ignore.

## 2026-12-24/26 - classic backlog batch completed (PRs #22-#50, #55, #57, #59, #61)

All classic-cut tracker issues #7-#17, #33 and #36-#40 were implemented as focused PRs (each merged
through a PR after a green branch CI run, then worktree/branch deleted and main pulled):

- #22 (`7b8d26e5`): expose `hasClassicSolidHeader` for `BaseFragmentSimpleGlass` (CI fix).
- #23 (`b34a04a2`, #14) business screens remaining flat layouts; #24 (`4221fa43`, #13) cells diffs;
  #25 (`9bfbf0c8`, #10) ActionBar components; #26 (`207200e9`, #12) components diffs;
  #27 (`61d4c998`, #15) settings and auxiliary activity flat cuts; #28 (`5eff662c`, #9) classic
  dialogs flat UI; #29 (`ecab3199`, #17) PhotoViewer classic send icon + 3-arg `enableStickerMode`;
  #30 (`46f3399a`, #16) story recorder and caption cuts; #31 (`2d70fd18`, #11) attachment picker and
  preview flat cuts; #32 (`e2606331`, #7) flat profile story bottom bar; #34 (`b2ba2836`, #33) fix
  settings drawer/links opening own profile; #35 (`d4ecbbb8`, #8) full-width flat chat input bar and
  chat chrome cuts; #41 (`34fea121`, #36) compose shadow, classic pull-down bottom panel, bot keyboard
  background; #42 (`5b26a536`, #37) classic message-panel send/voice controls; #43 (`b713d129`, #40)
  settings gray header, QR share flat controls, account hint, profile gifts anchoring; #44
  (`47a1f3c3`, #39) RichEditor and RichEditorToolbar flat cuts.
- #46 (`fd754a1a`, #38): classic flat chat chrome controls in the existing 13.2.2 layouts - flat
  `BotCommandsMenuContainer` fallback (opaque window background + sheet shadow, offset refresh, no
  outline clip), no frosted mention/controls backgrounds, flat inline 48dp channel-bar icons with no
  glass capsules/accent pill and classic 8dp-radius full-width Start button, solid 42dp side controls
  with `floating_shadow` + `key_chat_goDownButton`, flat action-mode Reply/Forward/Select text
  buttons, underline hashtag tabs, flat topics tabs. Preserved `BotCommandsMenuContainer`/
  `MentionsContainerView`/`ControlsView` setters, public `ChatActivityChannelButtonsLayout` APIs,
  Extera select button and long-press forward. Deeper architecture parity deferred to #45.
- #48 (`4a49d185`, #47): removed the `PERFORMANCE_CLASS_LOW` gate around `TextMessageEnterTransition`
  in `ChatListItemAnimator` and flattened the four `CommunitySheet` lists with `setSections(0, 0, false)`.
- #50 (`be1f6d05`, #49): `ContactAddActivity` restored to the classic pre-12.0 flat white
  `ScrollView` + `LinearLayout` form - 60dp avatar (`ExteraConfig.getAvatarCorners(60)`), classic
  20dp name/status header at 80dp offset, underlined `EditTextBoldCursor` first/last/note fields with
  classic margins and note bottom-padding alignment, inline `infoTextView` and share-phone
  `CheckBoxCell` (checked by default), classic photo `TextCell` rows added directly to the layout
  with `TransitionManager` visibility updates, `ThemeBind` dynamic colors/selectors. Notes still use
  `contactNoteLengthLimit`, `MediaDataController.getEntities`, `addContact(user, note, ...)` and
  `focusNotes`; kept simpleActionBar done button, weak observers, `imageUpdater`, `getResourceProvider`,
  `isSupportEdgeToEdge`, `getListViewForSimpleGlass` (returns null), `onThemeColorsChanged`,
  `addThemeColorKeys`. Avatar info text (hidden/visible phone) is updated in `updateAvatarLayout()`;
  `updateCustomPhotoInfo()` runs `TransitionManager` and toggles `oldPhotoCell` visibility. Note:
  classic forkgram had no notes field; the underlined note field is a Re:Ext-only preservation of
  13.2.2/Extera note editing.
- #51 (`142c0161`) and #52 (`9ccf019a`): docs-only refreshes (skipped by CI path-ignore).
- #55 (`5367efae`, issue #54): solid `LPhotoPaintView` editing toolbar (#148) and classic
  `TextMessageEnterTransition` landing position.
- #57 (`af8f7ae1`, issue #56): classic profile rating-badge offsets and collectible gift pattern
  anchor.
- #59 (`8cbaf4c4`, issue #58): `CaptionContainerView` classic flat emoji panel (removed
  `glassDesignForEmojiView = true`).
- #61 (`72dc9d7f`, issue #60): `ProfileActivity` restored the classic static saved-music
  row (`musicRow`/`VIEW_TYPE_MUSIC`, `ProfileMusicView.setStaticMode(true)`, tap opens
  `onSavedMusicClick()`), wired in click/`isEnabled`/`getItemViewType`/`fillPositions` and
  `updateColors`, and removed the hidden modern header `musicView`/`balanceView` overlay wiring
  (`updateMusicPosition()`, `setParentExpanded`, glass factory, addView, color/visibility updates).
  Extera `NowPlayingCard`/now-playing rows stay independent; `ProfileBalanceView` and
  `ProfileWalletCardDialog` remain in the tree but are no longer created from `ProfileActivity`.
- Release/push behavior: the workflow builds pushes to `reext-13.2.2-ui` (except docs-only) with
  concurrency group `reext9-1322-<ref>` and `cancel-in-progress`, so a later push can cancel an
  in-progress main run; `workflow_dispatch` feature-branch runs verify a branch and also publish a
  release because every successful run runs the release step with tag `v13.2.2-reext-<run_number>`.
  Consequence: feature-branch verification builds (#50, #51, #52, #55) exist as releases; the
  authoritative build is the newest successful main push run (verified below), which the updater
  picks via `releases/latest`.
- Final main build: run `51970644181` (Build #57) on `72dc9d7f` - success, release
  `v13.2.2-reext-57` published as latest. Final main worktree clean, synced to origin.
- Open: #45 (deeper ChatActivity architecture parity), #18 (device QA + OTA update check).
  Audit issue #53 closed after the follow-up cuts landed (audit subagent was unavailable at the
  provider usage limit; manual diff/marker audits covered the classic ProfileActivity marked diff
  and frozen/non-frozen files). No remaining pure visual classic cut beyond the deferred #45
  architecture work was found. Device QA (#18) remains the open visual verification step.

## 2026-12-27/29 - classic slice 1, official badges, updater/channels, remote config

Four scoped PRs merged on top of `72dc9d7f`; all source work went through issue worktrees, branch
CI, PRs and main-branch CI, with worktrees/branches removed after merge.

### Classic slice 1 (#63, PR #64, merged `825d20ca`; merge commit `6637f673`)

- Bottom channel bar restored to classic 51dp / 67dp geometry inside the existing 13.2.2
  `ChatActivity` + `ChatActivityChannelButtonsLayout`: 51dp `bottomChannelButtonsLayout` in
  `chatInputBubbleContainer`, `bottomOverlayStartButton` fills height with 8dp margins (classic 8dp
  full-width button), start-button visibility drives `setStartButtonVisible` + input-island height,
  classic channel hints positioned at `offset + 51 - 8.66dp` with joint `-24 + 7.33f`, channel text
  top offset `-dp(2)`.
- `getClassicInputBarSolidHeight()` subtracts the compose-shadow intrinsic height from 51dp;
  `getInputIslandMinHeight()` adds `dp(16)` while the channel start button is visible; the compose
  bar no longer uses the 48dp minimum inside the classic solid bar. No ChatActivity public APIs or
  Extera features removed.
- Main CI run `52149562185` green on `825d20ca` (old workflow published Build #59, now retroactively
  marked Beta prerelease); #63 closed and #45 updated with the remaining slices.

### Official Re:Ext source badges (#65, PR #66, merged `7624ac07`; branch commit `a1a841c7`)

- `BadgesController.kt`: Telegram channels `5704846399` and `5956064263` receive the client-side
  official Re:Ext badge, using `BadgeDTO(5253643754979494754L, null)` so the localized
  `R.string.OfficialChannel` bulletin with the channel title is shown with no supporter/upgrade
  button. Channels count as extera-like via `isExtera`; `getDefaultBadge` returns the badge for
  chats as well.
- Cosmetic only: does not interact with Telegram server-side verification.
- Branch CI run `52150321203` green (old workflow published Build #60 from the feature branch, now
  retroactively marked Beta prerelease). PR #66 merged and #65 closed; channel list is now dynamic
  via #69/#70 below.

### In-app updater, stable/unstable channels, beta marking (#67, PR #68, merged `3cf07e6c`; branch commit `37601826`)

- Workflow `.github/workflows/build-reext9-1322.yml`:
  - `workflow_dispatch` input `channel` = `auto|beta|stable`; `auto` reads repo variable
    `REEXT_RELEASE_CHANNEL` (fallback `beta`, currently set to `beta`).
  - Only pushes to `refs/heads/reext-13.2.2-ui` publish a release; feature-branch runs are
    artifact-only. Beta builds publish `prerelease: true` and title
    `Re:Ext v13.2.2 Beta (Build #N)`; stable builds publish non-prerelease
    `Re:Ext v13.2.2 (Build #N)`.
  - Gradle props `-PreextBuildNumber=<run_number>` / `-PreextBeta=<true|false>` become
    `BuildConfig.REEXT_BUILD_NUMBER` / `REEXT_BETA` and `BuildVars.REEXT_BUILD_NUMBER` /
    `BuildVars.REEXT_BETA` (initialized before `LOGS_ENABLED` so prefs defaults can read them).
- Beta marking: `ExteraConfig.unstableUpdates by BooleanPref(BuildVars.REEXT_BETA)`; Settings header
  (`HeaderSettingsCell`) and `AppUtils.getVersionText()` append " Beta"; update dialog/banner titles
  use the Beta wording/strings (`ReExtAppUpdateBeta`).
- `GithubUpdater`: reads `releases?per_page=50`, filters prereleases for stable channel and picks
  the newest eligible release for unstable; `ERROR_NO_STABLE_RELEASE` handled in `LaunchActivity`
  with `ReExtNoStableRelease`. Pending release persisted under prefs `reext_updater`
  `pending_release` (`setPendingRelease`/`getPendingRelease`/`clearPendingRelease`), validated as
  newer than installed and hidden when prerelease + unstable off. Newer check compares
  `BuildVars.REEXT_BUILD_NUMBER` against the release build number. Downloads validate expected size,
  SHA-256 digest and APK package name (`isApkReady` for UI, `isUsableApk` on background thread)
  before renaming the `.part` file.
- `UpdaterUtils`: `canRequestPackageInstalls()` prompt on API 26+, `install_in_progress` pref so
  `UpdateReceiver` relaunches after self-update, failure alerts/notifications, UI-thread error
  alerts. `UpdateLayout` renders the GitHub pending release banner (download/cancel/update/open
  dialog) and `UpdateAppAlertDialog` handles download -> verify -> install and dismiss cleanup.
- `MainPreferencesActivity`: Links rows "Unstable updates" toggle (clears pending release, resets
  throttle, posts `appUpdateAvailable`) and "Check app update".
- All historic releases (Build #4-#60, including those published by feature-branch runs of the old
  workflow) were PATCHed to `prerelease=true` and renamed `Re:Ext v13.2.2 Beta (Build #N)`.
  Side effect found on device: pre-#67 updaters call `/releases/latest`, which ignores
  prereleases and started returning `404` (`UNKNOWN GITHUB API ERROR 404`). Tracked as #71 and
  fixed by keeping the first fixed-updater main build as a non-prerelease release titled
  `Re:Ext v13.2.2 Beta (Build #N)` (bootstrap for `/releases/latest`). `parseRelease` marks any
  release whose name/tag contains `Beta` as prerelease-like, so the new stable channel still
  hides it; future beta builds stay `prerelease=true`.
- Branch CI run `52151951247` green on `37601826`; PR #68 merged as `3cf07e6c`. Main CI run
  `52154005709` on `3cf07e6c` finished green and published `v13.2.2-reext-63`
  (`Re:Ext v13.2.2 Beta (Build #63)`, release id `499905598`, APK
  `ReExt-13.2.2-full-arm64-v8a.apk`, sha256
  `37da8ef0624283a2c45c7dd0a37d3d8c6ff20677599df41bb95382f8b6d76f4a`) as a prerelease.
- Bootstrap swap (#71): release `499905598` was PATCHed to `prerelease=false`, release
  `499871766` (Build #60) restored to `prerelease=true`; `GET /releases/latest` returns
  `v13.2.2-reext-63` with HTTP 200 while `parseRelease` still marks #63 beta from the `Beta`
  title/tag. #71 and #67 closed.

### Dynamic remote config (#69, PR #70; branch commits `6a487c74` + `2ce2cea` + `7d6e4f07`)

- Orphan branch `reext-config` (commits `e5eefbd8`, `34d016ef`) hosts `reext.json` + `README.md`
  with schema and rules. It is separate from `reext-13.2.2-ui` so config edits never trigger the
  APK workflow or get overwritten by app history. Raw config URL and jsDelivr mirror verified HTTP
  200.
- `com.exteragram.messenger.config.ReExtRemoteConfig`:
  - Fetches `reext.json` from raw.githubusercontent, github raw, then jsDelivr; 10s connect/read
    timeouts, 256 KB limit, accepts only HTTP 200; validates JSON object, `schemaVersion` 1..1
    (`SUPPORTED_SCHEMA_VERSION = 1`), and that `officialChannels` (when present) is an array.
  - Caches raw JSON, `last_success`, `last_attempt` in prefs `reext_remote_config`; single-flight
    background fetch; refresh on start (`ExteraServices` -> `ReExtRemoteConfig.init()`) and when
    returning to foreground (`ApplicationLoader.onActivityStarted` -> `refreshIfStale()`) if older
    than 6h; retry failures after 10 min; keep cached/built-in data on failure.
  - Typed getters (`getString`, `getBoolean`, `getInt`, `getLong`, `getStringList`) with dotted-path
    support for future content/flags; `getConfig()`; listeners notified on UI thread when the config
    changes; `RefreshCallback.onFinished(success, updated)` also on UI thread.
  - Official channels: defaults `5704846399`, `5956064263` when key omitted; `[]` disables; entry
    fields `id`, optional `documentId` (default `5253643754979494754`), optional `text` (`null` ->
    localized OfficialChannel bulletin; `{name}` placeholder supported).
- `BadgesController` resolves official channel badges from `ReExtRemoteConfig`, adds a config
  listener that calls `notifyBadgesChanged()`, and keeps `REEXT_OFFICIAL_BADGE` /
  `DEFAULT_DOCUMENT_ID` for compatibility.
- `MainPreferencesActivity`: Links row "Refresh remote config" (`R.drawable.msg_retry`, value
  `reext-config`) calls `ReExtRemoteConfig.forceRefresh` and shows a bulletin for updated /
  up-to-date / failed; strings `ReExtRemoteConfigRefresh/Updated/UpToDate/Failed` in `extera.xml`.
- Branch CI run `52154284032` on `7d6e4f07` finished green (artifact-only; publish step skipped).
  PR #70 merged as `5c0b8baa`; main CI run `52489638522` on `5c0b8baa` finished green in 22m51s
  and published `v13.2.2-reext-65` (`Re:Ext v13.2.2 Beta (Build #65)`, release id `502162140`,
  prerelease; APK `ReExt-13.2.2-full-arm64-v8a.apk`, sha256
  `32b88825491baf7500a981036d4f4a60db7d9eae4a7038406d0b3ab17f64150c`). #69 closed. Data only: no
  code, downloads, installs or plugin config in remote config; client-side badges are cosmetic
  and independent of Telegram server verification.

### Remote official-user badges (#74, PR #75; branch commit `3f3e3de5`)

- `ReExtRemoteConfig`: new key `officialUsers` (`KEY_OFFICIAL_USERS`), `OfficialUser` model
  (`id`, `documentId`, `text`), validation that `officialUsers` is an array when present,
  `parseOfficialUsers` (positive numeric IDs only, defaults `documentId` to `5253643754979494754`,
  blank text becomes `null`), cached list updated on cache load and refresh, `getOfficialUsers()`,
  `getOfficialUser(long)`, `isOfficialUser(long)`. `schemaVersion` stays `1`; omitted/empty list
  means no remote user badges; older builds ignore the unknown key.
- `BadgesController`: `officialUserBadge`, `getReExtOfficialUser`, `isReExtOfficialUser`; for
  `TLRPC.User`, `getBadge` and `getDefaultBadge` return the remote official user badge before the
  developer/API badge while `isExtera(id)` remains channel/developer-only (no user/chat ID
  collision). `hasCustomBadge` returns false for official users; `openProfileBadge` shows the
  badge bulletin using the localized `R.string.ReExtOfficialUser` fallback and no
  supporter/donate button, and official user badges do not grant supporter/developer status.
- `TMessagesProj/src/main/res/values/extera.xml`: new string `ReExtOfficialUser` =
  `**%1$s** is an official **Re:Ext** account.`
- `reext-config` branch updated: `reext.json` now includes `"officialUsers": []`; `README.md`
  documents `officialUsers`, ID rules and the no-secrets rule. Raw content verified with members
  `schemaVersion,officialChannels,officialUsers`.
- Branch CI run `52494265664` on `af1b46e5` (same tree as `3f3e3de5`; message-only amend)
  finished green (artifact-only; publish step skipped). PR #75 merged as `2a013f29`;
  main CI run `52497781056` finished green in
  18m10s and published `v13.2.2-reext-67` (`Re:Ext v13.2.2 Beta (Build #67)`,
  release id `502216291`, prerelease; APK `ReExt-13.2.2-full-arm64-v8a.apk`, sha256
  `99a20073ef790785926e31f01e6b2e305a526057a9ddb3aa374fe0f027982054`). #74 closed after main verification. Docs-only PR for the README/REEXT9 update is
  skipped by `paths-ignore`.

### Classic bottom action area parity (#45 slice 2, PR #77; branch commit `df09979b`)

- `ChatActivity`: wrapped `bottomChannelButtonsLayout` in an outer `bottomOverlayChatHost` so the
  inner bar keeps its logical visibility contract (composer/action gates and
  `BOTTOM_OVERLAY_CHAT_CONTAINER` side effects unchanged) while the host hides all visuals; mapped
  classic collapsed state via `isBottomActionAreaCollapsed()` (`host GONE && inner VISIBLE &&
  enterView != VISIBLE && bottomOverlay != VISIBLE`) and `isBottomAreaHidden()` used in layout/draw
  sites, `shouldCollapseInputIsland`, `shouldHideInputIslandBackground` and
  `calculateInputIslandHeight`.
- Added classic `hideBottomButton` (hides the whole action bar including Join/Unmute while keeping
  the composer) and `hideChannelMuteButton` (hides Mute/Unmute text in subscribed broadcast
  channels while keeping the channel-menu toggle) prefs in `ExteraConfig` /
  `ChatsPreferencesActivity` after `BOTTOM_BUTTON`, with strings `HideBottomButton`,
  `HideBottomButtonInfo`, `HideChannelMuteButton`, `HideChannelMuteButtonInfo`.
- Suggested posts row moved into the channel header submenu (`open_subscriber_suggestions = 78`,
  `R.drawable.input_message`, `R.string.PostSuggestions`); click routes through
  `openSubscriberSuggestions()` and closes/moves the bottom bar like classic. Direct button content
  description uses `R.string.PostSuggestions`; `GIFT_BUTTON_ENABLED=false` gate preserved.
- Collapse-state changes request layout and notify bottom-item visibility; inner-bar GONE gate still
  uses `isBottomButtonHidden()`.
- Branch CI run `52507861434` on `df09979b` finished green (artifact-only; 25m12s). PR #77 merged
  as `d583a9ad`; main CI run `52512141592` finished green and published
  `v13.2.2-reext-69` (`Re:Ext v13.2.2 Beta (Build #69)`, release id `502315623`, prerelease; APK
  `ReExt-13.2.2-full-arm64-v8a.apk`, sha256
  `f04fb6ffe157680a114b87a68f6d23a39ece68d11254a9e9ac34da7feef31100`).

### Classic `ChatActivity` chrome slices 3 and 4 (#45, PRs #79 and #80)

- PR #79 (branch `reext-13.2.2-ui-issue45-actions`, branch commit `054be8e7`, merged `5e30e5a8`,
  issue #45 slice 3): restored the classic solid action-mode bar and button anchors in
  `ChatActivity` while preserving the 13.2.2 action-mode architecture (transition guards, panel
  collapse helpers and `bottomMessagesActionContainer` behaviour adapted in place). Branch CI run
  `52512378603` green (artifact-only). Main CI run `52515646873` on `5e30e5a8` green and
  published `v13.2.2-reext-71` (`Re:Ext v13.2.2 Beta (Build #71)`, release id `502352934`,
  prerelease).
- PR #80 (branch `reext-13.2.2-ui-issue45-sidecontrols`, branch commit `ac8c17a7`, merged
  `7a2a4da8`, issue #45 slice 4, final slice): replaced the modern side-control controller in the
  classic path with standalone 42dp page-down / mention / search control views
  (`ChatActivitySideControlsButtonsLayout`, `ChatActivityClassicSideControlView`,
  `ChatActivityBlurredRoundButton`): classic 46x61 / 66x61 side-control frames with 42dp solid
  circles, 200ms slide/stack formulas, page-down counter progress, mention text badge, classic
  loading colour and `dp(5)` bottom offset. Public APIs preserved. Branch CI run `52517929775`
  green (artifact-only). PR #80 merged and #45 auto-closed. Main CI run `52520813615` on
  `7a2a4da8` green and published `v13.2.2-reext-73` (`Re:Ext v13.2.2 Beta (Build #73)`, release id
  `502377035`, prerelease; APK `ReExt-13.2.2-full-arm64-v8a.apk`, sha256
  `1ff132af4107d65aa8360eb3e6371a805088fa0e701c8ec22f9cc0666c5eb1f9`, size `87710371`).

### Classic attach strip, location inset, archive pull refresh, updater fix (#82, #83, #85; PRs #84/#86/#87/#88)

- PR #84 (branch `reext-13.2.2-ui-issue83-locationstrip`, branch commit `69669bde`, merged
  `31676147`, issue #83): `ChatAttachAlertLocationLayout.getDefaultBottomInset()` now returns
  `Math.max(listPaddingBottom, parentAlert.getTypeButtonsHeight()) + dp(8)` when tabs are present
  (forkgram classic `[classic] #156`), so location cards and buttons clear the classic 84dp
  attach-type strip. No `ChatAttachAlert.java` changes were needed. Branch CI run `52737594936`
  green (artifact-only, 21m07s); main CI run `52741595826` green and published
  `v13.2.2-reext-75` (`Re:Ext v13.2.2 Beta (Build #75)`, prerelease, asset `87710367` bytes).
- PR #86 (branch `reext-13.2.2-ui-issue85-archivepull`, branch commit `74e95a85`, merged
  `17f0075f`, issue #85): `DialogsActivity.toggleArchiveHidden` now calls `updatePullState()` in
  the `dialogCell == null` branch so the archive pull-to-reveal state refreshes when the archive
  row disappears while the menu is open (forkgram classic `[classic] #124`). Branch CI run
  `52745807466` green (artifact-only, 22m08s); main CI run `52750097432` green and published
  `v13.2.2-reext-79` (`Re:Ext v13.2.2 Beta (Build #79)`, prerelease, asset `87710667` bytes).
- PR #87 (merged `937d0cc8`): fixed the updater crash when opening the installer from the update
  sheet.
- PR #88 (branch `reext-13.2.2-ui-issue82-attachstrip`, branch commit `f5b71fb0`, merged
  `312e5cce`, issue #82): replaced the modern `GlassTabView` attach strip/floating capsule in
  `ChatAttachAlert` with the classic 9.6.6 flat 84dp bottom strip and classic `AttachButton` /
  `AttachBotButton` rendering; added the seven canonical attach lottie resources
  (`attach_gallery`, `attach_music`, `attach_file`, `attach_contact`, `attach_location`,
  `attach_poll`, `todo_attach`) and classic `Theme` attach drawables/aliases without touching
  `Theme.fallbackKeys`. Preserved Re:Ext/Extera tab ordering and all tabs, counters, premium
  badges, attach bots, poll-attach mode, camera FAB 84dp offset behavior, preferences, and
  public/protected API signatures (including `AttachButtonBase` / `glassTabView` compatibility).
  Branch CI run `52763128996` green (artifact-only, 16m55s); main CI run `52774944339` green
  (22m23s) and published `v13.2.2-reext-81` (`Re:Ext v13.2.2 Beta (Build #81)`, prerelease,
  release id `504113231`, asset `87723137` bytes). No device QA was performed (compile-only, #18).
- Remaining work is #18 (device visual QA and over-the-top update check). CI continues to verify
  compilation, signing, and artifact/release upload only.

### Classic flat UI follow-ups, Members refresh, About bio fade and docs (#89, #90, #92-#94; PRs #89/#91/#95/#96)

- PR #89 (docs, merged `22eee0a8`): refreshed `README.md` and `REEXT9.md` for the PR #84/#86/#87/#88
  batch and Build #81; the docs-only main push was skipped by `paths-ignore`; branch CI run
  `52783636658` green (artifact-only, 18m45s).
- PR #91 (branch `reext-13.2.2-ui-issue90-membersrefresh`, branch commit `825bbd06`, merged
  `66bc3faa`, issue #90): `SharedMediaLayout` re-binds visible Members tab rows in place via
  `AndroidUtilities.updateVisibleRows(...)` when the same `chatInfo` refreshes with the same nonzero
  member count, so a tap spanning `UPDATE_MASK_STATUS` is not cancelled by a full adapter reset;
  real joins/leaves/empty states still call `AndroidUtilities.notifyDataSetChanged(...)`. Branch CI
  run `52792255685` green (artifact-only, 23m29s). Main push run `52822127828` was cancelled by the
  concurrency group when #95 merged; PR #91 merged and #90 auto-closed.
- PR #95 (branch `reext-13.2.2-ui-issue93-aboutfade`, branch commit `a1d35475`, merged `c77b49bb`,
  issue #93): `AboutLinkCell` restored the classic collapsed-bio bottom fade: a 12dp
  `gradient_bottom` shadow tinted with `Theme.key_windowBackgroundWhite` via `ThemeBind` and
  `updateColors()`, alpha `(1 - expandT)^2` while expanding, drawn before the bio container. Branch
  CI run `52797767646` green (artifact-only, 26m43s). Main push run `52822177968` was cancelled by
  the concurrency group when #96 merged; PR #95 merged and #93 auto-closed.
- PR #96 (branch `reext-13.2.2-ui-issue94-flatscroll`, branch commit `4a9a3b26`, merged `b2679a7b`,
  issue #94): converted `ChatEditTypeActivity`, `ProxySettingsActivity` and `LinkEditActivity` from
  `SectionsScrollView` cards to classic flat plain `ScrollView` layouts with manual classic solid
  headers (protected `getScrollViewForSimpleGlass()` override signatures preserved and returning
  `null`). ChatEditType restores white/gray containers, selector rows, join/save row backgrounds and
  the classic info/help divider updates in `updatePrivatePublic()`/`checkUserName()`. ProxySettings
  restores the white flat input card with all six existing fields (including field name), 64dp
  rows, `EditTextBoldCursor` hint/line/focus styling, while preserving validation, secret toggle,
  paste/share and proxy type switching. LinkEdit restores classic row/divider backgrounds, the
  dynamic uses/approve divider, approve-cell colours/ripple/height/typeface and checked/unchecked
  background animation while preserving all rows and subscription pricing. Only those three files
  changed (+217/-140); no public/protected classes, methods, fields or signatures were removed, and
  no unrelated screens, `ChatMessageCell`, `Theme.fallbackKeys` or docs were touched. Branch CI run
  `52814655711` green (artifact-only, 25m09s); main CI run `52822227759` green (21m57s) and
  published `v13.2.2-reext-89` (`Re:Ext v13.2.2 Beta (Build #89)`, prerelease Beta, release id
  `504430051`, APK `ReExt-13.2.2-full-arm64-v8a.apk`, size `87724057`, sha256
  `5a65ca886976dc1dbcfbe9e8bbf191d1d36ad9aacfbd618f6ebc01bd715efacb`). PR #96 merged and #94
  auto-closed.
- Issue #92 (PasscodeView keypad, `[classic] #134`): closed as `NOT_PLANNED` after checking the
  authoritative 9.6.6 source; the current `PasscodeView` already matches 9.6.6
  (`bar_selector_lock` ripple keys). The abandoned attempt on `reext-13.2.2-ui-passcode134`
  (`be7821b9`) had its branch CI run `52796654217` cancelled and was never merged.
- No device visual QA was performed for this batch; #18 remains the only open item.

### Verification status

- Device QA remains unavailable (#18 open). CI verifies compile/sign/release and artifact upload
  only; update banner/install permission flow and remote-config refresh were not run on a device.
- Main runs: after PR #70 merge `52489638522` on `5c0b8baa` published Build #65; after PR #75 merge
  `52497781056` on `2a013f29` published Build #67; after PR #77 merge `52512141592` on `d583a9ad`
  published Build #69; after PR #79 merge `52515646873` on `5e30e5a8` published Build #71 (now
  non-prerelease, release id `502352934`); after PR #80 merge `52520813615` on `7a2a4da8` published
  Build #73; after PR #84 merge `52741595826` on `31676147` published Build #75; after PR #86 merge
  `52750097432` on `17f0075f` published Build #79; after PR #88 merge `52774944339` on `312e5cce`
  published Build #81; main push runs for PR #91 (`52822127828`) and PR #95 (`52822177968`) were
  cancelled by concurrency; after PR #96 merge `52822227759` on `b2679a7b` published Build #89 as a
  prerelease Beta release. `/releases/latest` currently resolves to Build #71 (non-prerelease);
  Build #63 remains the legacy non-prerelease bootstrap. Docs-only pushes are skipped by
  `paths-ignore` and do not trigger a build.
