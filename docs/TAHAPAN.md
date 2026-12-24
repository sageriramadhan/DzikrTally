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

## Tahap 5: Penyempurnaan
Baterai, burn-in, ukuran huruf Besar, dan pemakaian bezel.
