# Boohat: project rules

Boohat is an offline Android workout logger (Kotlin, Jetpack Compose and Room), shared as an APK within a small gym community.

## Standing rules from the owner (keep until they say otherwise)

1. **Everything stays local.**
   - Don't add the `INTERNET` permission, network libraries, analytics, crash reporting, ads, accounts or cloud sync.
   - Don't push this code to GitHub or any other remote, and don't publish the APK or the project anywhere online.
   - Builds, APKs and data stay on this PC and the owner's phone. The owner shares APKs themselves.
2. **The version is pinned at `0.2.0-beta` until the owner is satisfied with all the changes.**
   - Don't change `versionName` at all (no 0.3.0) until the owner says so.
   - Name the APK files `Boohat-0.2.0-beta-with-calorie-tracker.apk`. Never overwrite or delete `Boohat-0.1.0-beta.apk` (build 20): others still use it.
   - `versionCode` is the only exception. Android needs it to go up by 1 for every APK installed over an earlier one, and users never see it.

## Building

Gradle needs a workaround on this PC: Java's internal socket fails when the temp path contains a space.

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:JAVA_TOOL_OPTIONS = "-Djdk.net.unixdomain.tmpdir=C:\bh-tmp -Djava.io.tmpdir=C:\bh-tmp"
.\gradlew.bat assembleRelease
```

- Share the **release** APK, written to `app/build/outputs/apk/release/app-release.apk`. It is optimised (R8), about 1.4 MB, and much smoother than the debug build.
- The release build is signed with this PC's debug key on purpose, so it installs over the earlier debug APKs. Keep it that way unless the owner asks for a real release key.
- Always build on this PC, so updates are signed with the same debug key and install over the old version.

## Database changes

- Any change to an entity needs `version` bumped in `BooHatDatabase` and a `Migration`. Never wipe existing data.
- Room exports each schema version to `app/schemas/`. Check that the new JSON matches the migration SQL.
