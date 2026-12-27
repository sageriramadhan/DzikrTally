# Spesifikasi Dzikr Tally 1.3.1

Ukuran di prototipe memakai kanvas 432 x 432 px. Ubah ke dp sesuai kepadatan layar jam, dan uji di jam sungguhan.

## Warna
| Peran | Nilai |
|---|---|
| Latar | #000000 |
| Zamrud utama (tombol, progres) | #1FC98B |
| Teks di atas zamrud | #00251A |
| Permukaan tombol | #0D3325 |
| Teks Arab dan aksen | #5FE0B0 |
| Teks utama / sekunder | #F1F7F4 / #A9BDB4 |
| Mode redup | #7C7C7C di atas hitam |
| Latar ikon | #0B7A55 |

Pilihan warna lain: Biru #6CB4FF, Ungu #B79CFF, Emas #F2C14E, Putih #F1F7F4.

## 1. Penghitung
- Ketuk di mana saja untuk +1. Tombol **-1** (minimal 0) dan **Reset** (tekan lama sekitar 700 ms).
- Isi: nama dzikir dengan panah kecil, Arab, latin, arti, angka, "dari [target]", dan cincin progres.
- Nama atau panah membuka Daftar Dzikir. Daftar naik dari bawah, sama seperti saat digeser. Area ketuknya kecil di prototipe, jadi perbesar bila memungkinkan.
- **Bacaan panjang** (`bacaan_panjang: true`): tampilkan Arab dan latin saja. Ketuk bacaan untuk menampilkan arti, lalu arti dan bacaan bergantian tiap 5 detik. Ketuk lagi untuk berhenti. Ketukan pada bacaan ini tidak menambah hitungan.
- Geser ke atas mulai dari bagian bawah layar membuka Daftar Dzikir. Panel mengikuti jari. Dilepas sebelum seperempat layar tanpa sentakan, panel turun lagi. Geseran tidak mengubah hitungan, juga jika dimulai dari -1 atau Reset.
- Pil abu-abu redup 32 x 4 px di antara tombol dan cincin menandai bahwa daftar bisa ditarik. Ketukan di atasnya tetap menambah hitungan.
- Hitungan disimpan setiap kali berubah.

## 1d. Dzikir bebas
- Hanya nama, angka besar, -1, dan Reset. Tanpa bacaan, target, atau cincin.
- Tidak pernah memunculkan layar Target tercapai. Getar kelipatan tetap berlaku.
- Selalu di urutan pertama daftar.

## 2. Mode redup
- Aktif setelah hitungan terakhir: bawaan 1,5 detik, bisa diatur, berlaku untuk semua bacaan, atau 15 detik jika arti sedang bergantian.
- Hanya nama dzikir, latin, angka, dan "dari [target]", abu-abu redup di atas hitam, dengan kecerahan jendela diturunkan sesuai pengaturan **Kecerahan redup**.
- Layar tetap menyala. Ketukan dan pinch tetap menghitung tanpa menerangkan layar.
- Geser ke atas, atau tekan lama sekitar 600 ms, untuk menerangkan layar. Keduanya tidak menambah hitungan. Setelah terang, geseran ke atas berikutnya membuka daftar.
- Posisi teks bergeser beberapa piksel tiap 20 detik, bergiliran di 8 posisi, untuk mencegah burn-in. Posisinya mengikuti waktu, jadi tidak mengulang dari awal setiap kali layar meredup.

## 3. Target tercapai
- Muncul saat hitungan tepat sama dengan target. Getar panjang, layar terang.
- Pilihan: **Lanjut [dzikir berikutnya]** (mulai dari 0), **Ulangi** (dari 0), **Teruskan** (hitungan berlanjut melewati target tanpa ditanya lagi).
- Setelah Hasbalah, berikutnya kembali ke Istigfar. Dzikir bebas tidak ikut urutan.
- Pinch diabaikan di layar ini.

