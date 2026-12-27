# Rancangan versi 1.3.0: Jadwal Sholat

Usulan, 27 Desember 2026. Yang sudah diputuskan Geri dan yang masih usulan ada di bagian Perlu keputusan Geri. Tahap A sampai E sudah ditulis, lihat `TAHAPAN.md`. Setelah disetujui, keputusannya dipindahkan ke `KEPUTUSAN.md`, perilakunya ke `SPESIFIKASI.md`, dan tahapnya ke `TAHAPAN.md`.

## Tujuan
Melihat waktu sholat hari ini di jam tanpa internet, diingatkan saat waktu sholat tiba, dan diingatkan berdzikir setelahnya. Tanpa suara adzan.

## Layar
1. **Daftar dzikir:** ikon Jadwal sholat di antara Riwayat dan Pengaturan. Saat pertama dibuka, tampil penjelasan izin lokasi: "Gunakan lokasi" atau "Pilih kota".
2. **Jadwal:** kota terdekat dan zona waktu, sholat berikutnya, jamnya, dan sisa waktunya. Di bawahnya Subuh, Terbit, Dzuhur, Ashar, Maghrib, dan Isya. Setelah Isya, yang tampil Subuh besok. Sisa waktu berganti tiap menit. Di bawah daftar: kapan lokasi diperbarui, tombol Perbarui lokasi, dan Pilih kota.
3. **Pilih kota:** cadangan jika izin ditolak atau lokasi tidak didapat. Provinsi, lalu kota atau kabupaten. Kota pilihan dipakai terus sampai pengguna mengetuk Perbarui lokasi.
4. **Pengingat:** satu menu di Pengaturan dengan dua baris, Sholat dan Dzikir, masing-masing dengan saklar. Ketuk saklarnya untuk menyalakan atau mematikan, dan ketuk namanya untuk memilih waktu. Layar Dzikir juga memuat jeda: 10, 20, atau 30 menit.
5. Catatan di dasar layar Jadwal: "Hasil perhitungan. Bisa berbeda 1-2 menit dari jadwal resmi."

## Aturan
- Satu izin baru: lokasi perkiraan, dan boleh ditolak. Tetap tanpa internet dan lokasi latar belakang. Pengingat waktu sholat menambah izin alarm tepat waktu dan layar penuh.
- Lokasi tidak pernah ditebak. Tanpa lokasi atau kota, tidak ada jadwal, dan baris Sholat memintanya lebih dulu.
- Jam sholat memakai zona waktu jam pengguna. Untuk kota yang dipilih sendiri, dipakai zona waktu kotanya (WIB, WITA, WIT).
- Jika kota terdekat dalam data lebih dari 100 km, layar menulis bahwa jadwal di luar Indonesia belum didukung.
- Pengingat dzikir datang setelah Dzuhur, Ashar, dan Maghrib (permintaan Geri). Subuh dan Isya bisa ditambahkan. Jedanya 20 menit setelah masuk waktu, supaya jam tidak bergetar saat pengguna masih sholat, dan bisa terlambat sampai 10 menit lagi.
- Selama lokasi atau kota belum ada, pengingat dzikir memakai 12.30 dan 18.30, atau jam yang sudah diatur pengguna di 1.2.1. Layar Dzikir menampilkan kedua jam itu sebagai ganti daftar sholat. Setelah lokasi ada, daftar sholat menggantikannya.
- Pengingat dzikir menggantikan notifikasi waktu sholat yang belum ditutup, jadi tidak menumpuk.
- Syarat pengingat dzikir diperiksa per sholat: muncul jika belum ada hitungan sejak waktu sholat itu masuk, atau sesi hari itu belum tuntas. Aplikasi perlu menyimpan waktu hitungan terakhir. Untuk jam tetap, syaratnya masih per hari seperti 1.2.1.
- Saklar Dzikir dari 1.2.1 dipertahankan: yang mati tetap mati, yang nyala tetap nyala.
- Hari baru tetap pukul 00.00.

## Pengingat waktu sholat
Permintaan Geri, 27 Desember 2026, dengan contoh aplikasi Salaam di jamnya.
- Saat waktu sholat tiba, jam bergetar 5 kali. Layar tidak menyala sendiri. Begitu pengguna memencet layar atau mengangkat tangan, satu layar penuh menampilkan kota, nama sholat, jamnya, dan tombol centang.
- Popup notifikasi terlihat sekejap (sekitar 0,7 detik) sebelum layar penuh, karena jam hanya mengizinkan layar penuh setelah popupnya terlihat. Disetujui Geri setelah percobaan di Tahap A.
- Jika layar baru dinyalakan lebih dari 9 detik setelah waktunya, yang tampil popup biasa. Layar bercincin terbuka setelah popup diketuk.
- Cincin di sekeliling tombol mulai penuh, lalu hilang searah jarum jam dari posisi pukul 12 selama 7 detik. Hitungannya mulai saat layarnya tampil.
- Tombol centang menutup layar dan menghapus notifikasinya. Jika 7 detik habis, layar tertutup dan notifikasinya tetap ada. Centang belum mencatat apakah pengguna sudah sholat.
- Mati sampai pengguna menyalakannya. Setelah nyala, kelima waktu aktif dan bisa dimatikan satu per satu. Terbit tidak diingatkan.
- Hanya satu alarm terpasang, yaitu sholat berikutnya. Dipasang ulang setelah berbunyi, setelah jam menyala, dan saat waktu, zona waktu, atau lokasi berubah. Alarm yang terlambat lebih dari 10 menit tidak ditampilkan.
- Zona waktu berubah: pengingat waktu sholat berhenti sampai lokasi diperbarui, dan pengguna diberi tahu lewat satu notifikasi.
- Ini notifikasi biasa dengan layar penuh. Bukan Ongoing Activity atau Now Bar.

