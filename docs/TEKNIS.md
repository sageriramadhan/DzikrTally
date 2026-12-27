# Catatan teknis

Fakta di bawah dicek 24 Desember 2026. Periksa lagi dokumentasi resmi sebelum dipakai.

## Perangkat
- Galaxy Watch 7 40 mm: Exynos W1000, RAM 2 GB, 432 x 432 px, 300 mAh.
- Jam Geri (dibaca lewat adb 24 Desember 2026): SM-L300, One UI 8 Watch, Wear OS 6 (Android 16, API 36), patch keamanan 5 Juli 2026. One UI 9 Watch (Wear OS 7) mulai dirilis global 21 Desember 2026, jadi versinya bisa berubah.
- Kepadatan layar 340 dpi: 1 dp = 2,125 px, jadi 432 px = sekitar 203 dp. Batas waktu layar jam 15 detik.
- Tombol Home tidak bisa diblokir. Simpan hitungan setiap perubahan.

## Pinch
- Samsung tidak membuka gestur pinch bawaannya untuk aplikasi lain, menurut README Anis.
- API resmi `Modifier.oneHandedGesture` memerlukan Wear OS 7 (API 37). Dokumentasi menyebut Pixel Watch 3 ke atas; dukungan Galaxy Watch **tidak ada** di jam Geri (SM-L300, API 37, dicek 25 Desember 2026): `Sdk.hasApiFeature(FEATURE_WEAR_GESTURE_DETECTION)` = false dan `getSupportedActions()` kosong. Pembaruan sistem bisa mengubahnya. Pada perangkat tanpa dukungan, API ini tidak melakukan apa-apa.
- Sejak 1.1.0, `SystemPinch` memakai `GestureInputManager` dari SDK jam langsung, bukan `Modifier.oneHandedGesture`, supaya pemilihannya ada di satu tempat dengan sensor kita (`pinchSource`). Dipakai hanya jika aksi utama didukung, menyala, dan berupa double pinch. Dicek ulang setiap aplikasi kembali ke depan. Jika gagal, pendeteksi sendiri mengambil alih.
- Menguji gestur Google tanpa gerakan (API 37 ke atas, juga di emulator): `adb shell cmd IWearGestureService gesture DoublePinch`.
- Jalur utama: detektor sendiri dari akselerometer dan giroskop. Titik awal untuk double pinch: dua hentakan berjarak 100-500 ms saat pergelangan tidak berputar. Kalibrasi di jam Geri.
- Buat alat rekam sensor sederhana di build debug untuk mengumpulkan contoh pinch dan gerakan biasa.
- Sensor jam Geri: akselerometer dan giroskop paling cepat 100 sampel per detik. Minta periode 10.000 mikrodetik. `SENSOR_DELAY_FASTEST` membuat aplikasi crash tanpa izin HIGH_SAMPLING_RATE_SENSORS, dan izin itu tidak diperlukan.
- Rekaman ada di jam pada `files/rekaman/*.csv` (waktu dalam ns, `a` akselerometer, `g` giroskop, `e` kejadian). Salinan di PC masuk folder `rekaman/`, yang tidak ikut Git.
- Sensor pinch menyala hanya di penghitung, mode redup, dan "Masih ingin berdzikir?", dan hanya jika pinch dinyalakan. Diperiksa di jam lewat `dumpsys sensorservice`.
- Getaran dan sentuhan layar mematikan pendeteksi sesaat (sampai 300 ms sesudahnya), supaya tidak terbaca sebagai pinch.
- Gestur double pinch bawaan Samsung (`setting_gesture_quick_action_on`) ikut mengenali pinch saat Dzikr Tally terbuka dan bergetar halus sekitar 120 ms. Getaran itu dari sistem, muncul sesudah pinch selesai, dan tidak bisa dimatikan dari aplikasi.
- Deteksi double pinch Samsung tidak bisa dipakai aplikasi ini. Dicoba 24 Desember 2026 di SM-L300 (Wear OS 6) atas izin Geri: pustaka `wear-sem-gesturemanager-lib` bisa dimuat, tetapi Android memblokir isinya sebagai antarmuka non-SDK (`api=blocked`, `denied`). Pembatas ini tidak diakali. Membaca log juga tertutup, karena `READ_LOGS` hanya untuk aplikasi sistem.
- Jangan sampai satu pinch terhitung dua kali jika kedua jalur aktif bersamaan.
- API sistem tidak mengirim gestur saat layar mati atau ambient. Mode redup harus tetap berada di mode interaktif.
- Motor SM-L300 mengabaikan angka kekuatan (amplitudo), walau sistem menyebut mendukungnya. Diukur 25 Desember 2026 dengan akselerometer: 80, 160, dan 255 sama kuat, sedangkan lama getaran berpengaruh. Karena itu Lembut, Sedang, dan Kuat dibedakan lewat lama dan pola (`buzzPattern`).
- Getaran jam dapat mengganggu akselerometer. Abaikan sensor sesaat setelah bergetar.