## 4. Tidak ada aktivitas
- Berlaku hanya setelah sesi dimulai (hitungan pertama), termasuk saat layar Target tercapai tidak dijawab.
- Setelah batas waktu (30 detik atau 1 menit, bawaan 1 menit): getar 3 kali, layar terang, tampilkan "Masih ingin berdzikir?" dengan hitungan terakhir.
- **Ya** atau pinch: kembali ke hitungan terakhir. Pinch ini tidak menambah hitungan.
- **Tidak**, atau 30 detik tanpa jawaban: simpan lalu tutup aplikasi.
- Saat dibuka lagi di tengah sesi: tawarkan **Lanjutkan** atau **Mulai baru**.
- Di luar sesi, layar mengikuti batas waktu bawaan jam.

## 5. Detail dzikir
- Dibuka dengan menahan salah satu bacaan di daftar (bukan Dzikir bebas).
- Isi: nama, Arab, latin, arti, target dengan tombol - dan + (1 sampai 999, dukung putaran bezel), dan **Mulai**.
- Tulis **Target pilihan** jika `target_berdasar_hadits` bernilai false. Prototipe masih menulis "Target" untuk semuanya.

## 6. Daftar dzikir
- Dua ikon di atas: Riwayat dan Pengaturan. Lalu Dzikir bebas dan 10 dzikir beserta targetnya. Dukung putaran bezel.
- Lebar baris di semua daftar 94% layar, seperti One UI Watch. Tingginya 100 px dan jaraknya 15 px di layar 432 px. Baris mengecil mengikuti lengkung layar saat mendekati tepi atas atau bawah. Efek ini mati jika animasi jam dikurangi di pengaturan jam.
- Ditutup dengan geser ke kanan, atau geser ke bawah saat daftar di posisi paling atas.
- Memilih dzikir yang sedang aktif melanjutkan hitungan. Memilih yang lain mulai dari 0.

## 7. Sambutan (hanya saat pertama dibuka)
Pilih bahasa > Salam > Sekilas pandang > Tur > Pertanyaan pengingat > Penghitung. Bingkai 33 butir terisi 11, 22, lalu 33.
- Bahasa yang disorot mengikuti bahasa jam. Jika belum didukung, Inggris.
- Tur: empat langkah di layar penghitung, masing-masing dengan satu bagian yang disorot dan satu kalimat. Tur maju setelah gerakannya dilakukan: ketuk untuk menghitung, ketuk setelah membaca -1 dan Reset, geser ke atas saat redup, lalu geser ke atas untuk membuka daftar. Penutupnya menyebut pinch ada di Pengaturan.
- Hitungan selama tur hanya latihan, tidak masuk ke sesi atau riwayat. "Lewati" selalu tampil. Tur bisa diulang dari Pengaturan > Panduan. Pengguna versi lama tidak dipaksa mengikutinya.
- Jika pembaca layar menyala, tur diganti layar teks Cara pakai: ketuk untuk menghitung, geser ke atas untuk mengganti bacaan, dan saat redup geser ke atas agar terang. Ketuk nama dzikir tetap membuka daftar. Baris keempat menyebut pinch ada di Pengaturan.
- Pertanyaan "Ingatkan dzikir?" tampil sekali, juga setelah "Lewati" dan untuk pengguna yang memperbarui dari versi tanpa pengingat. Rinciannya di bagian 11.
- Sambutan dianggap selesai setelah tombol terakhir ditekan. Pertanyaan lanjut sesi muncul sesudahnya.

## 8. Riwayat
- Total per hari, lalu rincian per dzikir. Ada tampilan untuk riwayat kosong.
- Hari berganti pukul 00.00 waktu jam. Tiap hitungan dicatat pada tanggal saat hitungan dilakukan.
- Data lebih dari 14 hari dihapus otomatis.
- **-1 mengurangi riwayat, Reset tidak.** -1 mengurangi hari ini, atau hari sebelumnya jika hari ini masih 0 untuk dzikir itu.
- 14 hari dihitung termasuk hari ini.

