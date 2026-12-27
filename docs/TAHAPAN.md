# Tahapan

Selesaikan satu tahap, jalankan unit test, pasang di jam, lalu tunggu hasil uji Geri.

## Tahap 0: Persiapan
Periksa proyek Android Studio, SDK, dan koneksi jam. Tanyakan versi One UI Watch dan applicationId. Pasang ikon dari `ikon/res`.
Selesai jika aplikasi kosong bernama Dzikr Tally berjalan di jam dengan ikon yang benar.

## Tahap 1: Inti
Penghitung, Dzikir bebas, bacaan panjang, Daftar, Detail, getaran, dan penyimpanan.
Selesai jika:
- +1, -1, dan Reset benar, dan -1 berhenti di 0.
- Hitungan bertahan setelah aplikasi ditutup paksa.
- Target bisa diubah dan langsung dipakai.
- Getar kelipatan benar untuk 33 pada target 100 (33, 66, 99, lalu getar target di 100).

## Tahap 2: Sesi
Mode redup, Target tercapai, Tidak ada aktivitas, serta Lanjutkan atau Mulai baru.
Selesai jika semua batas waktu sesuai spesifikasi, dan tekan lama di mode redup tidak menambah hitungan.

## Tahap 3: Pendukung
Riwayat 14 hari, Pengaturan, Bahasa (empat bahasa), Sambutan, Panduan, dan Tentang.
Susun dulu tabel semua teks dalam empat bahasa untuk disetujui Geri.
Selesai jika sesi yang melewati tengah malam terbagi ke dua tanggal, dan tata letak Arab benar.

## Tahap 4: Pinch
Rekam contoh sensor, kalibrasi, lalu aktifkan Single dan Double. Berhenti setelah tiap bagian untuk diuji Geri.
- 4A: alat rekam di versi uji (`app/src/debug`, ikon "Rekam Pinch"). Geri merekam 13 sesi: 100 single, 100 double, 10 menit gerakan biasa.
- 4B: pendeteksi terpisah dari UI, diuji dengan rekaman. Sebagian rekaman disisihkan khusus untuk pengujian.
- 4C: pengaturan Pinch dan Sensitivitas, mode redup, layar pertanyaan, dan teks pinch.

Target akurasi: Double minimal 95 dari 100 dan paling banyak 1 salah hitung dalam 10 menit. Single minimal 90 dari 100 dan paling banyak 3. Jika Single tidak mencapai target, Geri yang memutuskan nasibnya. Catat hasilnya di sini.

Hasil 4B, 24 Desember 2026, dari rekaman Geri di SM-L300 (dihitung oleh `PinchRecordingTest`):

| Mode | Sensitivitas | Terdeteksi dari 100 | Salah hitung dalam 10 menit |
|---|---|---|---|
| Double | Rendah | 94 | 0 |
| Double | Sedang | 98 | 1 |
| Double | Tinggi | 98 | 4 |
| Single | Rendah | 79 | 2 |
| Single | Sedang | 87 | 6 |
| Single | Tinggi | 92 | 8 |

- Ambang ditala hanya dengan single 1 dan 3, double 1 dan 3, serta menit pertama tiap sesi biasa. Di rekaman yang disisihkan, pada Sedang: Double 48 dari 50 dengan 1 salah hitung, Single 43 dari 50 dengan 4 salah hitung (5 menit).
- Sesi bebas (4) tidak punya tanda waktu, jadi yang dibandingkan hanya jumlahnya dengan 25.
- Double Sedang memenuhi target. Single belum memenuhi target di sensitivitas mana pun.
- Ini hasil dari rekaman, belum dari pemakaian langsung di jam.

Percobaan langsung 4C, 24 Desember 2026: sebagian double pinch Geri tidak terhitung. Sinyalnya diputar ulang dari log Samsung (31 double pinch yang dikenali jam): hanya 21 yang lolos aturan 4B, karena pinch saat dipakai lebih lembut (hentakan 2-3) daripada saat direkam. Ambang Double diturunkan, dengan syarat jarak antarhentakan paling lama 340 ms.

