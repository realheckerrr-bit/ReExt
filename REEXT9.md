# ReExt9 â€” Handover (as of 2026-12-09)

> Full 9.6.6-UI exteraGram-style app is being built as **ReExt9 v13.2.2** = exteraGram **13.2.2 source + classic 9.6.6 UI**.

## Current position

- Branch: `reext-13.2.2-ui`
- HEAD: `5fae8779` (GitHub updater); last classic batch `0413f0fb` `Re:Ext classic UI: flat ChatEditActivity + manual AutoDelete header`
- Last green CI build: run `50885512769` on `b925bacb` â€” **success**, published release
  **`v13.2.2-reext-15`** (Latest), "Re:Ext v13.2.2 (Build #15)",
  `ReExt-13.2.2-full-arm64-v8a.apk`, 87,705,179 bytes. This build contains the sheet-corner restore,
  the flat sheet input bars and the emoji-panel fixes.
- Base commit (vendored source): `fd545b87` `ReExt9: vendor exteraGram 13.2.2 source as the new base (classic 9.6.6 UI to be applied on top)`
- Fallback branch: `reext-9.6.6-port` (9.6.6 base + badges/inline-math work, older signed APKs)

### How the 13.2.2 base was vendored (2026-12-07 session)

1. Stopped the CI run that cloned upstream `exteraSquad/exteraGram` (`47889922442` â€” cancelled).
2. Vendored the full upstream **v13.2.2** source tree (`b4d852f4`, tag `v13.2.2`) into the repo:
   - cleared tracked files via `git rm -rq .`,
   - copied `.ref-13.2.2` â†’ repo root (excluded `.git`), `/E /XD .git`,
   - recreated **21 gitlinks** via `git ls-tree -r HEAD | grep ^160000` + `git update-index --add --cacheinfo 160000,<sha>,<path>`,
   - forced-added 3 files wrongly ignored by upstream `.gitignore` (`**.patch`):
     `TMessagesProj/jni/gram-wallet/wallet-engine.patch`,
     `TMessagesProj/jni/prebuild/patches/ffmpeg/0001-*.patch`,
     `TMessagesProj/jni/prebuild/patches/ffmpeg/0002-*.patch`,
   - restored `.github/` from `/tmp/reext-preserve-1322`.
3. Branding: `TMessagesProj/src/main/res/values/extera.xml` â†’ `<string name="exteraAppName" translatable="false">ReExt9</string>`.
4. APK naming: `TMessagesProj/build.gradle` `outputFileName.set("ReExt9-${APP_VERSION_NAME}-${appTypeFlavorName}${buildTypePrefix}-${abi}.apk")`.
5. Workflow now builds **in place** (no upstream clone):
   `.github/workflows/build-reext9-1322.yml` â†’ `chmod +x gradlew`, `:TMessagesProj:assembleFullArm64Release`, apksigner verify, artifact `ReExt9-13.2.2-full-arm64`, release `v13.2.2-reext-N`.
6. Fixed `gradle/actions/setup-gradle` `validate-wrappers: false` (Gradle 9.4.1 wrapper jar not in allowlist).

## Stage 1 shipped (2026-12-07)

The in-repo 13.2.2 build is green â€” the toolchain risk called out below never materialised:

- Run `47896243988` on `64cdbd77`: **success** in 20m41s, all 14 steps green
  (Android SDK/NDK/CMake â†’ Build signed full arm64 release â†’ apksigner verify â†’ artifact â†’ release).
- Release **`v13.2.2-reext-4`** (marked Latest) ships
  `ReExt9-13.2.2-full-arm64-v8a.apk`, 87,687,871 bytes,
  sha256 `ed073ee96e7a078e9d5c56d451e3b45bd066f8ea33f89187eb1c9401cd1879d3`.
  (The older `build-reext9.yml` path produced a 42 MB APK on `reext-9.6.6-port`; the 13.2.2
  full build is roughly twice the size, mostly the native/python payload.)
- Old failure `47894640582` (exit 126) is fixed and superseded; `gradlew` exec bit is restored.

