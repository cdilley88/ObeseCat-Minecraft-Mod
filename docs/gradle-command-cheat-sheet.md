# Gradle Command Cheat Sheet

Quick terminal commands for day-to-day ObeseCat mod work.

## From the repo root

Use PowerShell in this folder:

```powershell
cd "G:\ObeseCat Minecraft Mod"
```

## Build script (recommended)

Use the helper script from PowerShell or Command Prompt (works from any folder, falls back to the bundled JDK if `JAVA_HOME` is unset, reuses unchanged Gradle outputs, and prints the output JAR path/size):

```powershell
.\build-jar.ps1
# or from CMD / File Explorer:
.\build-jar.cmd
```

Common options (also forwarded through `.\build-jar.cmd`):

```powershell
.\build-jar.ps1 -Clean                  # clean build
.\build-jar.ps1 -SkipTests              # package only (jar)
.\build-jar.ps1 -OpenOutput             # open build\libs when finished
.\build-jar.ps1 -Pmod_version=1.4       # override the JAR and mod metadata version
.\build-jar.ps1 --refresh-dependencies  # pass extra flags straight to Gradle
```

The built JAR filename follows `mod_version` in `gradle.properties` (currently `1.0.0`, producing `obesecat-1.0.0.jar`). Pass `-Pmod_version=...` to set both the filename and the embedded mod version without editing `gradle.properties`.

## When the user Gradle cache is read-only

If Gradle cannot create its wrapper lock under your Windows profile, create an ignored cache in the project. The build helper detects this directory automatically unless you already set `GRADLE_USER_HOME`. For direct wrapper commands, use these settings in the current PowerShell session.

```powershell
New-Item -ItemType Directory -Force .gradle\local-home | Out-Null
$env:GRADLE_USER_HOME = "$PWD\.gradle\local-home"
if (Test-Path "$HOME\.gradle\caches\modules-2") {
    $env:GRADLE_RO_DEP_CACHE = "$HOME\.gradle\caches"
}
.\gradlew.bat test
```

The first build may need network access for Gradle and Minecraft metadata. Once the cache is populated, `.\build-jar.cmd -SkipTests --offline` packages a playtest build without checking for downloads.

## Build and run

Check Java changes or run a focused test as needed.

```powershell
.\gradlew.bat compileJava
.\gradlew.bat test --tests "*SummonTransmutationRecipesTest"
```

Build the mod with unit tests:

```powershell
.\gradlew.bat build
```

Run Minecraft client with mod in dev environment:

```powershell
.\gradlew.bat runClient
```

Run dedicated server in dev environment:

```powershell
.\gradlew.bat runServer
```

Run game tests:

```powershell
.\gradlew.bat runGameTestServer
```

## Useful maintenance

Refresh dependencies:

```powershell
.\gradlew.bat --refresh-dependencies
```

Clean build outputs:

```powershell
.\gradlew.bat clean
```

## Where outputs go

Built JARs are written to:

- `build/libs/`

## Java note

If Java is not detected, set JAVA_HOME to the bundled JDK for the current shell session:

```powershell
$env:JAVA_HOME="G:\ObeseCat Minecraft Mod\jdk21\jdk-21.0.11+10"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```