| Double, aturan baru | Rekaman, dari 100 | Salah hitung dalam 10 menit | Pinch langsung, dari 31 |
|---|---|---|---|
| Rendah | 99 | 0 | 24 |
| Sedang | 99 (1 kelebihan) | 0 | 30 |
| Tinggi | 99 (1 kelebihan) | 3 | 30 |

Kolom terakhir adalah simulasi. Semua data ini ikut dipakai menala, jadi angkanya cenderung terlalu bagus. Penentunya percobaan Geri berikutnya.

## Tahap 5: Penyempurnaan
Baterai, burn-in, ukuran huruf Besar, dan pemakaian bezel. Dibagi 5A baterai, 5B burn-in, 5C huruf besar, 5D bezel. Berhenti setelah tiap bagian untuk diuji Geri.

Hasil 5A, 24 Desember 2026, SM-L300, kecerahan jam paling tinggi, Tasbih, diketuk otomatis tiap 5-7 detik:

| Keadaan | Arus rata-rata | Perkiraan per 10 menit | Pembacaan |
|---|---|---|---|
| Mode redup | 37 mA | 2,1% | 24 |
| Mode redup dengan Double pinch | 48 mA | 2,7% | 14 |
| Layar terang | 59 mA | 3,3% | 8 |

- Angkanya kasar: jam memperbarui arus sekitar 30 detik sekali, dan beban uji (ketukan otomatis, pembacaan, Wi-Fi) ikut terhitung. Selisih pinch belum pasti (galat 6 mA).
- Pembanding: level baterai turun dari 47% ke 35% selama sekitar 40 menit pengujian, atau 3% per 10 menit.
- Tidak ada bagian yang terbukti boros, jadi kode tidak diubah.

5B-5D dikerjakan sekaligus atas permintaan Geri, 24 Desember 2026. Semua hasil berikut dari uji otomatis di SM-L300. Geri belum mencobanya.
- 5B: posisi teks redup mengikuti waktu. Dari 8 posisi yang direkam, tidak ada piksel yang menyala di semuanya, dan teks terjauh berjarak 198 px dari pusat (tepi layar 216 px).
- 5C: diuji dengan ukuran Besar dan skala huruf jam 1,3. Yang diperbaiki: jarak nama dan target di Daftar, lebar tombol Simpan, ikon tombol situs di Tentang yang hilang, dan baris terakhir rincian Riwayat yang terpotong lengkung layar.
- Semua daftar diberi ruang bawah 21% tinggi layar (24% sejak 1.1.0), supaya tombol terakhir tidak terpotong lengkung layar saat mentok bawah.
- 5D: satu kejadian bezel mengubah angka paling banyak satu langkah, dan sisa putaran dibuang saat berbalik arah. Daftar, Riwayat, Pengaturan, dan Detail bergulir. Bezel tidak melakukan apa pun di penghitung.
- Belum teruji: putaran bezel dengan jari, terutama putaran cepat. Uji otomatis mengirim kejadian putaran lewat adb.
- Saat huruf jam diperbesar, ukuran huruf penghitung tetap. Hanya jarak antarbaris bacaan panjang yang bergeser beberapa piksel, tanpa ada yang terpotong. Layar Lanjutkan sesi dan Target tercapai juga muat (bahasa Indonesia).

# Versi 1.1.0 Beta

