<div align="center">

<img src="ikon/play-store-512.png" width="112" alt="Dzikr Tally icon">

# Dzikr Tally

**A standalone digital tasbih for Wear OS.**<br>
Count your dzikr from your wrist. No phone, no account, no internet.

![Wear OS 3+](https://img.shields.io/badge/Wear%20OS-3%2B-0B7A53)
![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF)
![Version 1.1.0-beta](https://img.shields.io/badge/version-1.1.0--beta-1FC98B)
[![License: GPL v3](https://img.shields.io/badge/license-GPL%20v3-6CB4FF)](LICENSE)

<img src="docs/gambar/layar-readme.png" width="640" alt="Three watch screens: counting 12 of 33, the dimmed counter, and target reached">

[Download](#download) · [Install guide](INSTALL.md) · [Features](#features) · [Requirements](#requirements) · [Build](#build-from-source) · [User guide (PDF, Indonesian)](buku-panduan/Panduan-Dzikr-Tally-1.1.0-A5.pdf) · [Bahasa Indonesia](#bahasa-indonesia)

</div>

## Download

Get the beta APK from the [Releases page](https://github.com/sageriramadhan/DzikrTally/releases). It is a watch app, so install it on your watch, not on your phone. The [step-by-step install guide](INSTALL.md) covers Windows, Mac, and Android phones, with animations, in English and Indonesian.

This is a beta. Please read the [known limitations](#known-limitations) first, and [report any problems](https://github.com/sageriramadhan/DzikrTally/issues).

## Features

- **Tap anywhere to count.** The whole screen is the button, so you don't have to look for it.
- **Keeps counting while dimmed.** The screen dims to save battery, and taps still count. Choose from four brightness levels.
- **Swipe up to switch dzikr.** The list slides up over the counter, and a swipe down closes it.
- **Haptic cues.** The watch vibrates at every multiple you choose, such as 33, and when you reach your target.
- **Interactive tour.** A short first-run tour lets you try each gesture on the counter itself.
- **Ten dzikr plus a free counter.** Arabic text, transliteration, and meaning, with a target from 1 to 999 for each.
- **Pinch to count (optional).** Add a count with a single or double pinch, without touching the screen. A soft tick on your wrist confirms each one, and you can adjust it or turn it off.
- **Sessions and history.** Resume an interrupted session, and look back over the last 14 days.
- **Make it yours.** Five color themes, and a separate text size for the Arabic, transliteration, and meaning.
- **Four languages.** Indonesian, English, Malay, and Arabic, with a right-to-left layout for Arabic.

## Privacy

Everything stays on your watch. There are no accounts, servers, ads, or analytics, and the app only asks for the vibration permission. The motion sensors run only while the counter is open and pinch is turned on.

## Requirements

- A watch with Wear OS 3 (API 30) or later
- An accelerometer and a gyroscope, for pinch counting only

Dzikr Tally has been tested on a Galaxy Watch7 40 mm running Wear OS 6 and Wear OS 7. Other watches have not been tested yet.

## Build from source

Open the project in Android Studio, or use the command line. These commands are for Windows PowerShell:

```powershell
git clone https://github.com/sageriramadhan/DzikrTally.git
cd DzikrTally
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"   # adjust if needed

.\gradlew.bat testDebugUnitTest   # run the unit tests
.\gradlew.bat assembleDebug       # build the APK
.\gradlew.bat installDebug        # install on a watch connected through adb
```

You also need the Android SDK. Android Studio sets its path for you. Without it, set `ANDROID_HOME`.

## Tech stack

- Kotlin, with Compose for Wear OS and Material 3
- DataStore and kotlinx.serialization for storage on the watch
- Counting and session logic kept apart from the UI, so it can be tested without a watch
- Built with help from Claude Code

## Project structure

| Folder | Contents |
|---|---|
| `app/` | The Wear OS app |
| `data/` | Dzikr texts and interface strings |
| `docs/` | Specification, decisions, and technical notes (Indonesian) |
| `buku-panduan/` | User guide (PDF, Indonesian) |

## Contributing

**Please do not change the dzikr texts.** The Arabic text, transliteration, meaning, and targets in `data/dzikir.json` must stay as they are. If something looks wrong, [open an issue](https://github.com/sageriramadhan/DzikrTally/issues) with a source instead of editing it.

## Known limitations

- **The dzikr texts and targets have not been reviewed by a religious scholar yet.** If you find a mistake, please [open an issue](https://github.com/sageriramadhan/DzikrTally/issues).
- Pinch detection can miss or add a count. When the exact number matters, tap the screen.
- On watches that support Google's one-handed gesture, double pinch uses it instead of the app's own detector. This has not been tested, because the test watch does not support it.
- The translations have not been checked by native speakers.

## Bahasa Indonesia

Dzikr Tally adalah tasbih digital untuk jam Wear OS, tanpa ponsel, akun, atau internet. Ketuk layar di mana saja untuk menghitung, dan jam akan bergetar pada kelipatan yang Anda pilih. Tersedia sepuluh bacaan dengan teks Arab, latin, dan arti, ditambah Dzikir bebas.

Versi beta bisa diunduh di [halaman Releases](https://github.com/sageriramadhan/DzikrTally/releases). Baru pertama kali memasang? Ikuti [panduan pemasangan langkah demi langkah](INSTALL.md#bahasa-indonesia) untuk Windows, Mac, dan ponsel Android. Cara pakai lengkapnya ada di [buku panduan (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.1.0-A5.pdf). Bacaan dan target belum diperiksa ustadz. Jika menemukan kesalahan, silakan [laporkan di sini](https://github.com/sageriramadhan/DzikrTally/issues).

## License

Copyright © 2026 Sageri Fikri Ramadhan.

Dzikr Tally is licensed under the [GNU General Public License v3.0](LICENSE). You may use, change, and share the code. If you distribute your own version, you must also make its source code available under the same license. The app comes with no warranty.

The bundled fonts have their own license, listed below.

## Credits

Made by [Sageri Fikri Ramadhan](https://sageri.my.id).

The [Figtree](lisensi/Figtree-OFL.txt) and [Noto Naskh Arabic](lisensi/NotoNaskhArabic-OFL.txt) fonts are used under the SIL Open Font License.
