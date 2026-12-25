# Keputusan dan alasannya

Disepakati dengan Geri pada 24 Desember 2026.

| Keputusan | Alasan |
|---|---|
| Nama Dzikr Tally, ikon huruf dzal | Pilihan Geri dari tiga konsep. Ikon tidak memuat lafaz Allah. |
| Tanpa Now Bar | Layar sudah menyala selama sesi, dan Now Bar tidak bisa menerima hitungan. |
| Sesi berakhir lewat pertanyaan setelah 1 menit | Permintaan Geri. Juga mencegah layar menyala terus. |
| Tutup otomatis 30 detik jika tidak dijawab | Tanpa ini layar menunggu selamanya. |
| Target tercapai selalu bertanya | Permintaan Geri, bukan lanjut otomatis. |
| Pinch mati secara bawaan | Permintaan Geri. Risiko salah hitung. |
| Bacaan panjang tanpa arti di layar utama | Tidak muat di layar 40 mm tanpa huruf terlalu kecil. |
| Hari baru pukul 00.00, bukan Maghrib | Maghrib memerlukan lokasi dan jadwal shalat. |
| Tahlil memakai lafal pendek, target 100 | Disetujui Geri. Hadits 100 kali memakai lafal panjang, jadi ditandai target pilihan. |
| Tasbih Gabungan = Subhanallahi wa bihamdihi, subhanallahil 'azhim | Ditentukan Geri. |
| Pembuat ditulis Sageri Fikri Ramadhan | Disetujui Geri. |
| Geser ke atas menerangkan layar redup | Permintaan Geri setelah uji Tahap 2. Tekan lama tetap ada. |
| Semua bacaan meredup setelah 1,5 detik | Permintaan Geri. Bacaan singkat sejak uji Tahap 2, bacaan panjang sejak uji 3B. Sebelumnya 4 detik. |
| Waktu redup bisa diatur, satu pengaturan untuk semua bacaan | Permintaan Geri setelah uji 3B. Bawaannya tetap 1,5 detik. |
| Ganti dzikir tanpa getaran | Permintaan Geri setelah uji 3B. Nama dzikir baru tetap tampil sebentar. |
| Teks Arab, latin, dan arti bisa disembunyikan | Permintaan Geri setelah uji 3C. Angka dan tombol membesar, mode redup tidak berubah. |
| Pinch memakai pendeteksi sendiri, API resmi ditunda | Berlaku untuk 1.0.0 Beta. Diganti keputusan 1.1.0 di bawah. |
| Target akurasi pinch: Double 95/100, Single 90/100 | Disetujui Geri sebelum Tahap 4. Rinciannya di TAHAPAN.md. |
| Single pinch tetap disediakan dengan peringatan "Bisa salah hitung" | Pilihan Geri setelah melihat hasil 4B: Single belum memenuhi target. |
| Layar mati saat ditutup telapak tangan | Perilaku bawaan jam, dianggap normal oleh Geri. |

## Versi 1.1.0 Beta

Disepakati dengan Geri pada 25 Desember 2026.

| Keputusan | Alasan |
|---|---|
| Double pinch memakai API gestur Google jika jam mendukung, selain itu pendeteksi sendiri | Permintaan Geri. Keduanya tidak pernah aktif bersamaan. |
| Single pinch tetap memakai pendeteksi sendiri | API Google tidak mengenal single pinch. |
| Sensitivitas pinch hanya tampil saat pendeteksi sendiri yang dipakai | API Google tidak punya pengaturan sensitivitas. |
| Jika gestur dimatikan di pengaturan jam, Double kembali ke pendeteksi sendiri | Pinch sudah dinyalakan pengguna di aplikasi ini. |
| Kecerahan mode redup empat tingkat, bawaan tetap 10% | Permintaan Geri. Setelah dicoba di jam, tingkatnya menjadi 10%, 25%, 35%, dan 50%, karena 3% sampai 35% kurang terasa bedanya. |
| Geser ke atas di penghitung membuka daftar | Permintaan Geri. Saat redup, geseran pertama menerangkan layar dan geseran kedua membuka daftar. |
| Pil tipis di bawah penghitung sebagai penanda daftar bisa ditarik | Pilihan Geri dari tiga simulasi: abu-abu redup, 32 x 4 px. Sempat memakai 48 x 5 px yang lebih terang, lalu diganti supaya lebih lembut. Hanya penanda, bukan tombol. Tidak tampil di mode redup. |
| Tombol nama dzikir tetap ada | Untuk pengguna baru dan pembaca layar. |
| Daftar juga ditutup dengan geser ke bawah saat di posisi paling atas | Kebalikan dari cara membukanya. Geser ke kanan tetap ada. |
| Lebar baris daftar mengikuti One UI Watch (94%), tinggi 100 px dan jarak 15 px, tetapi pengecilan di tepi memakai gaya sendiri sehingga baris tidak terpotong | Pilihan Geri setelah membandingkan keduanya di jam. Komponen One UI Watch tidak dibuka untuk umum, jadi tampilannya ditiru. |
| Denyut lembut setiap pinch terhitung | Permintaan Geri, supaya pinch terasa terhitung tanpa melihat layar. Geri menyukai getaran selembut trackpad MacBook. Tingkatnya 5, 10, dan 15 ms, di menu sendiri bernama "Getaran saat pinch". |
| Cara pakai diganti tur interaktif di layar penghitung, masuk 1.1.0 | Permintaan Geri setelah mencoba simulasinya. Geseran dan mode redup lebih mudah dipahami dengan dicoba daripada dibaca. |
| Baris daftar tetap berbentuk pil, bukan garis pemisah | Pilihan Geri setelah melihat simulasi keduanya. Setiap baris adalah tombol, dan pil menunjukkan batas area ketuknya. |

## Status pemeriksaan isi
Teks dan target disetujui Geri sendiri, belum oleh ustadz. Terjemahan ditulis Claude dan belum diperiksa penutur asli. Sampaikan ini sebelum aplikasi dibagikan ke umum.