## Stage 2 shipped â€” classic 9.6.6 appearance defaults (2026-12-09)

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
identically while leaving an unrepresentable value in the UI/backup path â€” hence 28.

Drawer navigation is genuinely wired in 13.2.2: `LaunchActivity.syncDrawerContainerEnabled()`,
`DrawerContainer`, `ActionBar`, `DialogsActivity` all branch on `ExteraConfig.getNavigationDrawer()`,
and `DialogsActivity` hides the bottom tabs when it is on. `MainTabsActivity` still hosts the tabs,
so this is a real mode switch, not a dead pref.

Still to do for a convincing 9.6.6 revert (none of it started):
- `LiteMode.kt` `FLAG_CHAT_BLUR` (256) / `FLAG_LIQUID_GLASS` (1<<18) â€” default them off / force off.
- `BlurredBackgroundDrawable.updateColors()` â€” force opaque background, no stroke/shadow/outline.
- Glass: `org.telegram.utils.glass.GlassEngine` / `GlassSettings` â€” bypass entirely.
- Profile header layout (13.2.2 redesign) â€” real porting work, no pref flag exists.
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
- `TMessagesProj/build.gradle`: compileSdk `37`, buildTools `36.0.0`, ndk `29.0.14206865`, minSdk 24, targetSdk 36, cmake `4.0.0+`, flavors `lite`/`full` Ã— `x86`/`arm64`/`x64`/`afat`, `jniLibs.srcDirs = ['jni','jniLibs']`.
- `full` flavor â†’ Chaquopy python 3.11 + `TMessagesProj/gradle/extera-python.gradle`, pip installs bs4/debugpy/lxml/packaging/pillow/requests/PyYAML, `Tools/download_analyzer.py` downloads plugin analyzer.
- `settings.gradle` requires submodules `TMessagesProj/lib/jlatexmath/jlatexmath` and `TMessagesProj_Modules/media/core_settings.gradle` (gitlinks created OK).
- Version: `APP_VERSION_NAME=13.2.2`, `APP_VERSION_CODE=7303` â†’ versionCode `7303*10 + abiVersionCode` (e.g. arm64=73035), which is above the old ReExt9 build's 33625 â†’ installable as an update.

## Verified completeness (important)

- Source tree is complete; no missing closed-source modules. The `editor`/`preferences`/`translationProvider` imports resolve to top-level declarations inside `TMessagesProj/src/main/java/com/exteragram/messenger/ExteraConfig.kt` lines 200-202 etc.
- `com/exteragram/messenger/ExteraConfig.kt` lines 200-202:
  ```
  const val CONFIG_NAME = "exteraconfig"
  val preferences: SharedPreferences = PreferencesUtils.getPreferences(CONFIG_NAME)
  val editor: SharedPreferences.Editor = preferences.edit()
  ```
- extera prefs files seen: `exteraconfig` (ExteraConfig), `aiConfig` (AiConfig), `pillstackconfig` (PillStackConfig), `mainconfig` (Telegram MAIN_CONFIG).
- `ExteraConfig.reloadConfig()`, `ExteraConfig.getEditor()` used by backup code â€” all exist in the file.
- No `.github/workflows` in upstream ref â€” they only exist in our repo now.

## Login blocker: `API_ID_PUBLISHED_FLOOD` (2026-12-09)

The 13.2.2 build installs and reaches the phone-number screen, but confirming the number (or
starting QR login) returns Telegram's **`API_ID_PUBLISHED_FLOOD`** dialog and drops back to the
number screen. The cause is the credential, not the app: `APP_ID=4` /
`APP_HASH=014b35b6184100b085b0d0572f9b5103` is the published exteraGram/Telegram-fork pair, and
Telegram throttles/invalidates auth calls made with it.

Fix (both workflows, `build-reext9.yml` and `build-reext9-1322.yml`): `API_KEYS` is now generated from
the `REEXT_API_ID` / `REEXT_API_HASH` repository secrets, and the build fails early with a clear error
if they are absent. Create your own pair at <https://my.telegram.org> â†’ API development tools (app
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