## Layar
- Jaga layar menyala hanya selama sesi, dan turunkan kecerahan jendela di mode redup.
- Pemakaian baterai sudah diukur, angkanya di TAHAPAN.md bagian 5A. Arus dibaca dengan `cmd battery get -f current_now`, yang diperbarui sekitar 30 detik sekali saat layar menyala. Pakai sesi beberapa menit, dan buang nilai pertamanya.

## Tautan
- Gestur: https://developer.android.com/training/wearables/compose/one-handed-gestures
- Memulai Wear OS: https://developer.android.com/training/wearables/get-started/creating

## Build release
- Jangan memakai `packageScope` di blok `optimization`. Pada 25 Desember 2026, APK release dengan `packageScope` crash saat dibuka (`IllegalAccessError` di `kotlin.sequences`). Tanpa `packageScope`, APK berjalan normal di jam Geri.
- Unit test tidak menangkap masalah seperti ini. Selalu coba APK release di jam sebelum dibagikan.

## Kartu dan widget
- Kode ada di `glance/`. Kartu memakai `Material3TileService` (stabil), widget memakai `GlanceWearWidget` (alpha). Jangan beri atribut `group`, karena itu membuat widget menggantikan kartu.
- Ganti hari: kartu membawa dua isi dalam satu timeline, jadi jam menukarnya sendiri. Widget memakai `AlarmManager.RTC` dengan jendela 10 menit, yang dipasang ulang setiap kali isi diminta.
- Animasi kartu (1.3.1) memakai ekspresi dinamis ProtoLayout dari jam sistem, jadi berjalan tanpa proses aplikasi. Isi kartu dipotong di tiap waktu sholat dan di pukul 00.00 (`domain/CardEntry.kt`) sampai akhir besok. Setelah itu kartu hanya berisi dzikir sampai isinya diminta ulang.
- Library widget memakai dua jalur pembaruan. Mode pengembang menyala: jam meminta isi. Mode pengembang mati: aplikasi mengirim isi. Jalur kedua diuji dengan memanggilnya langsung di versi sementara, bukan dengan mematikan mode pengembang.
- Aturan R8 untuk widget ada di `keepRules/rules.keep`.