Berhenti setelah tiap tahap untuk dicoba Geri di jam.
- Cek jam: dukungan gestur Google dan tangkapan layar menu Pengaturan One UI. Selesai 25 Desember 2026: jam Geri (One UI 9 Watch, API 37) tidak mendukung gestur Google, jadi tetap memakai pendeteksi sendiri.
- Tahap A: kecerahan mode redup dan efek mengecil di semua daftar.
- Tahap B: geser ke atas membuka daftar, geser ke bawah menutupnya.
- Tahap C: gestur Google dengan pendeteksi sendiri sebagai cadangan. Menunggu hasil cek jam.
- Tahap D: teks empat bahasa, Cara pakai, README, dan APK rilis yang diuji di jam.
- Versi uji (debug) terpasang sebagai aplikasi terpisah bernama Dzikr Uji (`id.my.sageri.dzikrtally.uji`), supaya data versi rilis di jam tidak tersentuh.
- Hasil Tahap A, 25 Desember 2026: 94 unit test lolos. Daftar, Pengaturan, Riwayat, contoh redup, dan tata letak Arab diperiksa di emulator ponsel yang diatur 432 x 432. Belum dicoba di jam.
- Hasil Tahap B, 25 Desember 2026: 100 unit test lolos. Buka, tutup, batal, geseran dari -1 dan Reset, geseran dari mode redup, dan geser ke kanan diuji di jam dengan geseran tiruan lewat adb. Belum dicoba Geri dengan jari.
- Perbaikan Tahap B dari rekaman layar Geri, 25 Desember 2026: animasi pindah halaman tidak lagi terlihat di balik panel saat daftar ditarik turun, dan ketuk nama dzikir juga menaikkan daftar dari bawah.
- Hasil Tahap C, 25 Desember 2026: 104 unit test lolos. Di jam Geri, Double memakai pendeteksi sendiri, dan sensornya menyala hanya di penghitung dan mode redup. Jalur gestur Google belum diuji sama sekali: Geri memilih tidak mengunduh emulator Wear OS 7. Tulis "belum diuji" di keterangan rilis. Pinch belum dicoba Geri setelah perubahan ini.
- Hasil Tahap D, 25 Desember 2026: versi 1.1.0-beta (versionCode 2), 113 unit test lolos. Pengaturan dan Cara pakai diperiksa di jam dalam empat bahasa memakai salinan build rilis bernama Dzikr Uji. Pada huruf jam 1,3 kali, judul panjang kini mengecil sampai muat. APK rilis bertanda tangan Geri belum dibuat dan belum dicoba di jam.
- Tur interaktif, 25 Desember 2026: 116 unit test lolos. Tur dijalankan di jam dalam empat bahasa dengan sentuhan tiruan lewat adb, termasuk sebagai pengguna baru. Versi teks untuk pembaca layar belum diuji dengan TalkBack. Belum dicoba Geri dengan jari.
- APK rilis 1.1.0-beta, 26 Desember 2026: tanda tangannya sama dengan 1.0.0. Dipasang di atas 1.0.0 di jam Geri. Sesi, riwayat, dan pengaturan tetap ada, tanpa crash. Tur sudah disetujui Geri di Dzikr Uji.

# Versi 1.2.0 Beta