- `LiteMode.kt`: `FLAG_CHAT_BLUR` (256) / `FLAG_LIQUID_GLASS` (1<<18) gating glass & blur. 9.6.6 had none â†’ default them off / force off when classic mode on.
- `BlurredBackgroundDrawable.updateColors()` (in `org.telegram.ui.Components.blur3.drawable`) â†’ force opaque background, zero stroke/shadow/outline for the classic flat look.
- Glass: `org.telegram.utils.glass.GlassEngine` + `GlassSettings`; `GlassUiHelper` already treats `GlassOutlineStyle.HIDDEN` as â€œno outlineâ€.
- Profile header: 13.2.2 redesign (`AvatarContainer`/`RichMessageLayout`-era) â€” needs porting of the 9.6.6 profile layout; no pref flag found â†’ real revert work.
- Bottom navigation: `MainTabsActivity` hosts the tabs; the classic drawer is the `navigationDrawer` pref (`LaunchActivity.syncDrawerContainerEnabled`, `DrawerContainer`, `ActionBar`, `DialogsActivity`).
- Icons: `res-solar`, `res-remix`, `res-tabs` source sets already present.

## Known good results on branch `reext-9.6.6-port` (context)

- Release #9 green: `ReExt9-13.2.2-arm64-v8a-release.apk` (42.16 MB) via `build-reext9.yml` with persistent keystore (`REEXT_KEYSTORE_B64` secret, SHA-256 `86:06:D1:...:10:0D`) + Maven Central mirror.
- Badge wiring (`BadgesController.appendBadge` â†’ DialogCell/ChatMessageCell/ProfileActivity) commit `ff7b5612`.
- Inline math wiring commit `1b3ffa65`.
- Commits on the 9.6.6-port side: `c5b800d1, e60b0176, 58defa3f, e97c22f3, ecf826b2, ff7b5612, 1b3ffa65`.

## Open items / next actions (for the next agent)

1. The stage-2 run on `eb9a843b` is green and `v13.2.2-reext-5` is published; CI remains the only
   build path (the workflow builds every push to `reext-13.2.2-ui`, except docs-only pushes).
2. Finish the non-default parts of the revert: `LiteMode` blur/glass flags, `BlurredBackgroundDrawable`, profile header, glass engine â€” each as its own commit so a regression is easy to bisect.
3. Visual QA on device: drawer mode vs bottom tabs, solar icon coverage, flat sections, no glass outlines.
4. If a change turns out to be too divergent, the previous signed APK is always available:
   `v13.2.2-reext-4` (stage-1 build) and the `reext-9.6.6-port` artifacts.

## Architecture constraints established 2026-12-21 (read before planning more UI work)

These three findings correct earlier assumptions in this document and shrink the remaining scope.

1. **Whole-file pinning is impossible here.** forkgram-classic gets its UI by checking files out at
   the Telegram 12.1.1 baseline (`tools/classic/restore-frozen.sh`). We cannot copy that technique:
   the Python plugins engine resolves Java methods *by reflection at runtime* â€” e.g.
   `plugins-pysdk/src/file_utils.py` calls `ChatMessageCell.getClass().getDeclaredMethod("getFileIcon")`.
   Reverting a file to 12.1.1 deletes methods plugins look up by name, so plugins break at runtime
   rather than at compile time. Every classic cut must therefore be a **surgical in-place re-skin
   that preserves method signatures**.
2. **`ChatMessageCell` is out of scope.** forkgram's own device-checked notes (`MODERN_UI_CUTS.md`,
   the 12.9.7 bump section) say classic keeps `ChatMessageCell` *un-pinned* â€” pinning it froze modern
   poll v2 for no redesign gain â€” and "device-checked, the bubbles still read as classic". The classic
   bubble look comes from the surrounding chrome, not from the bubble layer. `bubbleRadius` defaults
   to 17 in both 13.2.2 and 9.6.6, confirming radius is not the difference. Do not spend effort
   reverting the bubble/cell layer.
