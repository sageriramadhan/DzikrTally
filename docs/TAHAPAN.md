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
- Semua daftar diberi ruang bawah 21% tinggi layar, supaya tombol terakhir tidak terpotong lengkung layar saat mentok bawah.
- 5D: satu kejadian bezel mengubah angka paling banyak satu langkah, dan sisa putaran dibuang saat berbalik arah. Daftar, Riwayat, Pengaturan, dan Detail bergulir. Bezel tidak melakukan apa pun di penghitung.
- Belum teruji: putaran bezel dengan jari, terutama putaran cepat. Uji otomatis mengirim kejadian putaran lewat adb.
- Saat huruf jam diperbesar, ukuran huruf penghitung tetap. Hanya jarak antarbaris bacaan panjang yang bergeser beberapa piksel, tanpa ada yang terpotong. Layar Lanjutkan sesi dan Target tercapai juga muat (bahasa Indonesia).