Berhenti setelah tiap tahap untuk dicoba Geri di jam.
- Tahap A: percobaan widget kecil dan kartu bulat sederhana di jam Geri dengan data asli. Yang dipastikan lebih dulu: keduanya muncul sebagai dua pilihan terpisah, karena menurut panduan Google, Galaxy Watch dengan Wear OS 7 mengutamakan widget. Lalu library widget (masih alpha), warna, huruf, dan ketukan yang membuka penghitung. Jika gagal, berhenti dan bicarakan pilihan lain.
- Tahap B: kartu bulat dengan grafik 7 hari, tampilan belum dzikir, serta pembaruan setelah menghitung dan saat ganti hari pukul 00.00. Logikanya terpisah dari UI dengan unit test.
- Tahap C: empat bahasa, tata letak Arab, angka besar, lima warna tema, gambar pratinjau di pemilih widget, dan pemeriksaan baterai.
- Tahap D: README, INSTALL.md, dan APK rilis yang diuji di jam.
- Widget kecil untuk Wear OS 7 ke atas. Kartu bulat untuk Wear OS 3 ke atas. Tampilan kartu di Wear OS 3 sampai 6 perlu jam atau emulator lain; jika tidak diuji, tulis "belum diuji".
- Tahap A mulai 26 Desember 2026 atas persetujuan Geri. Library: tiles 1.6.2 dan protolayout 1.4.2 (stabil), glance wear 1.0.0-alpha25 (alpha). 119 unit test lolos dan build rilis dengan R8 berhasil, tetapi APK rilisnya belum dipasang. Diperiksa di Galaxy Watch 7 Geri lewat adb memakai Dzikr Uji: kartu dan widget terpasang bersamaan di halaman terpisah, ketukan membuka penghitung, dan angka baru tampil dalam beberapa detik setelah keluar dari penghitung. Pembaruan baru dipicu saat aplikasi ditutup; ganti hari pukul 00.00 belum ditangani (Tahap B). Huruf di kartu dan widget memakai huruf sistem jam, bukan Figtree. Belum dicoba Geri.
- Hasil Tahap B, 26 Desember 2026: kartu memuat grafik 7 hari, 121 unit test lolos, dan build rilis dengan R8 berhasil. Diperiksa di jam Geri lewat adb: bagian terjauh 201 px dari pusat (tepi layar 216 px), jadi tidak ada yang terpotong. Ganti hari diuji dengan versi sementara yang "tengah malamnya" dipercepat. Kartu membawa isi hari ini dan besok, lalu jam menukarnya sendiri pada pergantian menit berikutnya tanpa menjalankan aplikasi. Widget kecil diperbarui lewat alarm yang tidak membangunkan jam, jadi bisa terlambat sampai sekitar 10 menit setelah pukul 00.00 atau setelah jam dipakai lagi. Pukul 00.00 yang sebenarnya, perubahan zona waktu, dan jam yang dinyalakan ulang belum diuji.
- Hasil Tahap C, 26 Desember 2026: kartu dan widget diperiksa di jam Geri lewat adb dengan isi percobaan, dalam empat bahasa, lima warna, angka 0 sampai 7 digit, dan huruf jam 1,3 kali. Bagian terjauh 202 px dari pusat (tepi layar 216 px). Yang diperbaiki: angka enam digit dan huruf jam besar memotong teks widget kecil, teks Arab menyentuh grafik, dan angka tujuh digit menimpa logo. 121 unit test dan lint lolos. Alarm ganti hari tidak membangunkan jam, dan saat diam aplikasi memakai sekitar 0,2% satu inti prosesor dalam pengukuran 25 detik. Pemakaian baterai sehari penuh, jam yang bahasa sistemnya Arab, ukuran jam lain, dan TalkBack belum diuji. Terjemahan belum diperiksa penutur asli.
- Tahap D, 26 Desember 2026: versi 1.2.0-beta (versionCode 3), README, INSTALL.md, dan dokumen lain diperbarui. Izin aplikasi tetap hanya getar. Salinan build rilis (3,9 MB) diuji di jam sebagai Dzikr Uji: angka kartu dan widget ikut berubah setelah menghitung. APK rilis bertanda tangan sama dengan 1.1.0, dan dipasang di atas 1.1.0 di jam Geri tanpa crash saat dibuka. Belum diperiksa: riwayat setelah pembaruan, kartu dan widget dari aplikasi asli, serta pergantian hari pukul 00.00 yang sebenarnya.
- Pergantian hari pukul 00.00 yang sebenarnya sudah diperiksa Geri di jam pada 27 Desember 2026, dan aman.

# Versi 1.2.1 Beta

