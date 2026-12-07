# ReExt — exteraGram 9.6.6 + 13.2.2 Features

Porting **exteraGram `v13.2.2`** features onto **`v9.6.6`** while keeping the classic `9.6.6` UI.

## Quick Setup Summary
- **Base repo (`v9.6.6`):** `.` (branch `reext-9.6.6-port`)
- **Reference (`v13.2.2`, read-only):** `.ref-13.2.2/` (git-excluded)
- **JDK 17:** `C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot`
- **Android SDK:** `J:\Android\Sdk` (configured in `local.properties`)
- **Signing & Keys:** `API_KEYS` and `TMessagesProj/config/reext.jks` (git-excluded)

## Quick Build (PowerShell)
```powershell
$env:JAVA_HOME = "C:\Program Files\Microsoft\jdk-17.0.21.102-hotspot"
$env:ANDROID_HOME = "J:\Android\Sdk"
.\gradlew.bat assembleArm64Release
```
