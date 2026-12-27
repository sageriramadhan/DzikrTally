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
- Library widget memakai dua jalur pembaruan. Mode pengembang menyala: jam meminta isi. Mode pengembang mati: aplikasi mengirim isi. Jalur kedua diuji dengan memanggilnya langsung di versi sementara, bukan dengan mematikan mode pengembang.
- Aturan R8 untuk widget ada di `keepRules/rules.keep`.

## Pengingat
- Kode ada di `reminder/`, logikanya di `domain/Reminder.kt`. Alarm memakai `AlarmManager.setWindow` dengan jendela 10 menit, tanpa izin alarm tepat waktu. Di jam Geri, alarm 09.25 berbunyi pukul 09.35.
- Alarm dipasang ulang setelah berbunyi, saat pengaturan berubah, saat aplikasi ditutup, dan setelah jam menyala, diperbarui, atau diubah waktunya. Jangan memasangnya saat proses baru dimulai, karena alarm yang tertunda ikut terganti.
- Jam menahan popup dan getar selama tidak dipakai di tangan (log: "Not alerting: Device is off-body"). Uji pengingat harus dengan jam terpasang di pergelangan.
- Menguji dari adb: `ReminderTestReceiver`, hanya di versi debug.