Berhenti setelah tiap tahap untuk dicoba Geri di jam.
- Tahap A: logika pengingat, jadwal, dan notifikasi.
- Tahap B: layar izin setelah Cara pakai dan menu Pengingat di Pengaturan.
- Tahap C: empat bahasa, tata letak Arab, dan pemeriksaan setelah jam dinyalakan ulang.
- Tahap D: README (termasuk Privasi), INSTALL.md, dan APK rilis.
- Tahap A, 27 Desember 2026: 128 unit test, lint, dan R8 lolos. Diperiksa di jam Geri lewat adb memakai Dzikr Uji: isi ketiga keadaan benar, tombol Lanjutkan langsung masuk ke hitungan walau aplikasi sudah dimatikan sistem, dan tidak ada pengingat selama aplikasi terbuka. Alarm sungguhan untuk 09.25 berbunyi pukul 09.35, di batas akhir toleransi 10 menit. Kalimat pengingat dipindah dari judul ke isi karena judul terpotong. Popup dan getar belum terbukti: sistem menahannya selama jam tidak dipakai di tangan ("Device is off-body"). Selama menunya belum ada, pengingat dinyalakan di Dzikr Uji lewat `ReminderTestReceiver` dari adb. Alat itu tidak ikut versi rilis.
- Popup dan getar dibuktikan Geri di tangan pada 27 Desember 2026: popup tampil penuh dan getarannya pas.
- Tahap B, 27 Desember 2026: 130 unit test, lint, dan R8 lolos. Diperiksa di jam lewat adb: pertanyaan "Ingatkan dzikir?" tampil setelah "Lewati" dan untuk pengguna lama yang belum ditanya. Izin diberikan, ditolak, ditolak dua kali (membuka halaman notifikasi di pengaturan jam), dan dinyalakan dari sana semuanya sesuai. Alarm mengikuti saklar dan jam yang diubah. Menit berubah per 5. Geri melewati alurnya di Dzikr Uji dan memberi izin.
- Tahap C, 27 Desember 2026: 130 unit test, lint, dan R8 lolos. Pertanyaan, menu, pengubah jam, dan kedua isi notifikasi diperiksa di jam dalam bahasa Inggris, Melayu, dan Arab. Tidak ada teks yang terpotong, dan jam tetap dibaca dari kiri ke kanan di tata letak Arab. Teks pertanyaan bahasa Inggris dihaluskan. "Nanti saja" tidak memasang alarm, dan putaran bezel (disimulasikan lewat adb) mengubah jamnya. Setelah jam dinyalakan ulang, alarm terpasang lagi tanpa membuka aplikasi, sekitar 1,5 menit setelah menyala. Belum diperiksa: pergantian zona waktu, huruf jam yang diperbesar, dan versi rilis R8 di jam. Terjemahannya belum diperiksa penutur asli.
- Tahap D, 27 Desember 2026: versi 1.2.1-beta (kode 4). README, Privasi, INSTALL.md, SPESIFIKASI, TEKNIS, dan TEKS-EMPAT-BAHASA diperbarui. 130 unit test, lint, dan build rilis R8 lolos. APK rilis tidak meminta izin internet dan tidak memuat alat uji. APK bertanda tangan dipasang di jam Geri sebagai pembaruan dari 1.2.0: terbuka tanpa crash dan pertanyaan pengingat muncul. Dzikr Uji sudah dihapus. Geri memastikan hitungan dan riwayatnya tetap sesuai, lalu menyalakan pengingat. Alarm 12.30 terpasang di versi rilis, tetapi pengingat terjadwalnya belum terbukti di versi ini.

# Versi 1.3.0

