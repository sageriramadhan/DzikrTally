# Cara memasang Dzikr Tally / How to install Dzikr Tally

**[Bahasa Indonesia](#bahasa-indonesia)** · **[English](#english)** · [README](README.md)

---

## Bahasa Indonesia

Panduan ini untuk Anda yang belum pernah memasang aplikasi di luar Play Store. Pemasangan pertama biasanya yang paling lama. Setelah itu, memperbarui aplikasi jauh lebih singkat.

> [!NOTE]
> Animasi di halaman ini adalah simulasi. Alamat, port, dan kodenya hanya contoh, jadi angka di jam Anda pasti berbeda. Nama menu mengikuti Galaxy Watch7 dan bisa sedikit berbeda di jam lain.

**Isi:** [Yang disiapkan](#yang-disiapkan) · [1. Mode pengembang](#1-aktifkan-mode-pengembang-di-jam) · [2. Pilih cara](#2-pilih-cara-memasang) · [Komputer](#cara-a-dengan-komputer-windows-atau-mac) · [Ponsel](#cara-b-dengan-ponsel-android-tanpa-komputer) · [Setelah terpasang](#setelah-terpasang) · [Jika ada kendala](#jika-ada-kendala)

### Yang disiapkan

- Jam dengan **Wear OS 3 atau lebih baru**, misalnya Galaxy Watch4 ke atas atau Pixel Watch. Apple Watch, Galaxy Fit, dan Galaxy Watch lama dengan Tizen tidak didukung.
- Komputer Windows atau Mac. Jika tidak ada, ponsel Android juga bisa.
- Jam dan komputer (atau ponsel) tersambung ke **Wi-Fi yang sama**. Wi-Fi kantor, kampus, atau hotel sering memblokir sambungan ini, jadi lebih mudah di rumah.
- Baterai jam yang cukup.

### 1. Aktifkan mode pengembang di jam

Langkah ini memunculkan menu tersembunyi yang diperlukan untuk memasang aplikasi.

![Simulasi mengaktifkan mode pengembang di jam](docs/gambar/pasang/1-mode-pengembang-id.gif)

1. Di jam, buka **Pengaturan → Tentang jam → Informasi perangkat lunak**.
2. Ketuk **Vrsi prgkt lunak** (versi perangkat lunak) **lima kali** dengan cepat, sampai muncul pesan "Mode pengembang diaktifkan."
3. Kembali ke **Pengaturan**. Sekarang ada menu **Opsi pengembang**.

**Pixel Watch:** buka **Pengaturan → Sistem → Tentang → Versi**, lalu ketuk **Nomor build** tujuh kali.

### 2. Pilih cara memasang

| | Cara A: Komputer | Cara B: Ponsel Android |
|---|---|---|
| Alat | `adb`, alat resmi Google | Aplikasi pihak ketiga dari Play Store |
| Sudah kami uji | Ya, di Windows | Belum |
| Saran | **Pilih ini jika ada komputer** | Jika tidak ada komputer |

---

### Cara A: Dengan komputer (Windows atau Mac)

#### A1. Unduh dua berkas

1. **Aplikasinya:** buka [halaman rilis Dzikr Tally](https://github.com/sageriramadhan/DzikrTally/releases). Di rilis paling atas, buka **Assets**, lalu unduh berkas berakhiran `.apk`, misalnya `DzikrTally-1.3.1Beta.apk`.
2. **Alat pemasang dari Google** (SDK Platform-Tools): [untuk Windows](https://dl.google.com/android/repository/platform-tools-latest-windows.zip) atau [untuk Mac](https://dl.google.com/android/repository/platform-tools-latest-darwin.zip). Tautan ini berasal dari [situs resmi Android](https://developer.android.com/tools/releases/platform-tools).

#### A2. Satukan di satu folder

1. Ekstrak berkas ZIP tadi.
   - **Windows:** klik kanan berkas ZIP, pilih **Extract All** (Ekstrak Semua), lalu **Extract**.
   - **Mac:** klik dua kali berkas ZIP.
2. Buka hasilnya sampai Anda menemukan folder **platform-tools** yang berisi `adb.exe` (Windows) atau `adb` (Mac).
3. Pindahkan berkas `.apk` ke dalam folder **platform-tools** itu.

#### A3. Buka jendela perintah di folder itu

**Windows**

![Simulasi membuka PowerShell dari folder platform-tools](docs/gambar/pasang/3-buka-powershell-windows-id.gif)

1. Buka folder **platform-tools** di File Explorer.
2. Klik kolom alamat di atas, ketik `powershell`, lalu tekan **Enter**.

**Mac**

![Simulasi membuka folder platform-tools di Terminal](docs/gambar/pasang/3-buka-terminal-mac-id.gif)

1. Tekan **Command + Spasi**, ketik `Terminal`, lalu tekan **Return**.
2. Ketik `cd` lalu **spasi**.
3. Seret folder **platform-tools** dari Finder ke jendela Terminal, lalu tekan **Return**.

Biarkan jendela ini terbuka.

#### A4. Tampilkan kode di jam

![Simulasi menyalakan Debug nirkabel dan menampilkan kode](docs/gambar/pasang/2-debug-nirkabel-id.gif)

1. Di jam, buka **Pengaturan → Opsi pengembang**.
2. Nyalakan **Debug ADB**.
3. Buka **Debug nirkabel**, lalu nyalakan. Jika jam bertanya, pilih **Selalu izinkan di jaringan ini** atau **Izinkan**.
4. Ketuk **Pasangkan perangkat baru**. Jam menampilkan **kode enam angka** serta **alamat IP dan port**.
5. Biarkan layar ini terbuka. Kodenya berganti setiap kali layar ditutup.

> [!IMPORTANT]
> Ada **dua port yang berbeda**. Port di layar **Pasangkan perangkat baru** hanya untuk langkah pertama di bawah. Port di layar utama **Debug nirkabel** untuk langkah kedua.

#### A5. Pasangkan, sambungkan, dan pasang

Ketik perintah berikut satu per satu, lalu tekan **Enter** setelah masing-masing. Ganti angkanya dengan yang tampil di jam Anda.

**Windows**

![Simulasi perintah pemasangan di Windows](docs/gambar/pasang/4-pasang-windows-id.gif)

Pasangkan, dengan alamat dari layar **Pasangkan perangkat baru**. Saat muncul `Enter pairing code:`, ketik kode enam angka dari jam.

```powershell
.\adb pair 192.168.1.25:37123
```

Setelah muncul `Successfully paired`, kembali satu layar di jam. Pakai alamat dari layar utama **Debug nirkabel**.

```powershell
.\adb connect 192.168.1.25:41235
```

Setelah muncul `connected to`, pasang aplikasinya. Sesuaikan nama berkasnya jika versinya berbeda.

```powershell
.\adb install -r DzikrTally-1.3.1Beta.apk
```

**Mac**

![Simulasi perintah pemasangan di Mac](docs/gambar/pasang/4-pasang-mac-id.gif)

Urutannya sama, tetapi perintahnya diawali `./`.

```bash
./adb pair 192.168.1.25:37123
```

```bash
./adb connect 192.168.1.25:41235
```

```bash
./adb install -r DzikrTally-1.3.1Beta.apk
```

Jika muncul **Success**, Dzikr Tally sudah terpasang. Lanjut ke [Setelah terpasang](#setelah-terpasang).

---

### Cara B: Dengan ponsel Android (tanpa komputer)

> [!WARNING]
> Cara ini memakai aplikasi buatan pihak lain, bukan dari kami, dan **belum kami uji**. Aplikasi seperti ini mendapat akses luas ke jam Anda selama tersambung. Jika ragu, pakai komputer. Tampilan dan nama tombolnya juga bisa berubah.

Salah satu pilihannya adalah [GeminiMan WearOS Manager](https://play.google.com/store/apps/details?id=com.geminiman.wearosmanager) di Play Store.

1. Sambungkan ponsel dan jam ke Wi-Fi yang sama.
2. Di ponsel, unduh berkas `.apk` dari [halaman rilis Dzikr Tally](https://github.com/sageriramadhan/DzikrTally/releases). **Jangan membukanya di ponsel**, karena aplikasi ini hanya untuk jam.
3. Pasang aplikasi pengelola tadi di ponsel.
4. Di jam, ikuti [langkah A4](#a4-tampilkan-kode-di-jam) sampai kode enam angka muncul.
5. Di aplikasi pengelola, cari pilihan untuk **memasangkan** (pair) dengan Wireless debugging. Isi alamat IP, port, dan kode dari jam.
6. **Sambungkan** (connect) dengan alamat dan port dari layar utama **Debug nirkabel**.
7. Cari pilihan untuk memasang APK, lalu pilih berkas Dzikr Tally.

---

### Setelah terpasang

1. Di jam, buka daftar aplikasi dan ketuk **Dzikr Tally**. Tur singkat akan mengenalkan cara menghitung, lalu aplikasi bertanya apakah Anda ingin diingatkan.
2. Demi keamanan, matikan **Debug nirkabel** dan **Debug ADB** di **Opsi pengembang**. Dzikr Tally tetap berjalan normal.
3. Berkas `.apk` dan folder platform-tools boleh dihapus.

Cara memakai aplikasinya ada di [buku panduan (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.3.1-A5.pdf).

#### Menambahkan kartu dan widget

Keduanya menampilkan jumlah dzikir hari ini. Ketuk salah satunya untuk membuka penghitung.

![Simulasi menambahkan kartu dan widget Dzikr Tally](docs/gambar/pasang/5-kartu-widget-id.gif)

1. Di muka jam, geser ke kiri sampai halaman terakhir, lalu ketuk **+** (**Tambahkan tile**).
2. Gulir ke **Dzikr Tally**, lalu ketuk.
3. Pilih yang Anda inginkan. **Kartu** memenuhi satu layar, memuat grafik 7 hari, dan bergantian menampilkan sholat berikutnya setelah [lokasi atau kota diatur](#mengatur-jadwal-sholat). **Widget kecil** berbentuk pil dan bisa berbagi halaman dengan widget lain.

Widget kecil hanya ada di Wear OS 7 atau lebih baru. Nama menunya mengikuti Galaxy Watch7 dan bisa berbeda di jam lain.

#### Mengatur jadwal sholat

Jadwal dihitung di jam tanpa internet, untuk kota dan kabupaten di Indonesia.

![Simulasi membuka jadwal sholat dan mengizinkan lokasi](docs/gambar/pasang/8-jadwal-sholat-id.gif)

1. Dari penghitung, geser ke atas untuk membuka daftar dzikir, lalu ketuk ikon **Jadwal sholat** di tengah.
2. Pilih **Gunakan lokasi**, lalu izinkan. Pencarian pertama bisa sampai 1 menit, dan lebih mudah di dekat jendela.
3. Tidak ingin memakai lokasi? Pilih **Pilih kota**, lalu provinsi dan kota Anda.

Jadwalnya hasil perhitungan dan bisa berbeda 1-2 menit dari jadwal resmi.

#### Mengatur pengingat

Ada dua pengingat. **Sholat** datang saat waktu sholat tiba, dan memerlukan lokasi atau kota di atas. **Dzikir** datang 20 menit setelah Dzuhur, Ashar, dan Maghrib, jika Anda belum dzikir sejak waktu itu atau sesinya belum tuntas. Tanpa lokasi atau kota, pengingat dzikir memakai pukul 12.30 dan 18.30.

**Menyalakan dan memberi izin**

![Simulasi menyalakan pengingat dan mengizinkan notifikasi](docs/gambar/pasang/6-izin-pengingat-id.gif)

**Memilih waktunya**

![Simulasi memilih waktu pengingat](docs/gambar/pasang/7-ubah-pengingat-id.gif)

1. Setelah tur, pilih **Nyalakan**, lalu **Izinkan**. Jika memperbarui dari versi lama, pertanyaannya muncul sekali saat aplikasi dibuka.
2. Untuk mengaturnya, buka daftar dzikir, ketuk ikon pengaturan, lalu pilih **Pengingat**.
3. Ketuk sakelar di kanan untuk menyalakan atau mematikan **Sholat** dan **Dzikir**.
4. Ketuk namanya untuk memilih waktu sholat. Di layar Dzikir, Anda juga bisa mengubah jedanya menjadi 10, 20, atau 30 menit.

Pengingat dzikir bisa terlambat sampai sekitar 10 menit, dan tidak muncul jika aplikasi sedang terbuka.

**Memperbarui ke versi baru.** Unduh APK terbaru, nyalakan lagi **Debug ADB** dan **Debug nirkabel**, lalu ulangi `connect` dan `install -r`. Komputer yang sama biasanya tidak perlu dipasangkan lagi. Hitungan, riwayat, dan pengaturan Anda tetap ada.

**Menghapus aplikasi.** Hapus seperti aplikasi lain di jam. Riwayat dan pengaturan ikut terhapus, dan tidak ada cadangannya.

### Jika ada kendala

| Yang terjadi | Yang bisa dicoba |
|---|---|
| Menu **Opsi pengembang** tidak ada | Ulangi [langkah 1](#1-aktifkan-mode-pengembang-di-jam). Pastikan yang diketuk adalah versi perangkat lunak, bukan versi One UI. |
| `adb` is not recognized, atau `no such file or directory: ./adb` | Jendela perintah dibuka di folder yang salah. Ulangi [langkah A3](#a3-buka-jendela-perintah-di-folder-itu), dan pastikan mengetik `.\` di Windows atau `./` di Mac. |
| Mac menolak membuka `adb` | Buka **System Settings → Privacy & Security**, lalu pilih **Open Anyway** di dekat pesan tentang `adb`. Lakukan ini hanya jika Anda mengunduhnya dari situs Android di atas. |
| Mac meminta izin mencari perangkat di jaringan lokal | Pilih **Allow**. Jika terlanjur menolak, nyalakan Terminal di **System Settings → Privacy & Security → Local Network**. |
| Gagal saat `pair` | Kode atau port sudah berganti. Tutup layar kode di jam, buka lagi, lalu pakai angka yang baru. |
| Gagal saat `connect` | Pastikan memakai port dari layar utama **Debug nirkabel**, bukan dari layar kode. Port ini berganti setiap kali Debug nirkabel dinyalakan. |
| Tetap tidak tersambung | Pastikan Wi-Fi-nya sama, matikan VPN, dan jaga layar jam tetap menyala. Bisa juga mencoba lewat hotspot ponsel. |
| Wi-Fi jam mati sendiri | Di **Opsi pengembang**, nyalakan pilihan untuk menonaktifkan Wi-Fi otomatis. Kembalikan setelah selesai. |
| `more than one device/emulator` | Ada perangkat lain yang tersambung. Cabut ponsel dari kabel USB, atau tulis alamat jamnya: `.\adb -s 192.168.1.25:41235 install -r DzikrTally-1.3.1Beta.apk` |
| `failed to stat` atau berkas tidak ditemukan | Berkas `.apk` belum ada di folder platform-tools, atau namanya berbeda. Ketik `DzikrTally` lalu tekan **Tab** supaya namanya terisi sendiri. |
| Pengingat tidak muncul atau tidak bergetar | Pakai jamnya di tangan, karena jam menahan getar saat dilepas atau diisi daya. Lalu buka **Pengingat** di pengaturan Dzikr Tally. Jika tertulis **Izin notifikasi mati**, ketuk sakelarnya dan nyalakan izinnya. |
| Pengingat datang terlambat (Galaxy Watch) | Di pengaturan jam, buka **Baterai → Aplikasi nonaktif**. Jika Dzikr Tally ada di sana, keluarkan. |
| Lokasi belum didapat | Coba di dekat jendela atau di luar, dan pastikan lokasi jam menyala. Bisa juga memakai **Pilih kota**. |
| `INSTALL_FAILED_MISSING_SHARED_LIBRARY` | Anda sedang memasangnya di ponsel, bukan di jam. |
| `INSTALL_FAILED_OLDER_SDK` | Sistem jam terlalu lama. Dzikr Tally memerlukan Wear OS 3 atau lebih baru. |

Masih terkendala? [Tulis di Issues](https://github.com/sageriramadhan/DzikrTally/issues) dengan menyebutkan tipe jam, jenis komputer, dan pesan yang muncul. Jangan sertakan kode penyambungan.

[Kembali ke atas](#cara-memasang-dzikr-tally--how-to-install-dzikr-tally)

---

## English

This guide is for people who have never installed an app from outside the Play Store. The first install takes the longest. Updating later is much quicker.

> [!NOTE]
> The animations on this page are simulations. The addresses, ports, and codes are examples, so the numbers on your watch will be different. Menu names follow the Galaxy Watch7 and may differ slightly on other watches.

**Contents:** [What you need](#what-you-need) · [1. Developer mode](#1-turn-on-developer-mode-on-the-watch) · [2. Choose a method](#2-choose-a-method) · [Computer](#method-a-with-a-computer-windows-or-mac) · [Phone](#method-b-with-an-android-phone-no-computer) · [After installing](#after-installing) · [Troubleshooting](#troubleshooting)

### What you need

- A watch with **Wear OS 3 or later**, such as a Galaxy Watch4 or newer, or a Pixel Watch. Apple Watch, Galaxy Fit, and older Tizen-based Galaxy Watches are not supported.
- A Windows or Mac computer. If you don't have one, an Android phone also works.
- The watch and the computer (or phone) on the **same Wi-Fi network**. Office, campus, and hotel Wi-Fi often block this kind of connection, so home Wi-Fi is easier.
- Enough battery on the watch.

### 1. Turn on developer mode on the watch

This reveals a hidden menu that you need for installing the app.

![Simulation of turning on developer mode on the watch](docs/gambar/pasang/1-mode-pengembang-en.gif)

1. On the watch, open **Settings → About watch → Software information**.
2. Tap **Software version** quickly **five times**, until you see "Developer mode turned on."
3. Go back to **Settings**. There is now a **Developer options** menu.

**Pixel Watch:** open **Settings → System → About → Versions**, then tap **Build number** seven times.

### 2. Choose a method

| | Method A: Computer | Method B: Android phone |
|---|---|---|
| Tool | `adb`, Google's official tool | A third-party app from the Play Store |
| Tested by us | Yes, on Windows | Not yet |
| Advice | **Choose this if you have a computer** | If you have no computer |

---

### Method A: With a computer (Windows or Mac)

#### A1. Download two files

1. **The app:** open the [Dzikr Tally releases page](https://github.com/sageriramadhan/DzikrTally/releases). In the top release, open **Assets** and download the file ending in `.apk`, for example `DzikrTally-1.3.1Beta.apk`.
2. **Google's install tool** (SDK Platform-Tools): [for Windows](https://dl.google.com/android/repository/platform-tools-latest-windows.zip) or [for Mac](https://dl.google.com/android/repository/platform-tools-latest-darwin.zip). These links come from the [official Android site](https://developer.android.com/tools/releases/platform-tools).

#### A2. Put them in one folder

1. Extract the ZIP file.
   - **Windows:** right-click the ZIP file, choose **Extract All**, then **Extract**.
   - **Mac:** double-click the ZIP file.
2. Open the result until you find the **platform-tools** folder that contains `adb.exe` (Windows) or `adb` (Mac).
3. Move the `.apk` file into that **platform-tools** folder.

#### A3. Open a command window in that folder

**Windows**

![Simulation of opening PowerShell from the platform-tools folder](docs/gambar/pasang/3-buka-powershell-windows-en.gif)

1. Open the **platform-tools** folder in File Explorer.
2. Click the address bar at the top, type `powershell`, and press **Enter**.

**Mac**

![Simulation of opening the platform-tools folder in Terminal](docs/gambar/pasang/3-buka-terminal-mac-en.gif)

1. Press **Command + Space**, type `Terminal`, and press **Return**.
2. Type `cd` and a **space**.
3. Drag the **platform-tools** folder from Finder into the Terminal window, then press **Return**.

Keep this window open.

#### A4. Show the code on the watch

![Simulation of turning on Wireless debugging and showing the code](docs/gambar/pasang/2-debug-nirkabel-en.gif)

1. On the watch, open **Settings → Developer options**.
2. Turn on **ADB debugging**.
3. Open **Wireless debugging** and turn it on. If the watch asks, choose **Always allow on this network** or **Allow**.
4. Tap **Pair new device**. The watch shows a **six-digit code** and an **IP address and port**.
5. Keep this screen open. The code changes each time the screen is closed.

> [!IMPORTANT]
> There are **two different ports**. The port on the **Pair new device** screen is only for the first step below. The port on the main **Wireless debugging** screen is for the second step.

#### A5. Pair, connect, and install

Type these commands one at a time and press **Enter** after each. Replace the numbers with the ones on your watch.

**Windows**

![Simulation of the install commands on Windows](docs/gambar/pasang/4-pasang-windows-en.gif)

Pair, using the address on the **Pair new device** screen. When you see `Enter pairing code:`, type the six-digit code from the watch.

```powershell
.\adb pair 192.168.1.25:37123
```

After `Successfully paired`, go back one screen on the watch. Use the address on the main **Wireless debugging** screen.

```powershell
.\adb connect 192.168.1.25:41235
```

After `connected to`, install the app. Adjust the file name if your version is different.

```powershell
.\adb install -r DzikrTally-1.3.1Beta.apk
```

**Mac**

![Simulation of the install commands on a Mac](docs/gambar/pasang/4-pasang-mac-en.gif)

The order is the same, but the commands start with `./`.

```bash
./adb pair 192.168.1.25:37123
```

```bash
./adb connect 192.168.1.25:41235
```

```bash
./adb install -r DzikrTally-1.3.1Beta.apk
```

If you see **Success**, Dzikr Tally is installed. Continue to [After installing](#after-installing).

---

### Method B: With an Android phone (no computer)

> [!WARNING]
> This method uses an app made by someone else, not by us, and **we have not tested it**. Apps like this get broad access to your watch while connected. If in doubt, use a computer. Screens and button names may also change.

One option is [GeminiMan WearOS Manager](https://play.google.com/store/apps/details?id=com.geminiman.wearosmanager) on the Play Store.

1. Connect the phone and the watch to the same Wi-Fi network.
2. On the phone, download the `.apk` file from the [Dzikr Tally releases page](https://github.com/sageriramadhan/DzikrTally/releases). **Don't open it on the phone**, because this app is only for watches.
3. Install the manager app on the phone.
4. On the watch, follow [step A4](#a4-show-the-code-on-the-watch) until the six-digit code appears.
5. In the manager app, look for the option to **pair** with Wireless debugging. Enter the IP address, port, and code from the watch.
6. **Connect** using the address and port on the main **Wireless debugging** screen.
7. Look for the option to install an APK, then choose the Dzikr Tally file.

---

### After installing

1. On the watch, open the app list and tap **Dzikr Tally**. A short tour shows you how to count, then the app asks if you want reminders.
2. For safety, turn off **Wireless debugging** and **ADB debugging** in **Developer options**. Dzikr Tally keeps working normally.
3. You can delete the `.apk` file and the platform-tools folder.

The [user guide (PDF)](buku-panduan/Panduan-Dzikr-Tally-1.3.1-A5.pdf) explains how to use the app. It is in Indonesian only.

#### Adding the tile and widget

Both show how many dhikr you have counted today. Tap either one to open the counter.

![Simulation of adding the Dzikr Tally tile and widget](docs/gambar/pasang/5-kartu-widget-en.gif)

1. On the watch face, swipe left to the last page, then tap **+** to add a tile.
2. Scroll to **Dzikr Tally** and tap it.
3. Choose the one you want. The **tile** fills the screen, charts the last 7 days, and alternates with the next prayer once you [set a location or city](#setting-up-prayer-times). The **small widget** is pill-shaped and can share a page with other widgets.

The small widget needs Wear OS 7 or later. The steps follow the Galaxy Watch7 and may differ on other watches.

#### Setting up prayer times

Times are calculated on the watch without internet, for cities and regencies in Indonesia.

![Simulation of opening prayer times and allowing location](docs/gambar/pasang/8-jadwal-sholat-en.gif)

1. From the counter, swipe up to open the dzikr list, then tap the **Prayer times** icon in the middle.
2. Choose **Use location**, then allow it. The first search can take up to 1 minute and works better near a window.
3. Prefer not to share your location? Tap **Choose a city**, then pick your province and city.

The times are calculated and can differ from the official schedule by 1-2 minutes.

#### Setting up reminders

There are two kinds. **Prayer** arrives at each prayer time and needs the location or city above. **Dhikr** arrives 20 minutes after Dhuhr, Asr, and Maghrib if you haven't counted any dzikr since then, or if your session is unfinished. Without a location or city, dzikr reminders use 12:30 and 18:30.

**Turn on and allow**

![Simulation of turning on reminders and allowing notifications](docs/gambar/pasang/6-izin-pengingat-en.gif)

**Choose when**

![Simulation of choosing reminder times](docs/gambar/pasang/7-ubah-pengingat-en.gif)

1. After the tour, choose **Turn on**, then allow notifications. If you are updating from an older version, the app asks once when you open it.
2. To adjust them, open the dzikr list, tap the settings icon, then choose **Reminders**.
3. Tap the switch on the right to turn **Prayer** or **Dhikr** on or off.
4. Tap the name to choose prayer times. On the Dhikr screen, you can also change the delay to 10, 20, or 30 minutes.

Dzikr reminders can be up to about 10 minutes late, and don't appear while the app is open.

**Updating to a new version.** Download the latest APK, turn **ADB debugging** and **Wireless debugging** back on, then repeat `connect` and `install -r`. You usually don't need to pair the same computer again. Your counts, history, and settings are kept.

**Removing the app.** Uninstall it like any other app on the watch. This also deletes your history and settings, and there is no backup.

### Troubleshooting

| What happens | What to try |
|---|---|
| There is no **Developer options** menu | Repeat [step 1](#1-turn-on-developer-mode-on-the-watch). Make sure you tap the software version, not the One UI version. |
| `adb` is not recognized, or `no such file or directory: ./adb` | The command window is open in the wrong folder. Repeat [step A3](#a3-open-a-command-window-in-that-folder), and make sure you type `.\` on Windows or `./` on a Mac. |
| The Mac refuses to open `adb` | Open **System Settings → Privacy & Security** and choose **Open Anyway** near the message about `adb`. Only do this if you downloaded it from the Android site linked above. |
| The Mac asks to find devices on the local network | Choose **Allow**. If you already declined, turn on Terminal in **System Settings → Privacy & Security → Local Network**. |
| `pair` fails | The code or port has changed. Close the code screen on the watch, open it again, and use the new numbers. |
| `connect` fails | Use the port on the main **Wireless debugging** screen, not the one on the code screen. It changes every time Wireless debugging is turned on. |
| Still no connection | Check that both are on the same Wi-Fi network, turn off any VPN, and keep the watch screen on. You can also try a phone hotspot. |
| The watch turns its Wi-Fi off | In **Developer options**, turn on **Turn off automatic Wi-Fi**. Change it back when you are done. |
| `more than one device/emulator` | Another device is connected. Unplug any phone from USB, or name the watch: `.\adb -s 192.168.1.25:41235 install -r DzikrTally-1.3.1Beta.apk` |
| `failed to stat` or file not found | The `.apk` file is not in the platform-tools folder, or its name is different. Type `DzikrTally` and press **Tab** to fill in the name. |
| Reminders don't appear or vibrate | Wear the watch, because it holds back vibration while it is off your wrist or charging. Then open **Reminders** in the Dzikr Tally settings. If it says **Notifications are off**, tap the switch and allow notifications. |
| Reminders arrive late (Galaxy Watch) | In the watch settings, open **Battery → Sleeping apps**. If Dzikr Tally is listed, remove it. |
| Location not found | Try near a window or outdoors, and make sure the watch location is on. You can also use **Choose a city**. |
| `INSTALL_FAILED_MISSING_SHARED_LIBRARY` | You are installing it on a phone, not on the watch. |
| `INSTALL_FAILED_OLDER_SDK` | The watch software is too old. Dzikr Tally needs Wear OS 3 or later. |

Still stuck? [Open an issue](https://github.com/sageriramadhan/DzikrTally/issues) with your watch model, your computer type, and the message you see. Don't include the pairing code.

[Back to top](#cara-memasang-dzikr-tally--how-to-install-dzikr-tally)
