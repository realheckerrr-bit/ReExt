# ReExt9 — Agent Instructions (OpenCode)

## Objective
Port **all `v13.2.2` features** from exteraGram `v13.2.2` onto the **`v9.6.6` codebase** while **keeping the classic `v9.6.6` UI** (do not port Liquid Glass / progressive header blur / redesigned profile UI).
App name is **ReExt9** (`TMessagesProj/src/main/res/values/extera.xml`), `APP_VERSION_NAME=13.2.2` (`gradle.properties`), keeping original `v9.6.6` exteraGram app icons.

## Repository & GitHub
- **Workspace (`v9.6.6` base):** `j:\agy\ReExt` (branch `reext-9.6.6-port`)
- **GitHub Remote:** `https://github.com/realheckerrr-bit/ReExt` (`origin`)
- **Reference source (`v13.2.2`, read-only):** `j:\agy\ReExt\.ref-13.2.2` (git-excluded in `.git/info/exclude`; never edit inside it)

## Cloud Builds (GitHub Actions — Preferred!)
Do **NOT** run heavy local NDK/APK builds (`assembleArm64Release`) on this PC — use GitHub Actions:
- Workflow: `.github/workflows/build-reext9.yml`
- Triggers on push to `reext-9.6.6-port` (or `workflow_dispatch`)
- Builds signed `ReExt9-13.2.2-arm64-release` APK (`--no-daemon --no-configuration-cache`) and publishes it to **GitHub Releases** (`softprops/action-gh-release@v2`).
- Check runs: `gh run list --limit 5` / `gh run view <id> --log-failed`

## Current Status (Already Landed & Compiling)
- **Gradle / Kotlin:** Kotlin `1.9.22` wired into `build.gradle` and `TMessagesProj/build.gradle` (AGP `7.4.2`, Gradle `7.5.1`, Java `11`).
- **Ported packages in `TMessagesProj/src/main/java/com/exteragram/messenger/`:**
  - `inline/` + `InlineConfig.kt` (math, unit conversion, currency rates, timezones)
  - `adblock/` + `TMessagesProj/jni/*/libetgadblock.so`
  - `utils/network/` (`ExteraHttpClient.kt`, `RemoteUtils.java`, `ExchangeRates.java`)
  - `proxy/` + `org/telegram/utils/proxy/ProxySettings.java`
  - `backup/InvisibleEncryptor.java`
  - `badges/BadgesController.kt` (syncs with `RemoteUtils` + `6835761412L` for `"Developer of ReExt9"` badge)
  - `boost/` (minimal no-op stubs for OSS `v9.6.6` compile)

## Remaining Work
1. **Wire landed engines into `v9.6.6` UI:**
   - Hook `BadgesController` into `ProfileActivity` / `ChatMessageCell` / `DialogCell` (tap shows `"Developer of ReExt9"`).
   - Hook `InlineMathController` into `ChatActivityEnterView`.
   - Hook `ProxyController` into `ProxySettingsActivity` / `ProxyListActivity`.
2. **Port remaining `v13.2.2` packages onto `v9.6.6` UI:**
   - `messageexport`, `backup` (`BackupBottomSheet`), `translator`, `regdate`, `feed`, `player`, `pillstack`, `ai`, `speech`, `updater`, `nowplaying`, `drawer`, `appicons`, `preferences` hooks.
3. **Push to `reext-9.6.6-port`** so GitHub Actions builds and publishes the signed APK to Releases.
