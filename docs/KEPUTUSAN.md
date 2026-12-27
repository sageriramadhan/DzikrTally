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

## Versi 1.2.0 Beta

Disepakati dengan Geri pada 26 Desember 2026 lewat simulasi di komputer.

| Keputusan | Alasan |
|---|---|
| Widget kecil dan kartu (tile) bulat satu layar penuh, bukan tempat menghitung | Pinch, mode redup, dan pertanyaan target hanya berjalan di penghitung. |
| Angkanya gabungan semua dzikir pada hari berjalan | Permintaan Geri. Dalam sehari dzikirnya bisa lebih dari satu. Sama dengan "Hari ini" di Riwayat: -1 mengurangi, Reset tidak. |
| Jika hari itu belum ada dzikir, tampil wajah sedih dan "Anda belum dzikir hari ini" | Permintaan Geri. Semula "Kamu", lalu disamakan menjadi "Anda" seperti seluruh aplikasi. Mengikuti bahasa aplikasi, dan boleh disingkat jika tidak muat. |
| "Jumlah Dzikir Anda" dan "Anda belum dzikir hari ini" berwarna putih | Permintaan Geri supaya kontras. |
| Wajah "Sayu" yang digambar sendiri dengan warna tema, bukan emotikon | Pilihan Geri dari enam wajah. Bentuk emotikon berbeda di tiap merek jam. |
| Widget ukuran besar diganti kartu bulat satu layar penuh | Permintaan Geri: bentuknya bulat dan tidak berbagi layar dengan widget lain. Widget resmi tidak bisa begitu, sedangkan kartu bisa. |
| Kartu memuat total hari ini dan grafik 7 hari terakhir, termasuk hari ini | Permintaan Geri supaya ruangnya terpakai. |
| Latar kartu hitam, logo mengikuti warna tema aplikasi | Pilihan Geri setelah mencoba simulasi interaktif. |
| Susunan kartu: logo (atau wajah Sayu) di tepi kiri, "Hari ini", angka, dan "Jumlah Dzikir Anda" di tepi kanan, grafik di bawahnya | Permintaan Geri supaya tidak terkesan kosong. Di bahasa Arab dicerminkan. |
| Tidak ada bagian kartu yang terpotong lengkung jam | Permintaan Geri. Di simulasi, bagian terjauh 207 px dari pusat (tepi layar 216 px). |
| Huruf dzal di logo widget tepat di tengah, ukurannya sama dengan ikon aplikasi | Permintaan Geri. Sempat dicoba lebih besar (78% lingkaran), ternyata terlalu besar. Memakai bentuk asli dari ikon aplikasi, bukan huruf dari font. Ikon aplikasi tidak diubah. |

## Versi 1.2.1 Beta

Disepakati dengan Geri pada 27 Desember 2026 lewat simulasi di komputer.

| Keputusan | Alasan |
|---|---|
| Pengingat pada jam tertentu jika hari itu belum ada dzikir, atau sesi hari ini belum tuntas | Permintaan Geri. Jika sudah dzikir dan tidak ada sisa sesi, tidak ada notifikasi. |
| Jam bawaan 12.30 dan 18.30, mengikuti waktu di jam pengguna, dan bisa diubah | Jam dari Geri. Tidak dikunci ke WIB supaya tidak bergeser di zona waktu lain. |
| Sesi dari hari sebelumnya tidak diingatkan | Keputusan Geri. Aplikasi hanya menyimpan satu sesi, jadi yang diperiksa dzikir yang sedang aktif dan riwayatnya hari ini. |
| Dzikir bebas tidak diingatkan untuk dilanjutkan | Tidak punya target. |
| Izin diminta setelah Cara pakai. Jika ditolak, bisa dinyalakan di Pengaturan | Keputusan Geri. |
| Pengguna 1.2.0 yang memperbarui ditanya sekali | Mereka tidak melewati Cara pakai lagi. |
| Alarm boleh terlambat, tanpa izin alarm tepat waktu | Pengingat dzikir tidak perlu tepat sampai menit. |

Ini notifikasi biasa. Keputusan tanpa Now Bar dan Ongoing Activity tetap berlaku.

## Versi 1.3.0

Disepakati dengan Geri pada 27 Desember 2026. Perinciannya di `RANCANGAN-1.3.0.md`.

| Keputusan | Alasan |
|---|---|
| Jadwal sholat dihitung di jam, tanpa API | Permintaan Geri. Aplikasi tetap tanpa internet. |
| Lokasi otomatis dari jam, hanya izin lokasi perkiraan, dan dicari paling sering sekali dalam 12 jam saat layar Jadwal terbuka | Geri memilih lokasi otomatis yang hemat baterai. Kota juga bisa dipilih sendiri. |
| Pengingat sholat satu layar penuh dengan tombol centang dan cincin yang habis searah jarum jam dalam 7 detik | Permintaan Geri, seperti aplikasi Salaam. Mati sebagai bawaan. |
| Pengingat sholat bergetar 5 kali, dan layar bercincin menyusul popup begitu layar dinyalakan | Geri ingin seperti Salaam. Jam memblokir layar penuh yang dibuka langsung saat layar mati, jadi popup terlihat sekejap lebih dulu. |
| Sensor lepas-jam dibaca sesaat pada tiap waktu sholat, supaya pengingat diam saat jam dilepas | Diizinkan Geri sebagai pengecualian aturan sensor. Tanpa itu, jam yang tergeletak tetap bergetar 4 kali. |
| Pengingat Sholat dan Dzikir di satu menu Pengingat | Permintaan Geri supaya menunya tidak bertambah. |
| Pengingat dzikir bawaan setelah Dzuhur, Ashar, dan Maghrib, berjarak 20 menit | Waktunya dari Geri. Jaraknya usulan Claude yang disetujui. Tanpa lokasi tetap 12.30 dan 18.30. |
| Syarat pengingat dzikir setelah sholat diperiksa per sholat, dan jedanya bisa 10, 20, atau 30 menit | Usulan Claude di rancangan yang disetujui Geri. Dzikir pagi tidak membuat pengingat setelah Ashar diam. |

Ini bukan Ongoing Activity atau Now Bar. Keputusan itu tetap berlaku.

## Versi 1.3.1

Disepakati dengan Geri pada 27 Desember 2026.

| Keputusan | Alasan |
|---|---|
| Kartu bergantian antara jumlah dzikir dan sholat berikutnya, dengan geser samping tiap 5 detik | Permintaan Geri, dipilih dari tiga animasi di simulasi. |
| Ikon jadwal sholat diganti Kubah dan menara, di kartu dan di tombol daftar dzikir | Pilihan Geri dari enam ikon. |

## Status pemeriksaan isi
Teks dan target disetujui Geri sendiri, belum oleh ustadz. Terjemahan ditulis Claude dan belum diperiksa penutur asli. Sampaikan ini sebelum aplikasi dibagikan ke umum.