3. **Glass colour tokens are already safe.** `Theme.fallbackKeys` maps them to standard keys
   (`key_glass_defaultText` â†’ `key_chat_messagePanelText`) and is consulted in four `getColor` paths.
   Remaining `key_glass_*` usages are therefore *not* bugs and must not be mass-swapped. Only change
   one where 9.6.6 demonstrably used a different key â€” as with the reply preview, which used
   `key_windowBackgroundWhiteGrayText`, not the input-text colour.

### forkgram's authoritative cut list (reference only)

`classic/DESIGN_FROZEN.txt` pins: drawer + side menu, `ChatActivity`, `ChatActivityEnterView`,
`EmojiView`, `ChatAttachAlert`, `ChatAttachAlertPollLayout`, `ShareAlert`, `ProfileActivity`,
`ActionBar`/`ActionBarLayout`/`BaseFragment` (semi-pin), `DialogCell` (semi-pin). It *deletes*
`ChatActivityTopPanelLayout`, `ChatReplyContainer`, `ChatAttachAlertEmojiLayout` â€” we cannot delete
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

Updateability verified: `APP_PACKAGE=com.reext.messenger` unchanged, `APP_VERSION_CODE=7303` â†’
`7303*10 + 5 = 73035` for arm64 (above the old 33625), same `REEXT_KEYSTORE_B64` signing key.

### Protected features â€” do not strip while cutting UI

- **Monet / Material You dynamic colour** (also shipped by forkgram-classic). Verified intact
  2026-12-21: assets `monet_light/dark/black.attheme`; `MonetAccentHelper` builds accents from
  `MonetUtils.getSystemAccentColor()`; the live wallpaper receiver is registered in
  `LaunchActivity` (~785, unregistered ~7354); `ThemeActivity` shows the Monet accent rows and
  their divider. It gates **only** on `Build.VERSION.SDK_INT >= S`, so it is independent of the
  glass/blur flags this port turns off. Keep `LaunchActivity`, `MonetUtils.kt`,
  `MonetAccentHelper.java` and `Theme.java` out of the classic cuts. Note `Theme.fallbackKeys`
  is what keeps glass tokens readable â€” do not "clean up" those tokens either.
- **Python plugins engine** â€” see constraint 1 above; preserve method signatures.

### Still open

- Device QA of everything above â€” **not possible locally**; CI is the only build path and it verifies
  compilation, not appearance. "Identical UI / no bugs" cannot be asserted without an install.
- Updateability has been verified on paper only (package, versionCode, signing key); an actual
  over-the-top install has not been performed.

### forkgram's pin list is fully audited (2026-12-21)

Every entry in `classic/DESIGN_FROZEN.txt` has now been either cut or checked:

| file | outcome |
|---|---|
| drawer / side menu | `DRAWER_ROUNDING_MAX_DP` 24 â†’ 0 (`bbf39aba`); extera extras kept |
| `ChatActivity` | flat header + classic metrics, top panel, reply colours, overflow menu |
| `ChatActivityEnterView` | shapes already classic; emoji `glassDesign` gated (`a9dc8afc`) |
| `EmojiView` | glass pills removed, palette gated (`a9dc8afc`) |
| `ChatAttachAlert` | 12dp sheet corners + flat input bars (`0b047f9f`, `a69fd78d`) |
| `ChatAttachAlertPollLayout` | **clean** â€” no radius/glass/outline code at all |
| `ShareAlert` | 12dp corners, header overlay, flat bars |
| `ProfileActivity` | 42dp classic header, gradient re-centred |
| `ActionBar`/`ActionBarLayout`/`BaseFragment` | central flat-bar fallback in `setupGlass` |
| `DialogCell` | **clean** â€” only the thumb's own round radius |
| `ChatActivityTopPanelLayout` | neutralised in place (flat full-width strip) |
| `ChatReplyContainer` | neutralised in place (classic reply colours) |
| `ChatAttachAlertEmojiLayout` | **clean** â€” no radius/glass/outline code at all |

The three forkgram *deletes* cannot be deletes here (our un-pinned `ChatActivity` references them), so
they are neutralised in place instead â€” see constraint 1.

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
   returns early when glass is off â€” signature preserved for the plugins engine.