Izin: `USE_EXACT_ALARM` dan `USE_FULL_SCREEN_INTENT`. Salaam 3.4.0 di jam Geri memakai kedua izin ini, ditambah lokasi perkiraan.

Batasnya:
- Layar penuh yang dikirim saat layar masih mati diblokir jam Geri. Cara yang berhasil dan rinciannya ada di `TEKNIS.md`.
- Galaxy Watch membekukan aplikasi yang masuk daftar Aplikasi nonaktif, sehingga alarmnya terlambat. Saat pengingat dinyalakan, aplikasi menampilkan petunjuk mengeluarkan Dzikr Tally dari daftar itu.
- Play Store membatasi `USE_EXACT_ALARM` untuk aplikasi alarm dan kalender, dan mencabut izin layar penuh dari aplikasi tanpa fungsi alarm atau panggilan. Aplikasi sholat tidak disebut dalam halaman yang dibaca. Ini risiko saat terbit di Play Store. Cadangannya izin alarm yang dinyalakan pengguna di pengaturan jam.
- Empat getaran terakhir memakai jenis alarm, jadi sistem tidak menahannya sendiri. Aplikasi diam saat Jangan Ganggu menyala, jam diisi daya, terkunci, atau dilepas. Jam yang dilepas diketahui dari sensor lepas-jam yang dibaca sesaat, diizinkan Geri.
- Belum terbukti di jam Geri: apakah izin layar penuh langsung aktif pada APK dari GitHub, dan perilakunya saat jam dilepas, mode tidur, atau Jangan Ganggu.

## Lokasi hemat baterai
- Izin `ACCESS_COARSE_LOCATION` saja. Ketelitiannya sekitar 3 km persegi, dan bergeser 3 km hanya mengubah waktu sholat beberapa detik.
- Memakai `LocationManager` bawaan Android, bukan pustaka lokasi Google, supaya cocok dengan GPL 3.0. Penyedianya gabungan (`fused`, Android 12 ke atas) atau jaringan. Penyedia GPS tidak diminta langsung.
- Urutannya: lokasi tersimpan, lalu lokasi terakhir yang diketahui jam jika umurnya kurang dari 12 jam, lalu satu permintaan baru.
- Permintaan baru hanya saat layar Jadwal terbuka, paling sering sekali dalam 12 jam, dibatasi 60 detik, dan dibatalkan jika layarnya ditutup. Tombol Perbarui lokasi melewati batas 12 jam, tetapi tetap memakai lokasi yang umurnya kurang dari 20 menit karena Android menahan pencarian baru sesering itu.
- Tidak ada pemantauan lokasi, dan tidak ada permintaan dari alarm, kartu, atau widget. Pengingat memakai lokasi tersimpan.
- Jika gagal, lokasi tersimpan tetap dipakai dan tanggalnya ditampilkan. Jika belum pernah ada, layar menawarkan Pilih kota.
- Zona waktu berubah: pengingat setelah sholat ditahan sampai lokasi diperbarui. Selama itu dipakai jam tetap.
- Yang disimpan hanya koordinat yang dibulatkan ke 0,01 derajat (sekitar 1 km), kota terdekat, dan waktunya. Riwayat lokasi tidak disimpan.
- Batasnya: pindah kota di zona waktu yang sama, misalnya Jakarta ke Surabaya, membuat jadwal meleset sekitar 20 menit sampai layar Jadwal dibuka.

Belum terbukti: kecepatan lokasi perkiraan di Galaxy Watch7, terutama di dalam ruangan atau jauh dari ponsel, serta pemakaian baterainya.

## Perhitungan
Dasarnya rumus dari proyek JadwalSholat milik Geri, dengan koreksi:

| Bagian | Semula | Usulan |
|---|---|---|
| Subuh, Isya | -20°, -18° | Tetap |
| Tinggi matahari saat terbit dan Maghrib | -0,833° | -1° |
| Pengaman Subuh, Ashar, Maghrib, Isya | +2 menit, dibulatkan ke menit terdekat | +2 menit, dibulatkan ke atas |
| Pengaman Dzuhur | +2 menit | +3 menit, dibulatkan ke atas |
| Pengaman Terbit | Tidak ada | -2 menit, dibulatkan ke bawah |
| Posisi matahari | Sekali per hari | Dihitung pada tiap waktu sholat |
| Dataran tinggi | Ketinggian dari GPS | Geseran tetap 1 derajat dari data kota terdekat, hanya jika jadwal pembanding memakainya |