## 9. Pengaturan
| Kelompok | Isi | Bawaan |
|---|---|---|
| Dzikir | Pinch: Mati, Single (dengan peringatan "Bisa salah hitung"), Double | Mati |
| Dzikir | Sensitivitas pinch: Rendah, Sedang, Tinggi (hanya tampil jika memakai pendeteksi sendiri; Double memakai gestur Google jika jam mendukung dan gestur itu menyala) | Sedang |
| Dzikir | Getaran saat pinch: Mati, Lembut, Sedang, Kuat (hanya tampil jika pinch nyala) | Sedang |
| Dzikir | Kuat getar hitungan: Mati, Lembut, Sedang, Kuat | Sedang |
| Dzikir | Getar pada hitungan: 11, 33, 99, 100, Custom (1-999) | 33 |
| Dzikir | Tanda ganti bacaan: Mati, Nyala (nama dzikir baru tampil sebentar, tanpa getaran) | Nyala |
| Dzikir | Waktu redup: 1,5, 2,5, 4, 6, 10 detik | 1,5 detik |
| Dzikir | Batas tanpa aktivitas: 30 detik, 1 menit | 1 menit |
| Tampilan | Warna | Hijau zamrud |
| Tampilan | Kecerahan redup: Sangat redup (10%), Redup (25%), Sedang (35%), Terang (50%). Memilih salah satunya menampilkan contoh selama 2 detik | Sangat redup |
| Tampilan | Ukuran Arab, latin, arti: Kecil, Sedang, Besar, Sembunyikan, dengan pratinjau | Sedang |
| Pengingat | Sholat dan Dzikir, masing-masing dengan saklar. Setelah nyala, ketuk namanya untuk memilih waktu | Mati. Sholat: kelima waktu. Dzikir: 20 menit setelah Dzuhur, Ashar, dan Maghrib, atau 12.30 dan 18.30 tanpa lokasi |
| Bahasa | Lihat bagian Bahasa | Pilihan saat sambutan |
| Panduan | Membuka lagi Sekilas pandang dan Cara pakai | |
| Tentang aplikasi | Ikon, nama, versi, pembuat, tombol sageri.my.id | |

**Getar pada hitungan** berulang di setiap kelipatan (33, 66, 99) dan terpisah dari target. Saat keduanya jatuh bersamaan, pakai getar target saja.

**Getar pinch:** denyut lembut setiap pinch terhitung: Lembut 5 ms, Sedang 10 ms, Kuat 15 ms. Diatur di "Getaran saat pinch", terpisah dari Kuat getar hitungan. Ketukan layar tidak bergetar. Getar kelipatan atau target menggantikannya.

Tanda ganti bacaan: nama dzikir baru tampil selama 1 detik, tanpa getaran. Ketukan selama itu tetap dihitung.

Ukuran Besar mengecilkan angka supaya bacaan tidak menyentuh tombol. Bacaan panjang yang tetap tidak muat dikecilkan bertahap, paling kecil sampai ukuran Sedang. Mode redup tidak mengikuti ukuran ini.

**Sembunyikan** menghilangkan teks itu dari layar penghitung dan pratinjau. Makin banyak yang disembunyikan, makin besar angka dan tombolnya:

| Teks disembunyikan | Tombol -1 dan Reset (kanvas 432) | Huruf angka paling besar |
|---|---|---|
| 0 | 80 | 96, atau 76 untuk bacaan panjang |
| 1 | 88 | 122 |
| 2 | 96 | 144 |
| 3 | 104 | 168 |

- Sisa ruang dibagi rata. Tombol naik sedikit supaya tidak menyentuh cincin. Dzikir bebas memakai ukuran tombol yang sama.
- Bacaan terpanjang boleh mengecil sampai 85% dari Sedang supaya angkanya tetap lebih besar dari semula.
- Bacaan panjang: arti tetap bergantian dengan Arab atau latin. Jika hanya arti yang tampil, arti menetap. Jika arti disembunyikan, ketukan di bacaan ikut menghitung.
- Bahasa Arab: menyembunyikan teks Arab sama dengan menyembunyikan ketiganya.
- Mode redup tidak berubah, termasuk latinnya. Detail dzikir tetap menampilkan bacaan lengkap.