Rancangan dan pembagian tahapnya ada di `RANCANGAN-1.3.0.md`. Berhenti setelah tiap tahap untuk dicoba Geri di jam.
- Tahap A, 27 Desember 2026, belum selesai: perhitungan, data 514 kota, aturan lokasi, dan alat uji "Uji Jadwal" di Dzikr Uji sudah ditulis. 143 unit test, lint, dan build rilis R8 lolos. Hasil perbandingan jadwal ada di rancangan. Alat uji dijalankan di jam Geri.
  - Layar penuh: izinnya langsung diberikan pada APK yang dipasang lewat adb. Alarm terlambat 68 ms, dan layarnya tampil 0,4 detik setelah waktunya. Percobaan itu terjadi saat layar masih menyala.
  - Layar penuh dari layar mati: belum bisa diandalkan. Ada dua penghalang, lihat bagian Pengingat di `TEKNIS.md`. Pembekuan oleh hemat daya teratasi setelah Geri mengeluarkan aplikasi dari Aplikasi nonaktif. Pemblokiran layar dari latar belakang belum teratasi: 6 percobaan gagal, dan satu yang berhasil hanya kebetulan. Empat di antaranya diuji saat jam terlepas, tetapi percobaan pukul 16.26 dengan jam di tangan juga diblokir. Jalan keluarnya ditemukan pukul 16.41: popup dulu, lalu layar penuh menyusul setelah layar dinyalakan, berhasil 3 dari 3. Rinciannya di `TEKNIS.md`. Disetujui Geri pada 27 Desember 2026.
  - Popup biasa dari layar mati, jam di tangan: berhasil sekali pada pukul 16.27. Bergetar 0,66 detik, 0,1 detik setelah waktunya. Layarnya tidak menyala sendiri, tetapi menyala 2 detik kemudian saat tangan bergerak, dan popupnya langsung tampil. Belum dinilai Geri.
  - Lokasi: 4 dari 5 percobaan Geri gagal. Dengan izin lokasi perkiraan, Android menahan pencarian baru selama 10 menit sejak lokasi terakhir. Penyedia gabungan (`fused`) juga tidak menjawab saat belum ada lokasi baru. Perbaikannya: lokasi di bawah 20 menit langsung dipakai, jaringan dan gabungan diminta bersamaan, dan batasnya naik dari 30 ke 60 detik karena pencarian lewat jaringan pernah baru dijawab setelah 28 detik.
  - Belum dibuktikan: pencarian dari awal di luar ruangan dan tanpa ponsel sejak perbaikan ini, serta pemakaian baterainya.
- Tahap B, 27 Desember 2026, menunggu dicoba Geri di Dzikr Uji: ikon Jadwal, izin lokasi, layar Jadwal, dan Pilih kota. 152 unit test, lint, dan build rilis R8 lolos.
  - Sudah diperiksa di jam lewat adb: lokasi yang sudah diketahui jam langsung dipakai, kota pilihan (termasuk zona WIT) bertahan setelah aplikasi dibuka ulang, izin yang ditolak, serta tampilan Arab dan Inggris. Setelah sekali ditolak, jam tidak menampilkan dialognya lagi, jadi aplikasi membuka halaman izinnya.
  - Belum diperiksa di jam: pencarian dari awal sampai 1 menit, lokasi gagal didapat, lokasi jam dimatikan, di luar Indonesia, zona waktu berubah, dan pemakaian baterai.
  - Pencarian otomatis yang gagal tidak diulang selama 12 jam. Pengguna tetap bisa mengetuk Perbarui lokasi.
  - Teks baru dalam empat bahasa ditulis Claude dan belum disetujui Geri.
- Tahap C, 27 Desember 2026, menunggu dicoba Geri di Dzikr Uji: pengingat waktu sholat dengan 5 getaran dan layar bercincin, menu Pengingat dengan dua saklar, petunjuk Aplikasi nonaktif, dan pemberitahuan zona waktu. 160 unit test, lint, dan build rilis R8 lolos.
  - Sudah diperiksa di jam lewat adb, dengan jam tidak di tangan. Dari layar mati, alarm tiba tepat waktu. Dengan layar menyala dan alat uji terbuka, layar bercincin tampil sekitar 1 detik setelah waktunya dan tertutup setelah 7,0 detik, dan notifikasinya tetap ada. Tombol centang menghapus notifikasi dan membatalkan getaran yang belum mulai. Menu dan petunjuk dalam bahasa Arab dan Inggris benar. Pergantian zona waktu ditirukan lewat alat uji.
  - Belum diperiksa: jam di tangan dari layar mati dengan jeda popup baru (0,25 detik, semula 0,5 detik, dicoba ulang sampai 4 kali), kelima getaran, Jangan Ganggu, setelah jam dinyalakan ulang, dan versi rilis di jam.
  - Jam yang dilepas semula tetap bergetar empat kali. Setelah Geri mengizinkan sensor lepas-jam dibaca sesaat, diuji ulang di jam yang terlepas: tidak ada getaran, dan sensornya menyala lalu mati dalam detik yang sama.
  - Alat uji: tombol "Pengingat sholat" di Uji Jadwal memunculkan pengingat yang sebenarnya 30 detik kemudian. `ReminderTestReceiver` bisa menirukan zona waktu berbeda dengan `--ei zona 60`.