Hasil Tahap A, 27 Desember 2026, terhadap jadwal myQuran untuk 514 kota dan kabupaten:
- 511 daerah berselisih paling jauh 2 menit, dan 504 di antaranya paling jauh 1 menit, pada empat hari contoh di Desember 2026. Kota besar juga diuji untuk Maret, Juni, dan September.
- Kab. Nias Utara, Empat Lawang, dan Konawe Kepulauan berselisih 3 sampai 5 menit. Semua waktunya bergeser searah, seolah bujur di jadwal pembandingnya meleset sekitar 1 derajat, sedangkan titik kita cocok dengan letak daerahnya. Dugaan ini belum dipastikan ke jadwal Kemenag.
- Di 56 daerah, kebanyakan dataran tinggi, jadwal pembanding memajukan Terbit dan memundurkan Maghrib sekitar 4 menit. Besarnya seragam, tidak mengikuti ketinggian sebenarnya. Enam di antaranya, di pegunungan Papua, juga menggeser Subuh dan Isya.
- myQuran adalah pihak ketiga, jadi hasilnya tetap harus dicocokkan dengan jadwal resmi Kemenag.

## Data kota
Dipakai untuk nama kota terdekat, koreksi dataran tinggi, dan pilihan manual. Isinya 514 kota dan kabupaten di 38 provinsi, di `data/kota.csv` (25 KB) dan disalin ke aset aplikasi. Koordinat dari Wikidata (CC0), memakai ibu kota daerah jika tersedia. Untuk sebagian daerah dipakai titik lain karena lebih cocok dengan pembanding. Kolom koreksi: 0 tidak ada, 1 Terbit dan Maghrib, 2 juga Subuh dan Isya.

## Tahap
Berhenti setelah tiap tahap untuk dicoba Geri di jam.
- **Tahap A:** perhitungan, data kota, aturan lokasi, dan unit test. Juga alat uji di Dzikr Uji untuk mengukur waktu dan keberhasilan mendapat lokasi: di dalam ruangan, di luar, serta dengan dan tanpa ponsel. Alat uji yang sama memicu layar penuh percobaan saat layar mati. Selesai jika ada hasil ukur dari jam Geri, dan semua kota yang tersedia pembandingnya berselisih paling jauh 2 menit, dan penyimpangan lain terjelaskan.
- **Tahap B:** ikon, izin lokasi, layar Jadwal, dan Pilih kota di jam (Dzikr Uji). Termasuk izin ditolak, lokasi gagal, dan pemakaian baterai.
- **Tahap C:** pengingat waktu sholat dengan 5 getaran, layar penuh, dan cincin 7 detik. Termasuk petunjuk Aplikasi nonaktif, perilaku saat Jangan Ganggu dan saat jam dilepas, serta mencoba mempersingkat popup sekejapnya.
- **Tahap D:** pengingat dzikir setelah sholat, termasuk setelah jam dinyalakan ulang dan saat zona waktu berubah.
- **Tahap E:** empat bahasa, tata letak Arab, dokumen, dan APK rilis. Bagian Privasi di README dan buku panduan menyebut izin lokasi. Panduan 1.2.1 menulis bahwa aplikasi tidak meminta data lokasi, jadi edisi baru harus mengubahnya.

## Di luar versi ini
Suara adzan, catatan sholat, GPS presisi, kota di luar Indonesia, arah kiblat, imsak, serta jadwal di kartu dan widget.

## Rencana 1.4.0: luar Indonesia
Diputuskan Geri pada 27 Desember 2026: 1.3.0 tetap untuk Indonesia, dan dukungan luar negeri masuk 1.4.0. Rinciannya masih usulan:
- Pilihan metode perhitungan dan Ashar (satu atau dua kali bayangan). Aplikasi boleh menyarankan menurut lokasi, dan pengguna bisa menggantinya.
- Lokasi otomatis, dengan zona waktu jam termasuk jam musim panas.
- Nama kota atau wilayah sebagai ganti koordinat (keinginan Geri). Usulan Claude: dicari dari data kota di dalam aplikasi, supaya tetap tanpa internet.
- Di lintang tinggi, jadwal tidak ditampilkan sampai ada aturan khusus untuk daerah itu.
- Tiap metode diuji terhadap jadwal resmi negaranya dan ditinjau ustadz atau ahli falak.

## Perlu keputusan Geri
Sudah diputuskan Geri pada 27 Desember 2026: lokasi otomatis, pengingat waktu sholat satu layar penuh dengan cincin 7 detik, satu menu untuk kedua pengingat, dan pengingat dzikir setelah Dzuhur, Ashar, dan Maghrib.

Masih usulan:
1. Jadwal dibuka lewat ikon ketiga di daftar dzikir.
2. Syarat pengingat dzikir diperiksa per sholat, bukan per hari.
3. Jeda pengingat dzikir 20 menit.

## Sebelum rilis
Jadwal dicocokkan dengan sumber resmi Kemenag, dan rumus serta pengamannya ditinjau ustadz atau ahli falak.