Note `glassDesign` also feeds `super(context, resourcesProvider, glassDesign)` (the tabs strip) and
the icon selectors, so gating it fixes those too. `getGlassIconColor` reads `key_glass_defaultIcon`,
which `Theme.fallbackKeys` resolves â€” readable, but the *alpha* differs from the classic key, which
is why it still looked wrong.

Device-QA watch item: the early return in `setBlurredBackgroundDrawableFactory` is global, so the
story-recorder emoji panel also loses its glass button pills when glass is off. Its icons stay light
(`glassDesignForEmojiView` is still true there), so this should be neutral or better, but check the
backspace/search buttons over a bright camera preview.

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
containers. Bottom-anchored bars â†’ `setRadius(0)`/`setPadding(0)`; the view padding still insets
content. **Exception:** `ChatAttachAlert.topCommentContainer` is `MATCH_PARENT` with no margins inside
a container padded only by `backgroundPaddingLeft` (`containerView.setPadding(backgroundPaddingLeft,
0, backgroundPaddingLeft, 0)`), so it is flush with the sheet top and takes `dp(12)` top corners
rather than going square. Check that alignment before flattening any other sheet-top bar.

Note `setRadius(tl, tr, br, bl, forceBottomZero)` zeroes the bottom radii when the flag is true, so
the device-rounded-corner values passed at ChatAttachAlert 2183 only reach `shaderRadii`.

### Checked and already classic â€” do not "fix" these

Verified 2026-12-21; each was suspected modern chrome and turned out fine:

- **Emoji tab strip**: `EmojiTabsStrip.isGlassDesign` is `final`, set only by constructor, and all
  four call sites use overloads defaulting it to `false`. 9.6.6 has no such flag. Already classic.
- **Section radius**: `ExteraConfig.sectionRadius` defaults to `0f` and `sanitizeSectionRadius`
  keeps 0, so sections were already unrounded; only the 12dp inset was modern (now zeroed).
- **Drawer enablement**: `navigationDrawer` defaults `true` and `bottomNavigationBarMode` is `HIDE`,
  so the classic side menu is already the default navigation.
- **Avatar corners**: `avatarCorners = 28f` at size 56 yields radius = size/2, i.e. a circle â€” the
  classic shape, not a squircle.
- **extera drawer extras** (account picker, theme toggle, proxy button, rounded unread badges) are
  extera features rather than Telegram redesign chrome; rounded badges are classic anyway. Keep.
- **Glass colour tokens**: handled by `Theme.fallbackKeys` (see constraint 3).
- **Emoji search box**: `box.setBackground(Theme.createRoundRectDrawable(dp(18),
  key_chat_emojiSearchBackground))` â€” 9.6.6 line 682 is the same radius and key. The added
  `setClipToOutline`/`setOutlineProvider(â€¦dp(18))` clip to that same shape, so they are harmless.
- **`ChatActivityEnterView` shapes**: the audio/video button is `size=40, r=20`, `SendButton`'s
  `setRadius(dp(22))` is a circle at its normal size, and the record lock/period drawables use
  `DEFAULT_HEIGHT/2`. All circles/pills already. Its panel background is flat
  `key_chat_messagePanelBackground`; `ChatActivity` creates no glass surface for it.
- **`ChatActivityBlurredRoundButton`**: radius is `BUTTON_SIZE/2f` â€” a circle, the classic shape.
- **`DialogCell`**: the only `addRoundRect` uses the thumb image's own `getRoundRadius()`. No
  modern chrome.
- **`CaptionContainerView:318` `glassDesignForEmojiView = true`**: looks like the same mis-gating bug
  as the chat emoji panel, but it is **intentional**. This is the story-recorder caption editor over
  a camera preview (`setHintColor(0xffffffff)`, `BlurringShader.StoryBlurDrawer`), so the light glass
  palette is there for legibility. Forcing the classic dark themed keys would make it unreadable.
  Do not "fix" this one.

### Lock keypad (resolved 2026-12-21, `[classic] #134`)

