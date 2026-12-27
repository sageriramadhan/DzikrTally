<div align="center">

<img src="ikon/play-store-512.png" width="112" alt="Dzikr Tally icon">

# Dzikr Tally

**A standalone digital tasbih for Wear OS.**<br>
Count your dzikr from your wrist. No phone, no account, no internet.

**Tasbih digital mandiri untuk Wear OS.**<br>
Hitung dzikir dari pergelangan tangan. Tanpa ponsel, akun, atau internet.

![Wear OS 3+](https://img.shields.io/badge/Wear%20OS-3%2B-0B7A53)
![Kotlin 2.5.0](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF)
![Version 1.3.1-beta](https://img.shields.io/badge/version-1.3.1--beta-1FC98B)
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

Cara memakai aplikasinya ada di [Buku Panduan Pengguna (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.3.1-A5.pdf).

Aplikasi ini masih versi beta. Tentunya Aplikasi ini memiliki [keterbatasannya](#keterbatasan-saat-ini), anda dapat melakukan [_Report_](https://github.com/sageriramadhan/DzikrTally/issues) jika menemui Kendala.

### Fitur

- **Ketuk di mana saja untuk menghitung.** Seluruh layar dapat digunakan untuk Dzikir.
- **_Haptic Feedback._** Jam bergetar di setiap kelipatan yang Anda pilih, misalnya 33, dan saat target tercapai.
- **_Interactive Product Tour._** Saat pertama dibuka, tur singkat mengajak Anda mencoba setiap fitur secara langsung.
- **Sepuluh dzikir dan penghitung bebas.** Teks Arab, latin, dan arti, dengan target 1 sampai 999 untuk setiap dzikir.
- **Menghitung dengan pinch.** Tambah hitungan dengan satu atau dua cubitan jari, tanpa menyentuh layar. Denyut lembut di pergelangan menandai setiap hitungan, dan bisa diatur atau dimatikan.
- **Sesi dan riwayat.** Lanjutkan sesi yang belum tuntas, dan ada Riwayat untuk lihat kembali sampai 14 hari terakhir.
- **Kartu dan Widget.** Lihat jumlah dzikir hari ini tanpa membuka aplikasi. Kartu (_tile_) satu layar penuh bergantian menampilkan jumlah dzikir dan waktu sholat berikutnya tiap 5 detik, dengan grafik 7 hari terakhir. [Cara menambahkannya](INSTALL.md#menambahkan-kartu-dan-widget).
- **Jadwal sholat tanpa internet.** Waktu sholat untuk 514 kota dan kabupaten di Indonesia, dihitung langsung di jam. Kota ditemukan otomatis, atau Anda pilih sendiri. [Cara mengaturnya](INSTALL.md#mengatur-jadwal-sholat).
- **Pengingat sholat.** Saat waktu sholat tiba, jam bergetar dan menampilkan satu layar penuh. Tanpa suara adzan, dan mati sampai Anda menyalakannya.
- **Pengingat dzikir.** Datang 20 menit setelah Dzuhur, Ashar, dan Maghrib, jika Anda belum dzikir sejak waktu itu atau sesinya belum tuntas. Tanpa lokasi atau kota, pengingat memakai pukul 12.30 dan 18.30. [Cara mengaturnya](INSTALL.md#mengatur-pengingat).
- **Sesuaikan tampilannya.** Lima warna tema, serta ukuran huruf terpisah untuk Arab, latin, dan arti.
- **Empat bahasa.** Indonesia, Inggris, Melayu, dan Arab.

### Privasi

Semua data tetap di jam Anda. Tidak ada akun, _server_, iklan, atau analitik, dan aplikasi tidak meminta izin internet. Sensor gerak hanya aktif saat penghitung terbuka dan _pinch_ dinyalakan.

**Lokasi** hanya dipakai untuk menentukan kota pada jadwal sholat. Aplikasi memakai lokasi perkiraan, mencarinya hanya saat layar Jadwal terbuka, dan menyimpan satu titik terakhir yang dibulatkan ke sekitar 1 km. Riwayat lokasi tidak disimpan. Anda boleh menolak izinnya dan memilih kota sendiri.

Jika pengingat sholat menyala, aplikasi membaca sensor lepas-jam sesaat pada tiap waktu sholat, supaya jam tidak bergetar saat dilepas.

Izin yang dipakai:

| Izin | Kegunaan |
|---|---|
| Getar | Tanda di setiap kelipatan, target, dan _pinch_ |
| Notifikasi | Menampilkan pengingat. Ditanyakan dulu, dan boleh ditolak |
| Lokasi perkiraan | Menemukan kota untuk jadwal sholat. Ditanyakan dulu, dan boleh ditolak |
| Alarm tepat waktu | Pengingat sholat datang tepat pada waktunya |
| Notifikasi layar penuh | Menampilkan layar pengingat sholat |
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
- **Jadwal sholat adalah hasil perhitungan, dan belum ditinjau ustadz atau ahli falak.** Hasilnya bisa berbeda 1-2 menit dari jadwal resmi. Di Kab. Nias Utara, Empat Lawang, dan Konawe Kepulauan, selisihnya 3 sampai 5 menit dari jadwal pembanding. Utamakan adzan atau jadwal resmi di tempat Anda.
- Jadwal sholat baru tersedia untuk Indonesia. Setelah pindah kota, buka layar Jadwal supaya lokasinya diperbarui.
- Pengingat dzikir bisa terlambat sampai sekitar 10 menit. Di Galaxy Watch, kedua pengingat bisa lebih terlambat jika Dzikr Tally masuk daftar **Aplikasi nonaktif**. [Cara mengeluarkannya](INSTALL.md#jika-ada-kendala).
- Pengingat baru diuji di Galaxy Watch7. Selama jam tidak dipakai di tangan, pengingat masuk ke daftar notifikasi tanpa getar.
- Terjemahan yang ada pada Aplikasi belum diperiksa penutur asli.

---

## English

**Contents:** [Download](#download) · [Install guide](INSTALL.md#english) · [Features](#features) · [Privacy](#privacy) · [Requirements](#requirements) · [Build](#build-from-source) · [Tech stack](#tech-stack) · [Contributing](#contributing) · [Limitations](#known-limitations) · [License](#license)

⌚ Dzikr Tally is a standalone digital tasbih for Wear OS. Count your dzikr right from your wrist, without a phone, an account, or internet.

### Download

Get the beta APK from the [Releases page](https://github.com/sageriramadhan/DzikrTally/releases). Attention! It is a watch app, so install it on your watch, not on your phone. The [step-by-step install guide](INSTALL.md#english) covers Windows, Mac, and Android phones, in English and Indonesian.

The [user guide (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.3.1-A5.pdf) explains how to use the app. It is in Indonesian only.

This is a beta. Please read the [known limitations](#known-limitations) first, and [report any problems](https://github.com/sageriramadhan/DzikrTally/issues).

### Features

- **Tap anywhere to count.** The whole screen is the button, so you don't have to look for it.
- **Haptic Feedback.** The watch vibrates at every multiple you choose, such as 33, and when you reach your target.
- **Interactive Product Tour.** A short first-run tour lets you try each gesture on the counter itself.
- **Ten dzikr plus a free counter.** Arabic text, transliteration, and meaning, with a target from 1 to 999 for each.
- **Pinch to count.** Add a count with a single or double pinch, without touching the screen. A soft tick on your wrist confirms each one, and you can adjust it or turn it off.
- **Sessions and history.** Resume an interrupted session, and look back over the last 14 days.
- **Tile and widget.** See today's total without opening the app. The full-screen tile alternates between your count and the next prayer time every 5 seconds, and charts the last 7 days. [How to add them](INSTALL.md#adding-the-tile-and-widget).
- **Prayer times without internet.** Times for 514 cities and regencies in Indonesia, calculated on the watch. It finds your city, or you can choose one. [How to set it up](INSTALL.md#setting-up-prayer-times).
- **Prayer reminders.** At each prayer time, the watch vibrates and shows a full-screen reminder. There is no adhan sound, and reminders stay off until you turn them on.
- **Dzikr reminders.** They arrive 20 minutes after Dhuhr, Asr, and Maghrib if you haven't counted any dzikr since then, or if your session is unfinished. Without a location or city, they use 12:30 and 18:30. [How to set them up](INSTALL.md#setting-up-reminders).
- **Make it yours.** Five color themes, and a separate text size for the Arabic, transliteration, and meaning.
- **Four languages.** Indonesian, English, Malay, and Arabic, with a right-to-left layout for Arabic.

### Privacy

Everything stays on your watch. There are no accounts, servers, ads, or analytics, and the app does not request internet access. The motion sensors run only while the counter is open and pinch is turned on.

**Location** is used only to find your city for prayer times. The app uses approximate location, looks for it only while the Prayer times screen is open, and keeps one last point, rounded to about 1 km. It keeps no location history. You can say no and choose a city yourself.

If prayer reminders are on, the app briefly reads the off-body sensor at each prayer time, so the watch doesn't vibrate while you're not wearing it.

Permissions used:

| Permission | Purpose |
|---|---|
| Vibration | Feedback at every multiple, at your target, and for pinches |
| Notifications | Shows the reminders. The app asks first, and you can say no |
| Approximate location | Finds your city for prayer times. The app asks first, and you can say no |
| Exact alarms | Delivers prayer reminders on time |
| Full-screen notifications | Shows the prayer reminder screen |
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
- **Prayer times are calculated and have not been reviewed by a religious scholar or an astronomer.** They can differ from the official schedule by 1-2 minutes. In North Nias, Empat Lawang, and Konawe Islands, they differ from the comparison schedule by 3 to 5 minutes. Follow the adhan or the official schedule where you are.
- Prayer times only cover Indonesia. After moving to another city, open the Prayer times screen to update your location.
- Dzikr reminders can be up to about 10 minutes late. On a Galaxy Watch, both kinds can be later still if Dzikr Tally is in the **Sleeping apps** list. [How to remove it](INSTALL.md#troubleshooting).
- Reminders have only been tested on a Galaxy Watch7. While the watch is off your wrist, they go to the notification list without vibrating.
- The translations have not been checked by native speakers.

---
### License

Copyright © 2026 Sageri Fikri Ramadhan.

Dzikr Tally is licensed under the [GNU General Public License v3.0](LICENSE). You may use, change, and share the code. If you distribute your own version, you must also make its source code available under the same license. The app comes with no warranty.

The bundled fonts have their own license, listed below.

### Credits

Made by [Sageri Fikri Ramadhan](https://sageri.my.id).

City coordinates come from [Wikidata](https://www.wikidata.org) (CC0).

The [Figtree](lisensi/Figtree-OFL.txt) and [Noto Naskh Arabic](lisensi/NotoNaskhArabic-OFL.txt) fonts are used under the SIL Open Font License.

[Back to top](#dzikr-tally)