- Percobaan Geri untuk Tahap C, 27 Desember 2026 pukul 19.16, jam di tangan: menurut log, empat getaran tambahan jalan 1,1 detik setelah popup, dan layar bercincin tampil 1,2 detik setelah popup tanpa diblokir. Geri belum menyampaikan penilaiannya.
- Tahap D, 27 Desember 2026, menunggu dicoba Geri di Dzikr Uji: pengingat dzikir setelah sholat, pilihan waktu, dan jeda. 168 unit test, lint, dan build rilis R8 lolos.
  - Sudah diperiksa di jam lewat adb: alarm terpasang untuk Dzuhur besok ditambah 20 menit, dan pindah ke 12.30 saat zona waktu ditirukan berubah. Isi notifikasi benar untuk belum dzikir hari ini dan belum dzikir setelah Maghrib, dan tidak muncul jika baru saja dzikir. Notifikasi sholat bertahan saat aplikasi dibuka, dan hilang saat pengingat dzikir datang. Tampilan Arab diperiksa.
  - Alarm sungguhan yang dipasang lewat alat uji pukul 19.27.28 tiba pukul 19.32.36, masih dalam toleransi 10 menit, dan menggantikan notifikasi Isya. Pengingat Isya 19.27 datang tepat waktu dan diam karena jam dilepas.
  - Belum diperiksa: setelah jam dinyalakan ulang, dan pengingat dari jadwal dzikir yang sebenarnya (pertama: Dzuhur 28 Desember 2026, 12.18 sampai 12.28).
  - `ReminderTestReceiver` mendapat pilihan `setelah`, `sejak`, dan `alarm`.
- Tahap E, 27 Desember 2026: versi 1.3.0-beta (kode 5). README, Privasi, INSTALL.md, TEKS-EMPAT-BAHASA, dan buku panduan 1.3.0 (22 halaman) diperbarui. GIF pengingat diganti dan GIF jadwal sholat ditambahkan. 168 unit test, lint, dan build rilis R8 lolos.
  - Kunci, isian, dan isi teks di aplikasi dicocokkan dengan `data/teks-antarmuka.json` untuk keempat bahasa. Terjemahan belum diperiksa penutur asli.
  - Gambar layar baru di panduan diambil dari emulator ponsel berukuran 432 x 432 memakai manifes sementara, dengan kota contoh Jakarta Pusat. Jam sedang tidak tersambung.
  - APK bertanda tangan Geri memakai sertifikat yang sama dengan 1.2.1, tanpa alat uji dan izin internet. Dipasang di jam sebagai pembaruan dari 1.2.1: terbuka tanpa crash, sesi tersimpan muncul, izin layar penuh langsung aktif, dan alarm dzikir 12.30 dipasang ulang. Riwayat, pengaturan, jadwal, dan pengingat sholat di versi rilis belum diperiksa Geri.
  - Belum dilakukan: pencocokan jadwal dengan sumber resmi Kemenag, dan tinjauan ustadz atau ahli falak.

# Versi 1.3.1

- 27 Desember 2026: versi 1.3.1-beta (kode 6). Kartu bergantian antara jumlah dzikir dan sholat berikutnya, dan ikon jadwal sholat baru. 173 unit test, lint, dan build rilis R8 lolos.
  - Dilihat di Galaxy Watch7 lewat Dzikr Uji dengan kota contoh Jakarta Selatan: animasi berganti tiap 5 detik, hitung mundur berjalan, dan keempat bahasa tampil benar. Dzikr Uji lalu dihapus.
  - Belum diuji: pergantian ke sholat berikutnya pada waktu sebenarnya dan pengaruh ke baterai.
  - APK bertanda tangan Geri dipasang di jam sebagai pembaruan dari 1.3.0. Animasinya berjalan di versi rilis, dan hitungan, grafik, serta izinnya tetap ada.
