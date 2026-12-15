# CalmFocus

[Bahasa Indonesia](README.md) · [Getting started](#getting-started) · [Privacy](PRIVACY.md) · [Security](SECURITY.md) · [Contributing](CONTRIBUTING.md)

**Android 7.0+** · [Download v1.0.0](https://github.com/RyuusantaraProjects/CalmFocus-Fix/releases/tag/v1.0.0) · [MIT License](LICENSE)

This APK runs in **guest mode**. Sign-in and the Reports tab require a build with Firebase configured. A previous debug APK uses a different signing key. Uninstalling it may erase your local data.

## Why I built CalmFocus

Have you ever picked up your phone to reply to one message before bed? You watch a video, then another. When you finally check the time, it’s an hour past your bedtime.

I built **CalmFocus** on my own as a personal project for people who feel addicted to their phones or find it hard to keep their screen time under control. I also wanted to give you a way to limit access to websites whose content you feel is harmful to you.

I wanted the decisions you make with a clear head to help you later, when it’s hard to stop scrolling. You might give yourself 30 minutes a day on a video app and block certain websites before bed. When you reach a limit, CalmFocus offers a one-minute breathing break.

My hope is that a short pause gives you time to ask yourself, *“What did I pick up my phone for?”* If you’ve already sent that reply, maybe it’s time to put your phone down and get some rest.

## Screenshots

Captured from the Android UI with Robolectric using sample data before granting permissions.

<p>
  <img src="docs/screenshots/welcome.png" width="31%" alt="Layar pembuka / Welcome">
  <img src="docs/screenshots/home.png" width="31%" alt="Beranda / Dashboard">
  <img src="docs/screenshots/rules.png" width="31%" alt="Aturan situs / Website rules">
</p>

## Help test CalmFocus

Add a rule for `example.org` and see whether your browser triggers a pause. [Share your results on GitHub](https://github.com/RyuusantaraProjects/CalmFocus-Fix/issues/new?template=feedback.yml). Tell me what helped or felt confusing. Leave out personal browsing history and PINs.

## Getting started

1. Install the APK on Android 7.0 (API 24) or later. The interface is in Indonesian.
2. Choose **Lanjutkan sebagai Tamu** for local use. If your build includes Firebase, you can also register, verify your email and sign in. **Laporan** (Reports) requires a verified account.
3. Open the relevant permission settings and return to CalmFocus to check their status.
4. Create and confirm a six-digit PIN. Keep it safe. Three consecutive incorrect attempts trigger a 15-minute lockout.
5. Enable **Mode Fokus** on the dashboard. Use **Blokir** for websites and **Batas App** for installed apps.

| Permission | Why it matters |
| --- | --- |
| Accessibility | Identifies the foreground app and checks address bars in supported browsers against your rules. |
| Display over other apps | Helps display the pause screen when Android limits background activity launches. |
| Usage access | Provides screen time and daily app usage. Without it, app quotas cannot be enforced. |
| Notifications | Displays the reminders you choose in Settings. Android 13 and later require permission. |

You can grant skipped permissions later in Android settings. Check **Pengaturan → Status Sistem & Offline**. Some devices restrict accessibility for sideloaded APKs. Verify the source before granting access.

## How rules work

- A URL such as `https://www.example.org/news` covers `example.org` and its subdomains. Hidden address bars and embedded web views may prevent detection.
- Permanent blocks apply throughout Focus Mode. Scheduled websites use local time in `HH:mm` format. Windows start Monday through Friday, include the start time and exclude the end time. A Friday window from 22:00 to 06:00 ends Saturday morning.
- **Jadwal Jam** adds blocking windows to all scheduled websites. Permanent rules and app quotas stay unchanged.
- Select an installed app or enter its package name. Daily quotas include usage since local midnight, even before you set the rule. Enforcement may lag by several seconds. Seven-day and 30-day reports depend on Android's retained history.
- Emergency access requires a 15-minute pause. Confirmation grants 15, 30 or 60 minutes of access. If a partner is configured, review and send the draft in your email app.
- Android schedules two-hour reminders and Sunday afternoon reports. Battery restrictions may delay delivery.

## Build from source

CalmFocus uses Kotlin, Jetpack Compose, Room and Android preferences. Install JDK 21, Android SDK Platform **36.1**, Build Tools **36.0.0** and Platform Tools. Set `ANDROID_HOME` or put `sdk.dir=/path/to/Android/Sdk` in `local.properties`. The included Gradle wrapper downloads dependencies on the first build.

```sh
git clone https://github.com/RyuusantaraProjects/CalmFocus-Fix.git
cd CalmFocus-Fix
./gradlew assembleDebug
# With USB debugging authorized
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Use `gradlew.bat` on Windows. Alternatively, open the project in Android Studio and run the `app` module. Updates require the same signing key.

### Firebase Authentication

1. Register `com.aistudio.calmfocus.fuwyzy` in the Firebase Console.
2. Enable **Authentication → Sign-in method → Email/Password**.
3. Save the app configuration as `app/google-services.json` and rebuild.

The missing Google Services file warning is expected for guest builds. Registration, email verification and login require a Firebase connection. Keep configuration and signing keys out of Git.

### Tests and releases

```sh
./gradlew testDebugUnitTest
./gradlew lintDebug
./gradlew connectedDebugAndroidTest
```

Only the last command requires a running emulator or a connected device. View the local test report at `app/build/reports/tests/testDebugUnitTest/index.html`.

Before distribution, check blocked and similar allowed domains, quota exhaustion, midnight rollover, revoked permissions, login in a configured build, notifications and persistence after restart on the target phone.

For a signed release, use a private keystore with alias `upload`. Set `KEYSTORE_PATH`, `STORE_PASSWORD` and `KEY_PASSWORD`, then run `./gradlew assembleRelease`. Back up signing materials securely.

## Data and privacy

Sessions on the same device share rules and local history. Signing out keeps local data. JSON exports contain rules without the PIN or credentials. Reset removes local rules, logs, PIN and settings. Android usage data, exported files and Firebase accounts remain. See the [privacy notice](PRIVACY.md).
