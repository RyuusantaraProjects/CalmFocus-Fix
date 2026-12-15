# Contributing to CalmFocus

Laporan dan kontribusi dalam bahasa Indonesia atau Inggris dipersilakan. Gunakan [formulir masukan](https://github.com/RyuusantaraProjects/CalmFocus-Fix/issues/new?template=feedback.yml) untuk menceritakan pengalaman Anda. Semua issue bersifat publik. Gunakan contoh seperti `example.org` dan samarkan informasi pribadi. Untuk masalah keamanan, baca [SECURITY.md](SECURITY.md).

## Try CalmFocus on Android

You can help without writing code. Install the [release APK](https://github.com/RyuusantaraProjects/CalmFocus-Fix/releases), choose **Lanjutkan sebagai Tamu** and try one of these checks with a nonessential app or a test domain.

| Check | What to look for |
| --- | --- |
| Add `example.org` in **Blokir** | The supported browser shows a pause when the address bar exposes the blocked host. Unrelated domains still work. |
| Set a daily limit in **Batas App** | A fresh app stays accessible until its quota runs out. Earlier use today counts. |
| Close and reopen CalmFocus | The guest session, rules and selected routines persist. |
| Turn off usage access in Android | The dashboard indicates missing access. Restore it to resume quota tracking. |

Share the Android version, browser if relevant, permissions granted, steps and actual result in [GitHub Issues](https://github.com/RyuusantaraProjects/CalmFocus-Fix/issues). Include what helped and what felt confusing. Avoid private URLs, account details, PINs, raw logs and exports.

## Submit a change

1. Search open issues. Describe the behavior you intend to change before starting a large patch.
2. Fork the repository, branch from `main`, and follow the [build instructions](README.en.md#build-from-source). Guest-mode tests need no Firebase project.
3. Keep the change focused. Include a regression test for bug fixes where practical. Keep UI strings in Indonesian.
4. Run `./gradlew assembleDebug testDebugUnitTest lintDebug`. Run `./gradlew connectedDebugAndroidTest` with a connected device when applicable.
5. Open a pull request against `main`. Link the issue, explain the result, list tests run and mention anything you could not verify. Redact screenshots and keep signing material, local properties and Firebase configuration out of Git.

Code contributions are distributed under the [MIT License](LICENSE). Third-party components retain their own licenses.
