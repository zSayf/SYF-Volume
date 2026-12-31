# SYF Volume

![SYF Volume by zSayf. At 50% on an app slider the gain is 0.25.](docs/assets/syf-volume.svg)

**[Download the Android APK](https://github.com/zSayf/SYF-Volume/releases/latest)** · [بالعربي](README.ar.md) · [Report a bug](https://github.com/zSayf/SYF-Volume/issues/new/choose) · [Builds](https://github.com/zSayf/SYF-Volume/actions/workflows/ci.yml)

Turn down a game while keeping your music where it is. Press a volume key, expand the panel, then move the game’s slider. SYF Volume remembers the mix for next time.

Maintained by [@zSayf](https://github.com/zSayf) · Android 10+ · One APK for ARM and x86 phones, 32-bit and 64-bit.

## Get started

1. Download the `SYF-Volume-vX.Y.Z.apk` from [Releases](https://github.com/zSayf/SYF-Volume/releases/latest). The matching `.sha256` file is a checksum.
2. Install the APK. Open **SYF Volume → Access** and enable the **SYF Volume** accessibility service to use the volume keys and panel.
3. For individual app sliders, start [Shizuku](https://github.com/RikkaApps/Shizuku), grant SYF Volume access and start playback. Standard Android volume controls also work without Shizuku.

   > I currently use [Kirizuku](https://github.com/kasimeka/kirizuku) on my phone. — @zSayf

4. Press a volume key and expand the panel. Pin a favorite app or set a different mix for headphones. Use **Stand-Down** to let a camera or game handle its own buttons.

> **Coming from a local debug build?** Export your settings from **Apps** before switching. Android requires the old build to be uninstalled when the signing key changes. Uninstalling clears its data. Import your JSON after installing the release.

## Inside the volume panel

<table>
<tr>
<td width="34%" align="center"><img src="docs/assets/amply-overlay-demo.gif" width="200" alt="Demo of the volume pill expanding into system and per-app sliders"></td>
<td valign="top">

### One button, two kinds of control

**System sliders** change Android streams such as media, calls and alarms. The media slider affects all apps sharing that stream.

**App sliders** target the active players of a single package in one Android user profile. A work copy and a personal copy can have different levels.

**Output profiles** remember the levels for a speaker, wired headset, Bluetooth device or cast route. Changes made while an output is switching may need to be repeated once it settles.

**Quick Settings** lets you pause and resume the panel. Add the SYF Volume tile from the tile editor.

<sub>The animation is from the upstream Amply demo with sample players. Your own panel follows the apps currently playing.</sub>

</td>
</tr>
</table>

## How the mixer works

```mermaid
flowchart TD
    K[Volume key] --> R{Handle this press?}
    R -->|Paused or excluded| O[Android or foreground app]
    R -->|Yes| P[Volume panel]
    P --> S[System slider]
    S --> M[Android audio stream]
    P --> A[App slider]
    A --> Q{Active players for this app?}
    Q -->|No| D[Save preference for later]
    Q -->|Yes| V[Shizuku applies gain to each matching player]
    V --> C{Any player accepted it?}
    C -->|Yes| D
    C -->|No| F[Show unavailable and keep previous value]
```

The app slider sends **gain = (slider / 100)²**. At 50% the multiplier is 0.25. This is a digital gain value, not a measurement of perceived loudness. The system media level and player’s own mix also affect what you hear.

| While you drag | What happens |
| --- | --- |
| Every 32 ms during a burst | The [session manager](app/src/main/java/com/agentkosticka/amply/audio/session/AudioSessionManager.kt) takes the newest pending value per app. |
| While Android refreshes the player list | A [pending edit](app/src/main/java/com/agentkosticka/amply/audio/session/PendingAppVolumes.kt) keeps the accepted level tied to that app and output. |
| After 300 ms without another edit | The app saves the preference. A [profile check](app/src/main/java/com/agentkosticka/amply/profiles/ProfileStateController.kt) prevents an old edit from overwriting another output. |

The per-app path requests a gain change. It does not issue play, pause or seek commands. Players can still behave differently across Android builds.

## Compatibility and troubleshooting

| Area | What to expect |
| --- | --- |
| Android | Android 10 (API 29) or newer. Target API 36. [CI](https://github.com/zSayf/SYF-Volume/actions/workflows/ci.yml) exercises API 29, 33 and 36. |
| Processors | One APK includes `armeabi-v7a`, `arm64-v8a`, `x86` and `x86_64`. Bluetooth hardware is optional. |
| App missing | Start playback and check the Shizuku connection. Some games, browsers and cast players expose no controllable local player. |
| Accessibility unavailable | On some phones, open **App info → menu → Allow restricted settings** if you trust the APK. Then return to Access. |
| After a restart | Start Shizuku again if needed and tap **Retry connection**. |
| Optional permissions | Notifications provide status and pause actions. Phone state helps route call volume. Nearby Devices helps distinguish paired audio outputs. |

[Open an issue](https://github.com/zSayf/SYF-Volume/issues/new/choose) in English or Arabic. Include your Android version, player version, audio output and the slider you moved. Leave out private information and full system logs.

<details>
<summary><strong>Verify a download</strong></summary>

Linux with sha256sum or macOS with GNU coreutils

```bash
sha256sum -c SYF-Volume-vX.Y.Z.apk.sha256
```

Windows PowerShell:

```powershell
Get-FileHash .\SYF-Volume-vX.Y.Z.apk -Algorithm SHA256
Get-Content .\SYF-Volume-vX.Y.Z.apk.sha256
```

The calculated hash should match the hash in the downloaded `.sha256` file.

</details>

## Why does SYF Volume use Accessibility?

Android does not offer an ordinary permission for replacing hardware volume-button behavior. SYF Volume uses an Accessibility Service for two narrow jobs:

- noticing volume-button presses;
- noticing foreground-app changes so Stand-Down rules can be applied.

The service cannot retrieve window content. SYF Volume does not read screen text, type on your behalf, or inspect the contents of other apps. It also does not request Android's `SYSTEM_ALERT_WINDOW` overlay permission.

## Privacy and data

SYF Volume is designed to keep its state on your device:

- Settings and per-app preferences are stored locally.
- Android cloud backup and device-transfer backup are disabled.
- Exporting settings is always an explicit action.
- Diagnostics exclude app labels and package names by default.
- SYF Volume checks the public GitHub Releases API at most once every 24 hours while online so it can tell you about updates.

There is no advertising SDK or analytics SDK in the app.

## Known limitations

- Per-app control needs Shizuku to be installed, running, granted, and connected.
- Not every audio engine exposes a player that Android allows SYF Volume to control.
- Android does not expose the power key to ordinary accessibility key callbacks. Screenshot button combinations therefore vary by phone manufacturer and firmware.
- When call state is ambiguous, SYF Volume favors safety and passes call-like volume gestures through to Android.
- Advanced ringer compatibility checks temporarily change ring and notification state. They require confirmation, are blocked during calls, ringing, alarms, or Do Not Disturb, and restore the captured state afterward.

## Settings backup and recovery

The Apps tab can export SYF Volume settings to JSON and preview a file before importing it.

- **Merge** updates matching apps, keeps other local app records, and combines Stand-Down selections.
- **Replace** makes the imported file the complete app and Stand-Down configuration.

Imports are validated before anything is committed. Oversized files, malformed app identities, duplicates, unsupported schemas, invalid ranges, and non-finite values are rejected. If app settings become unreadable, SYF Volume keeps export, repair, and reset options available.

<details>
<summary><strong>Build SYF Volume from source</strong></summary>

### Prerequisites

- JDK 17+
- Android SDK 37
- `local.properties` pointing to your Android SDK

### Verify and build

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
```

For a release build that automatically advances both `versionCode` and the patch part of
`versionName`, use:

```bash
./gradlew :app:versionedRelease
```

For example, `45` / `1.2.27` is built as `46` / `1.2.28`. The two values in
`app/build.gradle.kts` are updated only after the release build succeeds. Normal debug,
test, CI, and `assembleRelease` runs never consume a version number.

Production builds target Android API 36. A build-only Android 17/API 37 compatibility build can be created with:

```bash
./gradlew assembleDebug -PamplyTargetSdk=37
```

Release signing is enabled only when all four variables are available:

- `AMPLY_KEYSTORE_PATH`
- `AMPLY_KEYSTORE_PASSWORD`
- `AMPLY_KEY_ALIAS`
- `AMPLY_KEY_PASSWORD`

Official APKs are signed outside the source tree. The optional tagged-release workflow requires the repository variable `SYF_CI_SIGNING=true`, the signing secrets and a successful CI run for the tag commit. It validates version and target metadata, reuses the successful CI artifact for that commit, signs and verifies the APK, and publishes the APK plus its SHA-256 file. R8 mappings are excluded from release downloads.

### Baseline profiles and benchmarks

Generated Baseline Profiles live in `app/src/main/generated/baselineProfiles`. Regenerate them on an API 33+ physical device:

```bash
./gradlew :app:generateBaselineProfile
```

The benchmark host provides deterministic overlay states for animation measurement and documentation captures. Physical-device testing is still required for the real Accessibility, hardware-key, Shizuku, calling, and OEM-specific paths.

</details>

## Credits

SYF Volume builds on [Amply](https://github.com/AgentKosticka/Amply) by AgentKosticka and [Mixer (1)](https://github.com/farizanjum/mixer-1) by farizanjum. This fork adds playback continuity checks, per-profile save protections and its own release channel.

## License and notices

SYF Volume is available under the [Apache License 2.0](LICENSE). Project notices are in [NOTICE](NOTICE), and packaged third-party attributions are in [`app/src/main/assets/third_party_attributions.html`](app/src/main/assets/third_party_attributions.html).
