<div align="center">

<img src="ikon/play-store-512.png" width="112" alt="Dzikr Tally icon">

# Dzikr Tally

**A standalone digital tasbih for Wear OS.**<br>
Count your dzikr from your wrist. No phone, no account, no internet.

**Tasbih digital mandiri untuk Wear OS.**<br>
Hitung dzikir dari pergelangan tangan. Tanpa ponsel, akun, atau internet.

![Wear OS 3+](https://img.shields.io/badge/Wear%20OS-3%2B-0B7A53)
![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF)
![Version 1.1.0-beta](https://img.shields.io/badge/version-1.1.0--beta-1FC98B)
[![License: GPL v3](https://img.shields.io/badge/license-GPL%20v3-6CB4FF)](LICENSE)

<img src="docs/gambar/layar-readme.png" width="640" alt="Three watch screens: counting 12 of 33, the dimmed counter, and target reached">

**[English](#english)** · **[Bahasa Indonesia](#bahasa-indonesia)**

📲 **[How to install](INSTALL.md#english)** · **[Cara memasang](INSTALL.md#bahasa-indonesia)**

</div>

---

## English

**Contents:** [Download](#download) · [Install guide](INSTALL.md#english) · [Features](#features) · [Privacy](#privacy) · [Requirements](#requirements) · [Build](#build-from-source) · [Tech stack](#tech-stack) · [Contributing](#contributing) · [Limitations](#known-limitations) · [License](#license)

Dzikr Tally is a standalone digital tasbih for Wear OS. Count your dzikr right from your wrist, without a phone, an account, or internet.

### Download

Get the beta APK from the [Releases page](https://github.com/sageriramadhan/DzikrTally/releases). It is a watch app, so install it on your watch, not on your phone. The [step-by-step install guide](INSTALL.md#english) covers Windows, Mac, and Android phones, with animations, in English and Indonesian.

The [user guide (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.1.0-A5.pdf) explains how to use the app. It is in Indonesian only.

This is a beta. Please read the [known limitations](#known-limitations) first, and [report any problems](https://github.com/sageriramadhan/DzikrTally/issues).

### Features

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

### Privacy

Everything stays on your watch. There are no accounts, servers, ads, or analytics, and the app only asks for the vibration permission. The motion sensors run only while the counter is open and pinch is turned on.

### Requirements

- A watch with Wear OS 3 (API 30) or later
- An accelerometer and a gyroscope, for pinch counting only

Dzikr Tally has been tested on a Galaxy Watch7 40 mm running Wear OS 6 and Wear OS 7. Other watches have not been tested yet.

### Build from source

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

### Tech stack

- Kotlin, with Compose for Wear OS and Material 3
- DataStore and kotlinx.serialization for storage on the watch
- Counting and session logic kept apart from the UI, so it can be tested without a watch
- Built with help from Claude Code

### Project structure

| Folder | Contents |
|---|---|
| `app/` | The Wear OS app |
| `data/` | Dzikr texts and interface strings |
| `docs/` | Specification, decisions, and technical notes (Indonesian) |
| `buku-panduan/` | User guide (PDF, Indonesian) |

### Contributing

**Please do not change the dzikr texts.** The Arabic text, transliteration, meaning, and targets in `data/dzikir.json` must stay as they are. If something looks wrong, [open an issue](https://github.com/sageriramadhan/DzikrTally/issues) with a source instead of editing it.

### Known limitations

- **The dzikr texts and targets have not been reviewed by a religious scholar yet.** If you find a mistake, please [open an issue](https://github.com/sageriramadhan/DzikrTally/issues).
- Pinch detection can miss or add a count. When the exact number matters, tap the screen.
- On watches that support Google's one-handed gesture, double pinch uses it instead of the app's own detector. This has not been tested, because the test watch does not support it.
- The translations have not been checked by native speakers.

### License

Copyright © 2026 Sageri Fikri Ramadhan.

Dzikr Tally is licensed under the [GNU General Public License v3.0](LICENSE). You may use, change, and share the code. If you distribute your own version, you must also make its source code available under the same license. The app comes with no warranty.

The bundled fonts have their own license, listed below.

### Credits

Made by [Sageri Fikri Ramadhan](https://sageri.my.id).

The [Figtree](lisensi/Figtree-OFL.txt) and [Noto Naskh Arabic](lisensi/NotoNaskhArabic-OFL.txt) fonts are used under the SIL Open Font License.

[Back to top](#dzikr-tally)

---

## Bahasa Indonesia

**Isi:** [Unduh](#unduh) · [Panduan pemasangan](INSTALL.md#bahasa-indonesia) · [Fitur](#fitur) · [Privasi](#privasi) · [Yang diperlukan](#yang-diperlukan) · [Build](#build-dari-kode-sumber) · [Teknologi](#teknologi) · [Berkontribusi](#berkontribusi) · [Keterbatasan](#keterbatasan-saat-ini) · [Lisensi](#lisensi)

Dzikr Tally adalah tasbih digital mandiri untuk Wear OS. Hitung dzikir langsung dari pergelangan tangan, tanpa ponsel, akun, atau internet.

### Unduh

Unduh APK beta di [halaman Releases](https://github.com/sageriramadhan/DzikrTally/releases). Ini aplikasi jam, jadi pasang di jam, bukan di ponsel. [Panduan pemasangan langkah demi langkah](INSTALL.md#bahasa-indonesia) menjelaskan caranya lewat Windows, Mac, dan ponsel Android, lengkap dengan animasi.

Cara memakai aplikasinya ada di [buku panduan pengguna (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.1.0-A5.pdf).

Aplikasi ini masih versi beta. Baca dulu [keterbatasannya](#keterbatasan-saat-ini), dan [laporkan jika ada masalah](https://github.com/sageriramadhan/DzikrTally/issues).

### Fitur

- **Ketuk di mana saja untuk menghitung.** Seluruh layar adalah tombol, jadi Anda tidak perlu mencarinya.
- **Tetap menghitung saat redup.** Layar meredup supaya hemat baterai, dan ketukan tetap terhitung. Ada empat tingkat kecerahan.
- **Geser ke atas untuk mengganti dzikir.** Daftar naik menutupi penghitung, dan geser ke bawah untuk menutupnya.
- **Tanda getar.** Jam bergetar di setiap kelipatan yang Anda pilih, misalnya 33, dan saat target tercapai.
- **Tur interaktif.** Saat pertama dibuka, tur singkat mengajak Anda mencoba setiap gerakan langsung di penghitung.
- **Sepuluh dzikir dan penghitung bebas.** Teks Arab, latin, dan arti, dengan target 1 sampai 999 untuk setiap dzikir.
- **Menghitung dengan pinch (opsional).** Tambah hitungan dengan satu atau dua cubitan jari, tanpa menyentuh layar. Denyut lembut di pergelangan menandai setiap hitungan, dan bisa diatur atau dimatikan.
- **Sesi dan riwayat.** Lanjutkan sesi yang terputus, dan lihat kembali 14 hari terakhir.
- **Sesuaikan tampilannya.** Lima warna tema, serta ukuran huruf terpisah untuk Arab, latin, dan arti.
- **Empat bahasa.** Indonesia, Inggris, Melayu, dan Arab, dengan tata letak kanan ke kiri untuk bahasa Arab.

### Privasi

Semua data tetap di jam Anda. Tidak ada akun, server, iklan, atau analitik, dan aplikasi hanya meminta izin getar. Sensor gerak hanya aktif saat penghitung terbuka dan pinch dinyalakan.

### Yang diperlukan

- Jam dengan Wear OS 3 (API 30) atau lebih baru
- Akselerometer dan giroskop, hanya untuk menghitung dengan pinch

Dzikr Tally sudah diuji di Galaxy Watch7 40 mm dengan Wear OS 6 dan Wear OS 7. Jam lain belum diuji.

### Build dari kode sumber

Buka proyek ini di Android Studio, atau pakai baris perintah. Perintah berikut untuk Windows PowerShell:

```powershell
git clone https://github.com/sageriramadhan/DzikrTally.git
cd DzikrTally
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"   # sesuaikan jika perlu

.\gradlew.bat testDebugUnitTest   # jalankan unit test
.\gradlew.bat assembleDebug       # buat APK
.\gradlew.bat installDebug        # pasang di jam yang tersambung lewat adb
```

Anda juga memerlukan Android SDK. Android Studio mengatur lokasinya secara otomatis. Tanpa Android Studio, atur `ANDROID_HOME`.

### Teknologi

- Kotlin, dengan Compose for Wear OS dan Material 3
- DataStore dan kotlinx.serialization untuk penyimpanan di jam
- Logika hitungan dan sesi dipisahkan dari tampilan, jadi bisa diuji tanpa jam
- Dibuat dengan bantuan Claude Code

### Struktur proyek

| Folder | Isi |
|---|---|
| `app/` | Aplikasi Wear OS |
| `data/` | Bacaan dzikir dan teks antarmuka |
| `docs/` | Spesifikasi, keputusan, dan catatan teknis (bahasa Indonesia) |
| `buku-panduan/` | Buku panduan pengguna (PDF, bahasa Indonesia) |

### Berkontribusi

**Mohon jangan mengubah bacaan dzikir.** Teks Arab, latin, arti, dan target di `data/dzikir.json` harus tetap seperti adanya. Jika ada yang tampak salah, [buat laporan di Issues](https://github.com/sageriramadhan/DzikrTally/issues) beserta rujukannya, bukan dengan mengubahnya langsung.

### Keterbatasan saat ini

- **Bacaan dan target dzikir belum diperiksa ustadz.** Jika menemukan kesalahan, silakan [laporkan di Issues](https://github.com/sageriramadhan/DzikrTally/issues).
- Pinch bisa terlewat atau terhitung lebih. Jika jumlahnya harus tepat, ketuk layar.
- Di jam yang mendukung gestur satu tangan Google, double pinch memakai gestur itu, bukan pendeteksi milik aplikasi. Bagian ini belum diuji, karena jam yang dipakai menguji tidak mendukungnya.
- Terjemahannya belum diperiksa penutur asli.

### Lisensi

Hak cipta © 2026 Sageri Fikri Ramadhan.

Dzikr Tally dilisensikan dengan [GNU General Public License v3.0](LICENSE). Anda boleh memakai, mengubah, dan membagikan kodenya. Jika Anda menyebarkan versi Anda sendiri, kode sumbernya juga harus tersedia dengan lisensi yang sama. Aplikasi ini diberikan tanpa jaminan apa pun.

Huruf yang disertakan punya lisensi sendiri, yang tercantum di bawah.

### Kredit

Dibuat oleh [Sageri Fikri Ramadhan](https://sageri.my.id).

Huruf [Figtree](lisensi/Figtree-OFL.txt) dan [Noto Naskh Arabic](lisensi/NotoNaskhArabic-OFL.txt) dipakai dengan SIL Open Font License.

[Kembali ke atas](#dzikr-tally)