Tombol situs membuka https://sageri.my.id di ponsel, karena jam umumnya tidak punya browser. Hasilnya tertulis di bawah tombol: "Dibuka di ponsel" atau "Ponsel tidak terhubung".

## 10. Kartu dan widget
Keduanya menampilkan gabungan semua dzikir hari ini, sama dengan "Hari ini" di Riwayat: -1 mengurangi, Reset tidak. Bukan tempat menghitung. Ketukan membuka penghitung. Bahasa dan warna mengikuti aplikasi.
- Kartu (tile), satu layar penuh, latar hitam: logo di tepi kiri; "Hari ini", angka, dan "Jumlah Dzikir Anda" di tepi kanan; grafik 7 hari terakhir di bawah. Hari ini memakai warna utama, hari lain abu-abu, dan hari kosong berupa garis pendek.
- Sejak 1.3.1, bagian atas kartu bergantian tiap 5 detik dengan geser samping: jumlah dzikir, lalu sholat berikutnya (logo Kubah dan menara, nama sholat, jam, dan sisa waktu). Grafik tidak bergerak. Di bahasa Arab arah gesernya dicerminkan. Tanpa lokasi atau kota, atau jika zona waktunya berubah, kartu tidak beranimasi
- Widget kecil (Wear OS 7 ke atas), latar warna tema: logo di kiri, "Hari ini" dan angka di sebelahnya.
- Belum ada dzikir hari ini: logo diganti wajah Sayu, dan angka diganti "Anda belum dzikir hari ini". Di grafik, hari ini berupa lingkaran putus-putus.
- "Jumlah Dzikir Anda" dan pesan kosong berwarna putih.
- Angka panjang mengecil sendiri. Ukuran huruf tidak mengikuti pengaturan huruf jam, karena ruangnya tetap.
- Bahasa Arab dicerminkan: logo di kanan, dan hari ini di ujung kiri grafik.
- Isi diperbarui saat penghitung ditutup dan saat hari berganti.

## 11. Pengingat
- Waktunya (sejak 1.3.0): setelah Dzuhur, Ashar, dan Maghrib, 20 menit sejak waktunya masuk. Subuh dan Isya bisa ditambahkan, dan jedanya bisa 10, 20, atau 30 menit. Mematikan waktu terakhir mematikan pengingatnya.
- Selama lokasi atau kota belum ada, atau zona waktu berubah, dipakai dua jam tetap (12.30 dan 18.30, bisa diubah). Layarnya menampilkan kedua jam itu dan baris "Setelah waktu sholat" yang membuka Jadwal.
- Setelah sholat, syaratnya diperiksa sejak waktu sholat itu masuk: muncul jika belum ada hitungan sejak itu ("Anda belum dzikir setelah Dzuhur"), atau sesi hari itu belum tuntas. Dengan jam tetap, syaratnya per hari seperti di bawah.
- Pengingat dzikir menggantikan notifikasi waktu sholat yang belum ditutup, dan tidak muncul lagi setelah waktu sholat berikutnya masuk.
- Pada jam pengingat, satu notifikasi muncul jika hari itu belum ada dzikir ("Anda belum dzikir hari ini", tombol Mulai dzikir), atau sesi hari itu belum tuntas ("Lanjutkan Istigfar, 5 dari 100", tombol Lanjutkan yang langsung membuka hitungannya).
- Tidak ada notifikasi jika sudah dzikir tanpa sisa sesi, atau aplikasi sedang terbuka. Sesi hari sebelumnya dan Dzikir bebas tidak diingatkan untuk dilanjutkan.
- Notifikasi hilang saat aplikasi dibuka atau hari berganti. Pengingat baru menggantikan yang lama.
- Jam mengikuti waktu di jam pengguna, ditulis 24 jam. Pemisahnya titik di bahasa Indonesia dan titik dua di bahasa lain. Boleh terlambat sampai 10 menit.
- Pengubah jam: ketuk angka jam atau menit, lalu tombol − dan + atau bezel. Menit berubah per 5 dan tidak mengubah jamnya.
- Izin notifikasi ditolak: pengingat mati. Jika sistem tidak menampilkan dialognya lagi, saklar membuka halaman notifikasi di pengaturan jam, dan menunya menulis "Izin notifikasi mati".

