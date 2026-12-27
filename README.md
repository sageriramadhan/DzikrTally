<div align="center">

<img src="ikon/play-store-512.png" width="112" alt="Dzikr Tally icon">

# Dzikr Tally

**A standalone digital tasbih for Wear OS.**<br>
Count your dzikr from your wrist. No phone, no account, no internet.

**Tasbih digital mandiri untuk Wear OS.**<br>
Hitung dzikir dari pergelangan tangan. Tanpa ponsel, akun, atau internet.

![Wear OS 3+](https://img.shields.io/badge/Wear%20OS-3%2B-0B7A53)
![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF)
![Version 1.2.1-beta](https://img.shields.io/badge/version-1.2.1--beta-1FC98B)
[![License: GPL v3](https://img.shields.io/badge/license-GPL%20v3-6CB4FF)](LICENSE)

<img src="docs/gambar/layar-readme.png" width="640" alt="Three watch screens: counting 12 of 33, the dimmed counter, and target reached">

---

🌏 **[English](#english)** · **[Bahasa Indonesia](#bahasa-indonesia)**

📲 **[How to install](INSTALL.md#english)** · **[Cara memasang](INSTALL.md#bahasa-indonesia)**

</div>

---

## Bahasa Indonesia

**Daftar Isi:** [Unduh](#unduh) · [Panduan pemasangan](INSTALL.md#bahasa-indonesia) · [Fitur](#fitur) · [Privasi](#privasi) · [Yang diperlukan](#yang-diperlukan) · [_Build_](#build-dari-source-code) · [Teknologi](#teknologi) · [Berkontribusi](#berkontribusi) · [Limitasi](#keterbatasan-saat-ini) · [Lisensi](#license)

⌚ Dzikr Tally adalah tasbih digital untuk Wear OS. Hitung dzikir langsung dari pergelangan tangan, tanpa ponsel, akun, atau internet.

### Unduh

Unduh APK beta di [_Releases_](https://github.com/sageriramadhan/DzikrTally/releases). Ingat! Ini aplikasi jam, jadi pasang di jam, bukan di ponsel. [Panduan Lengkapnya bisa cek disini](INSTALL.md#bahasa-indonesia) Panduan tersebut menjelaskan caranya lewat Windows, Mac, dan ponsel Android.

Cara memakai aplikasinya ada di [Buku Panduan Pengguna (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.2.1-A5.pdf).

Aplikasi ini masih versi beta. Tentunya Aplikasi ini memiliki [keterbatasannya](#keterbatasan-saat-ini), anda dapat melakukan [_Report_](https://github.com/sageriramadhan/DzikrTally/issues) jika menemui Kendala.

### Fitur

- **Ketuk di mana saja untuk menghitung.** Seluruh layar dapat digunakan untuk Dzikir.
- **_Haptic Feedback._** Jam bergetar di setiap kelipatan yang Anda pilih, misalnya 33, dan saat target tercapai.
- **_Interactive Product Tour._** Saat pertama dibuka, tur singkat mengajak Anda mencoba setiap fitur secara langsung.
- **Sepuluh dzikir dan penghitung bebas.** Teks Arab, latin, dan arti, dengan target 1 sampai 999 untuk setiap dzikir.
- **Menghitung dengan pinch.** Tambah hitungan dengan satu atau dua cubitan jari, tanpa menyentuh layar. Denyut lembut di pergelangan menandai setiap hitungan, dan bisa diatur atau dimatikan.
- **Sesi dan riwayat.** Lanjutkan sesi yang belum tuntas, dan ada Riwayat untuk lihat kembali sampai 14 hari terakhir.
- **Kartu dan Widget.** Lihat jumlah dzikir hari ini tanpa membuka aplikasi. Kartu (_tile_) satu layar penuh juga menampilkan grafik 7 hari terakhir. [Cara menambahkannya](INSTALL.md#menambahkan-kartu-dan-widget).
- **Pengingat.** Jam mengingatkan pukul 12.30 dan 18.30 jika Anda belum dzikir hari itu, atau sesinya belum tuntas. Jamnya bisa diubah, dan pengingat hanya menyala jika Anda mengizinkannya. [Cara mengaturnya](INSTALL.md#mengatur-pengingat).
- **Sesuaikan tampilannya.** Lima warna tema, serta ukuran huruf terpisah untuk Arab, latin, dan arti.
- **Empat bahasa.** Indonesia, Inggris, Melayu, dan Arab.

### Privasi

Semua data tetap di jam Anda. Tidak ada akun, _server_, iklan, atau analitik, dan aplikasi tidak meminta izin internet. Sensor gerak hanya aktif saat penghitung terbuka dan _pinch_ dinyalakan.

Izin yang dipakai:

| Izin | Kegunaan |
|---|---|
| Getar | Tanda di setiap kelipatan, target, dan _pinch_ |
| Notifikasi | Menampilkan pengingat. Ditanyakan dulu, dan boleh ditolak |
| Berjalan setelah jam menyala | Memasang lagi jadwal pengingat setelah jam dinyalakan ulang |

Pengingat dibuat di jam itu sendiri, tanpa server.

### Yang diperlukan

- Jam dengan Wear OS 3 (API 30) atau lebih baru
- Akselerometer dan Giroskop pada Jam
- Wear OS 7 untuk Widget kecil. Kartu (_tile_) tidak memerlukannya.

Dzikr Tally sudah diuji di Galaxy Watch7 40 mm dengan Wear OS 6 dan Wear OS 7.

### _Build_ dari _Source Code_

Buka proyek ini di Android Studio, atau CLI. Perintah berikut untuk Windows PowerShell:

```powershell
git clone https://github.com/sageriramadhan/DzikrTally.git
cd DzikrTally
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"   # sesuaikan jika perlu

.\gradlew.bat testDebugUnitTest   # jalankan unit test
.\gradlew.bat assembleDebug       # buat APK
.\gradlew.bat installDebug        # pasang di jam yang tersambung lewat adb
```

Anda juga memerlukan Android SDK. Android Studio mengatur lokasinya secara otomatis. Tanpa Android Studio, atur `ANDROID_HOME` secara manual.

### Teknologi

- Kotlin, dengan Compose for Wear OS dan Material 3
- ProtoLayout untuk kartu, dan Glance Wear (alpha) untuk widget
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

**Mohon jangan mengubah bacaan dzikir.** Teks Arab, latin, arti, dan target di `data/dzikir.json` harus tetap seperti apa adanya. Jika ada yang tampak salah, [_Report on Issues_](https://github.com/sageriramadhan/DzikrTally/issues) beserta rujukannya, bukan dengan mengubahnya langsung.

### Keterbatasan saat ini

- **Bacaan dan target dzikir belum diperiksa Pihak yang berkompeten.** Jika menemukan kesalahan, silakan [_Report on Issues_](https://github.com/sageriramadhan/DzikrTally/issues).
- _Pinch_ bisa terlewat atau terhitung lebih. Jika jumlahnya harus tepat, ketuk layar.
- Di jam yang mendukung Google One Handed Gesture, Double Pinch memanfaatkan Fitur tersebut.
- Kartu dan Widget baru diuji di Galaxy Watch7 dengan Wear OS 7. Widget kecil memakai _library_ Google yang masih alpha.
- Setelah pukul 00.00, angka di Widget kecil bisa terlambat berganti sekitar 10 menit.
- Pengingat bisa terlambat sampai sekitar 10 menit, dan baru diuji di Galaxy Watch7. Selama jam tidak dipakai di tangan, pengingat masuk ke daftar notifikasi tanpa getar.
- Terjemahan yang ada pada Aplikasi belum diperiksa penutur asli.

---

## English

**Contents:** [Download](#download) · [Install guide](INSTALL.md#english) · [Features](#features) · [Privacy](#privacy) · [Requirements](#requirements) · [Build](#build-from-source) · [Tech stack](#tech-stack) · [Contributing](#contributing) · [Limitations](#known-limitations) · [License](#license)

⌚ Dzikr Tally is a standalone digital tasbih for Wear OS. Count your dzikr right from your wrist, without a phone, an account, or internet.

### Download

Get the beta APK from the [Releases page](https://github.com/sageriramadhan/DzikrTally/releases). Attention! It is a watch app, so install it on your watch, not on your phone. The [step-by-step install guide](INSTALL.md#english) covers Windows, Mac, and Android phones, in English and Indonesian.

The [user guide (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.2.1-A5.pdf) explains how to use the app. It is in Indonesian only.

This is a beta. Please read the [known limitations](#known-limitations) first, and [report any problems](https://github.com/sageriramadhan/DzikrTally/issues).

### Features

- **Tap anywhere to count.** The whole screen is the button, so you don't have to look for it.
- **Haptic Feedback.** The watch vibrates at every multiple you choose, such as 33, and when you reach your target.
- **Interactive Product Tour.** A short first-run tour lets you try each gesture on the counter itself.
- **Ten dzikr plus a free counter.** Arabic text, transliteration, and meaning, with a target from 1 to 999 for each.
- **Pinch to count.** Add a count with a single or double pinch, without touching the screen. A soft tick on your wrist confirms each one, and you can adjust it or turn it off.
- **Sessions and history.** Resume an interrupted session, and look back over the last 14 days.
- **Tile and widget.** See today's total without opening the app. The full-screen tile also charts the last 7 days. [How to add them](INSTALL.md#adding-the-tile-and-widget).
- **Reminders.** The watch reminds you at 12:30 and 18:30 if you haven't counted any dzikr that day, or if your session is unfinished. You can change both times, and reminders stay off unless you allow them. [How to set them up](INSTALL.md#setting-up-reminders).
- **Make it yours.** Five color themes, and a separate text size for the Arabic, transliteration, and meaning.
- **Four languages.** Indonesian, English, Malay, and Arabic, with a right-to-left layout for Arabic.

### Privacy

Everything stays on your watch. There are no accounts, servers, ads, or analytics, and the app does not request internet access. The motion sensors run only while the counter is open and pinch is turned on.

Permissions used:

| Permission | Purpose |
|---|---|
| Vibration | Feedback at every multiple, at your target, and for pinches |
| Notifications | Shows the reminders. The app asks first, and you can say no |
| Run at startup | Restores the reminder schedule after the watch restarts |

Reminders are created on the watch itself, without a server.

### Requirements

- A watch with Wear OS 3 (API 30) or later
- An accelerometer and a gyroscope, for pinch counting only
- Wear OS 7 for the small widget. The tile does not need it.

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
- ProtoLayout for the tile, and Glance Wear (alpha) for the widget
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
- The tile and widget have only been tested on a Galaxy Watch7 running Wear OS 7. The small widget uses a Google library that is still in alpha.
- After midnight, the small widget can take about 10 minutes to start the new day.
- Reminders can be up to about 10 minutes late and have only been tested on a Galaxy Watch7. While the watch is off your wrist, they go to the notification list without vibrating.
- The translations have not been checked by native speakers.

---
### License

Copyright © 2026 Sageri Fikri Ramadhan.

Dzikr Tally is licensed under the [GNU General Public License v3.0](LICENSE). You may use, change, and share the code. If you distribute your own version, you must also make its source code available under the same license. The app comes with no warranty.

The bundled fonts have their own license, listed below.

### Credits

Made by [Sageri Fikri Ramadhan](https://sageri.my.id).

The [Figtree](lisensi/Figtree-OFL.txt) and [Noto Naskh Arabic](lisensi/NotoNaskhArabic-OFL.txt) fonts are used under the SIL Open Font License.

[Back to top](#dzikr-tally)