`PasscodeView` is **not** on forkgram's pin list, so the cut must be re-applied after every bump.
13.2.2 wrapped all 12 keys in QR-screen glass: a `GlassSourceBitmap` blur source, a `QrGlassButton`
wrapper drawing `QrGlass.drawSheenRound` + `drawRim(RIM_BIG)`, and `setClipChildren(false)` on two
containers because the rim reached ~2dp past the button bounds.

9.6.6 (our reference branch, line 755) uses `frameLayout.setBackgroundResource(R.drawable.bar_selector_lock)`
â€” an oval `#78ffffff` ripple, transparent at rest â€” and has no `setClipChildren` at all. Restored that
and deleted 131 lines: the six glass fields, `createGlass`, `QrGlassButton`, the `onSizeChanged`
low-res copy, the `onDraw` glass blit, and nine now-unused imports.

Note: forkgram's own note says "flat `createSimpleSelectorRoundRectDrawable` keys". Our 9.6.6 evidence
says `bar_selector_lock`. **Use the 9.6.6 value** â€” that branch is this project's visual truth.

### Branding and credits (2026-12-21)

- Every user-visible `exteraGram` title in `values/extera.xml` is now `Re:Ext` (14 strings).
- `LocaleUtils.getAppName()` fallback returns `Re:Ext`.
- `MainPreferencesActivity` Links section gained **Developer â†’ @h3cknn**
  (`https://github.com/realheckerrr-bit`) and **Credits**, a dialog naming exteraGram as the base and
  forkgram classic as the source of the restored interface, each button opening its own repo.
  **Source Code** now opens `https://github.com/realheckerrr-bit/ReExt`.
- `SessionCell` / `SessionBottomSheet` accept `"re:ext"` as well as `"exteragram"`, otherwise our own
  sessions lose their app icon once the reported name changes.

**Left intact on purpose** (attribution, not titles): the GPL copyright headers, `AppIcon.AUTHOR_SELF`
and the `"exteraGram"` icon-author strings in `GeneratedAppIcons` (extera made those icons),
`AppUtils.getVersionText()`'s "based on @exteraGram" line, and real Telegram handles
(`@exteraGram`, `@exteraForum`, `@exteraDevLog`, `@exteraOwner`, `@exteraPlugins`).

### Pinned bar / `blockpanel` â€” measured, deliberately not restored (2026-12-21)

forkgram pins `blockpanel.{mdpi,hdpi,xhdpi,xxhdpi}.png`; our tree has only `blockpanel_shadow.webp`,
which **nothing references** (dead asset). Measured:

| asset | mdpi | xxhdpi | meaning |
|---|---|---|---|
| 9.6.6 `blockpanel.png` | 2Ã—50 | 6Ã—150 | 9-patch, ~48dp content â€” the whole 50dp pinned bar incl. its top shadow |
| 9.6.6 `blockpanel_shadow.png` | 1Ã—2 | 3Ã—6 | 1dp Ã— 2dp soft gradient strip |
| ours `blockpanel_shadow.webp` | 1Ã—11 | 3Ã—51 | 11dp vs 17dp â€” mismatched across densities, but unused |

The structures differ fundamentally: 9.6.6 adds `pinnedMessageView` straight to `contentView` at a
fixed 50dp with the 9-patch as its background; 13.2.2 puts it in `ChatActivityTopPanelLayout`, an
animated multi-entry container (pinned + group call + pending requests) at 48dp per entry. A
fixed-height 9-patch cannot back that without breaking the animation.

`ChatActivityTopPanelLayout` **already carries a ReExt9 cut** â€” `setRadius(0)` and bounds pinned to
the clip, so the bar is a full-width flat strip, not a floating pill. The only residual delta is
that 13.2.2 separates entries with a hard 1px `Theme.forcedDividerPaint` line where 9.6.6 had a ~2dp
soft gradient. **Deliberate deviation**: restoring the gradient means either restructuring the
animated panel or replacing the per-entry divider draw, neither verifiable without a device.
Revisit only with device QA in hand.
### GitHub in-app updater (added 2026-12-23)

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

