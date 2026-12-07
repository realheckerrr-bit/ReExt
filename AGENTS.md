# ReExt — Agent Instructions (OpenCode)

## Objective
Port **all `v13.2.2` features** from exteraGram `v13.2.2` onto the **`v9.6.6` codebase** while **keeping the old `v9.6.6` UI** (do not port Liquid Glass / newer Telegram UI redesigns; integrate new features into the existing `v9.6.6` settings and chat UI).
Produce a **signed release APK** with `APP_VERSION_NAME=13.2.2` in `gradle.properties`.

## Repository Layout
- **Target workspace (`v9.6.6` base):** `j:\agy\ReExt` (branch `reext-9.6.6-port`)
- **Reference source (`v13.2.2`, read-only):** `j:\agy\ReExt\.ref-13.2.2` (git-excluded in `.git/info/exclude`; never edit files inside `.ref-13.2.2`)

## Build Environment (Windows)
- **JDK 17:** `C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot`
- **Android SDK:** `J:\Android\Sdk` (configured in `local.properties`)
  - `compileSdkVersion 33`, `buildToolsVersion '33.0.1'`
  - `ndkVersion "21.4.7075529"`, `cmake '3.10.2'`
- **Signing & Keys (already configured, git-excluded):**
  - `API_KEYS` in repo root
  - `TMessagesProj/config/reext.jks` (referenced by `TMessagesProj/build.gradle`)

### Build Commands (PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot"
$env:ANDROID_HOME = "J:\Android\Sdk"

# Fast compile check (arm64)
.\gradlew.bat :TMessagesProj:compileArm64ReleaseJavaWithJavac

# Signed release APK (arm64 or universal afat)
.\gradlew.bat assembleArm64Release
.\gradlew.bat assembleAfatRelease
```
Output APKs are written under `TMessagesProj/build/outputs/apk/`.

## Architecture & Porting Notes
1. **Gradle / Kotlin:** `v9.6.6` uses AGP `7.4.2`, Gradle `7.5.1`, Java `11`, and has no Kotlin plugin configured yet. `v13.2.2` uses Kotlin extensively in `com.exteragram.messenger.*` (`ExteraConfig.kt`, etc.). Either:
   - Add `org.jetbrains.kotlin:kotlin-gradle-plugin` (compatible with AGP 7.4.2 / Gradle 7.5.1, e.g. Kotlin `1.8.x`–`1.9.x`) to `build.gradle` and `TMessagesProj/build.gradle`, or
   - Port modules to Java 11 where minimal.
2. **Keep Old `9.6.6` UI:**
   - Do NOT port `v13.2.2` Liquid Glass / progressive header blur / redesigned profile UI unless explicitly requested.
   - Hook new settings into `TMessagesProj/src/main/java/com/exteragram/messenger/preferences/` using `v9.6.6`'s existing preference screens and `Theme` system.
3. **Reference `v13.2.2` Packages to Port (`TMessagesProj/src/main/java/com/exteragram/messenger/`):**
   - Already in `9.6.6` (needs feature updates): `camera`, `components`, `icons`, `preferences`, `utils`, `ExteraConfig`
   - New in `13.2.2`: `adblock`, `ai`, `api`, `appicons`, `backup`, `badges`, `config`, `debug`, `drawer`, `export`, `feed`, `inline`, `messageexport`, `notifications`, `nowplaying`, `pdf`, `pillstack`, `player`, `profilecolor`, `proxy`, `reactions`, `regdate`, `security`, `speech`, `translator`, `updater`, `ExteraFileHandler`, `ExteraServices`
   - Top-level in `13.2.2`: `plugins-pysdk`, `TMessagesProj_Modules`
4. **Verify Incrementally:**
   - Run a baseline build of `v9.6.6` first before making changes.
   - Port features in logical batches and verify compilation after each batch.
   - Before final APK build, set `APP_VERSION_NAME=13.2.2` in `gradle.properties` and build `assembleArm64Release` / `assembleAfatRelease`.