## Bahasa
- Versi pertama: Indonesia, Inggris, Melayu, Arab. Delapan lainnya (Thai, Tagalog, Vietnam, Mandarin sederhana, Jepang, Korea, Spanyol, Portugis Brasil) menyusul setelah diperiksa, jadi jangan bisa dipilih dulu.
- Ejaan latin: Indonesia untuk bahasa Indonesia dan Melayu; ejaan internasional (misalnya "Subhan Allah") untuk bahasa lain.
- Bahasa Arab: tata letak kanan ke kiri, latin dan arti disembunyikan, termasuk pengaturan ukurannya. Teks Arab dibuat lebih besar. Angka tetap 0-9.
- Bahasa bisa diganti di Pengaturan tanpa membuka ulang aplikasi. Bahasa jam tidak ikut berubah.
- Sumber semua teks: `data/teks-antarmuka.json`. Unit test menjaga isi aplikasi tetap sama dengan berkas itu.

## Layar awal
Pertama kali: Dzikir bebas. Berikutnya: dzikir terakhir yang dipakai.

## Jadwal sholat (versi 1.3.0, Tahap B)
Rancangan lengkapnya di `RANCANGAN-1.3.0.md`.
- Dibuka dari ikon di antara Riwayat dan Pengaturan pada daftar dzikir.
- Tanpa lokasi atau kota, tampil penjelasan dengan tombol Gunakan lokasi dan Pilih kota.
- Isi: kota dan zonanya, sholat berikutnya, jamnya, sisa waktunya, lalu enam waktu hari ini. Sholat berikutnya diberi warna aksen. Setelah Isya tertulis "Subuh besok".
- Waktu ditampilkan di zona kotanya.
- Perbarui lokasi mencari paling lama 1 menit, dan layar tetap menyala selama itu. Keterangannya menulis waktu lokasi terakhir atau alasan gagalnya.
- Pilih kota: provinsi, lalu kota atau kabupaten. Kota itu dipakai sampai Perbarui lokasi berhasil.

## Pengingat waktu sholat (versi 1.3.0, Tahap C)
- Dinyalakan di Pengaturan > Pengingat > Sholat. Tanpa lokasi atau kota, barisnya menulis "Atur lokasi dulu" dan membuka Jadwal.
- Kelima waktu aktif saat dinyalakan, dan bisa dimatikan satu per satu. Mematikan yang terakhir mematikan pengingatnya. Terbit tidak diingatkan.
- Di jam Samsung, petunjuk Aplikasi nonaktif tampil saat pengingat dinyalakan, dan bisa dibuka lagi dari "Pengingat terlambat?".
- Saat waktunya tiba: popup berisi nama sholat, jam, dan kota, dengan 5 getaran. Begitu layar menyala, layar bercincin menyusul. Lewat dari 9 detik, hanya popup, dan ketukan membuka layar yang sama.
- Tombol centang menutup layar, menghentikan getaran, dan menghapus notifikasi. Jika 7 detik habis, layar tertutup dan notifikasinya tetap ada sampai waktu berikutnya. Notifikasi Subuh hilang saat Terbit.
- Alarm yang terlambat lebih dari 10 menit tidak ditampilkan.
- Layar bercincin dan getaran tambahan tidak dijalankan saat Jangan Ganggu menyala, jam diisi daya, terkunci, atau dilepas. Popupnya mengikuti aturan jam.
- Zona waktu berubah: pengingat berhenti dan satu pemberitahuan muncul. Ketukannya membuka Jadwal. Kota yang dipilih sendiri tidak terpengaruh.
- Pengingat dzikir yang hilang saat aplikasi dibuka tidak ikut menghapus notifikasi waktu sholat.