## Pengingat
- Kode ada di `reminder/`, logikanya di `domain/Reminder.kt`. Alarm memakai `AlarmManager.setWindow` dengan jendela 10 menit, tanpa izin alarm tepat waktu. Di jam Geri, alarm 09.25 berbunyi pukul 09.35.
- Alarm dipasang ulang setelah berbunyi, saat pengaturan berubah, saat aplikasi ditutup, dan setelah jam menyala, diperbarui, atau diubah waktunya. Jangan memasangnya saat proses baru dimulai, karena alarm yang tertunda ikut terganti.
- Jam menahan popup dan getar selama tidak dipakai di tangan (log: "Not alerting: Device is off-body"). Uji pengingat harus dengan jam terpasang di pergelangan.
- Menguji dari adb: `ReminderTestReceiver`, hanya di versi debug.
- Hemat daya Samsung (MARs) membekukan Dzikr Uji sekitar 7 sampai 9 detik setelah layar mati, lalu menahan alarmnya (log: `MARs: filtAlarmsForFreeCess`). `setExactAndAllowWhileIdle` dan `setAlarmClock` sama-sama tertahan, dan tidak menyusul dalam 12 detik setelah layar menyala. Salaam tidak dibekukan (`FREEZE_SKIP_NOT_TARGET`). Dzikr Uji juga tidak dibekukan setelah dikecualikan dari hemat baterai lewat adb atau dikeluarkan dari Aplikasi nonaktif. Sejak itu alarmnya tiba dengan selisih 30 sampai 55 ms saat layar mati.
- Di jam Geri, Dzikr Tally dan Dzikr Uji masuk daftar Pengaturan > Baterai > Aplikasi nonaktif, dengan keterangan "Notifikasi mungkin tertunda". Mengeluarkan aplikasi dari daftar itu langsung menghentikan pembekuan, dibuktikan Geri pada 27 Desember 2026. Halaman izin standar Android (`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) di jam ini mengarah ke `FakeSettingsActivity`, jadi mungkin tidak bisa dipakai.
- Pengingat 12.30 di versi rilis 1.2.1 pada 27 Desember 2026 baru dikirim sistem pukul 13.04. Penyebabnya mungkin pembekuan yang sama, tetapi log waktu itu sudah tidak ada.
- Layar penuh (`setFullScreenIntent`) dari layar mati diblokir walaupun izinnya ada (log: `Background activity launch blocked`, `BAL_BLOCK`). Penampil notifikasi Samsung hanya boleh membukanya jika layarnya sendiri baru saja terlihat. Persetujuan eksplisit dari pembuatnya (`MODE_BACKGROUND_ACTIVITY_START_ALLOW_ALWAYS`) dan targetSdk 35 sudah dicoba, tetap diblokir. Untuk Salaam, sistem mencatat `BAL_ALLOW_ALLOWLISTED_UID`; alasannya belum diketahui.
- Saat layar penuh diblokir, jam juga tidak menampilkan popup atau bergetar. Jadi `setFullScreenIntent` jangan dikirim saat layar masih mati.
- Popup biasa bergetar tepat waktu dari layar mati jika jam di tangan. Layarnya mengikuti pengaturan jam: di jam Geri log mencatat `turnOnScreen=false`, jadi layar baru menyala saat tangan bergerak.
- Lima getaran dari layar mati: jam mengabaikan `vibrationPattern` milik saluran notifikasi, dan menolak getaran `USAGE_NOTIFICATION` dari latar belakang (`ignored_app_ops`). Yang berhasil: getaran bawaan popup, disusul empat getaran `USAGE_ALARM` dari receiver setelah 1,05 detik. Jenis alarm mungkin tetap bergetar saat Jangan ganggu atau saat jam terlepas, jadi keduanya harus diperiksa di Tahap C.
- Popup yang diketuk bisa membuka layar bercincin tanpa diblokir (`BAL_ALLOW_VISIBLE_WINDOW`).
- Layar penuh tanpa ketukan: kirim popup biasa dulu, tunggu layar menyala, lalu 0,5 detik kemudian kirim notifikasi kedua dengan `setFullScreenIntent`. Popup yang sudah terlihat membuatnya diizinkan (`BAL_ALLOW_VISIBLE_WINDOW`). Berhasil 3 dari 3 pada 27 Desember 2026, dengan layar dinyalakan lewat adb 1,5 sampai 5 detik setelah alarm. Popup yang dikirim saat layar mati tanpa menunggu layar menyala tetap diblokir.
- Siaran `SCREEN_ON` tidak sampai selama receiver alarm berjalan, jadi keadaan layar diperiksa tiap 0,2 detik. Receiver hanya diberi 10 detik, jadi percobaan ini menunggu paling lama 9 detik. Setelah itu yang tersisa popup biasa.
- Alarm sholat memakai `setExactAndAllowWhileIdle`, bukan `setAlarmClock`, supaya tidak dianggap alarm berikutnya di tampilan jam. Terbukti tepat waktu sekali dari layar mati setelah aplikasi keluar dari Aplikasi nonaktif.
- Jam yang dilepas: sistem menahan popup dan getarannya sendiri, tetapi getaran `USAGE_ALARM` tetap jalan (dicatat 27 Desember 2026). `isDeviceLocked` hanya berguna jika jam memakai kunci layar, dan jam Geri tidak. Karena itu `TYPE_LOW_LATENCY_OFFBODY_DETECT` dibaca sekali, paling lama 0,5 detik. Jika tidak menjawab, jam dianggap dipakai.
