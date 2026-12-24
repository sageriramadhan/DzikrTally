# Spesifikasi Dzikr Tally 1.0.0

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
- Nama atau panah membuka Daftar Dzikir. Area ketuknya kecil di prototipe, jadi perbesar bila memungkinkan.
- **Bacaan panjang** (`bacaan_panjang: true`): tampilkan Arab dan latin saja. Ketuk bacaan untuk menampilkan arti, lalu arti dan bacaan bergantian tiap 5 detik. Ketuk lagi untuk berhenti. Ketukan pada bacaan ini tidak menambah hitungan.
- Hitungan disimpan setiap kali berubah.

## 1d. Dzikir bebas
- Hanya nama, angka besar, -1, dan Reset. Tanpa bacaan, target, atau cincin.
- Tidak pernah memunculkan layar Target tercapai. Getar kelipatan tetap berlaku.
- Selalu di urutan pertama daftar.

## 2. Mode redup
- Aktif setelah hitungan terakhir: bawaan 1,5 detik, bisa diatur, berlaku untuk semua bacaan, atau 15 detik jika arti sedang bergantian.
- Hanya nama dzikir, latin, angka, dan "dari [target]", abu-abu redup di atas hitam, dengan kecerahan jendela diturunkan.
- Layar tetap menyala. Ketukan dan pinch tetap menghitung tanpa menerangkan layar.
- Geser ke atas, atau tekan lama sekitar 600 ms, untuk menerangkan layar. Keduanya tidak menambah hitungan.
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
- Memilih dzikir yang sedang aktif melanjutkan hitungan. Memilih yang lain mulai dari 0.

## 7. Sambutan (hanya saat pertama dibuka)
Pilih bahasa > Salam > Sekilas pandang > Cara pakai > Penghitung. Bingkai 33 butir terisi 11, 22, lalu 33.
- Bahasa yang disorot mengikuti bahasa jam. Jika belum didukung, Inggris.
- Cara pakai: ketuk untuk menghitung, ketuk nama untuk mengganti bacaan, geser ke atas saat layar redup. Baris keempat menyebut pinch ada di Pengaturan.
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
| Dzikir | Sensitivitas pinch: Rendah, Sedang, Tinggi (hanya tampil jika pinch nyala) | Sedang |
| Dzikir | Tingkat getaran: Mati, Lembut, Sedang, Kuat | Sedang |
| Dzikir | Getar pada hitungan: 11, 33, 99, 100, Custom (1-999) | 33 |
| Dzikir | Tanda ganti bacaan: Mati, Nyala (nama dzikir baru tampil sebentar, tanpa getaran) | Nyala |
| Dzikir | Waktu redup: 1,5, 2,5, 4, 6, 10 detik | 1,5 detik |
| Dzikir | Batas tanpa aktivitas: 30 detik, 1 menit | 1 menit |
| Tampilan | Warna | Hijau zamrud |
| Tampilan | Ukuran Arab, latin, arti: Kecil, Sedang, Besar, Sembunyikan, dengan pratinjau | Sedang |
| Bahasa | Lihat bagian Bahasa | Pilihan saat sambutan |
| Panduan | Membuka lagi Sekilas pandang dan Cara pakai | |
| Tentang aplikasi | Ikon, nama, versi, pembuat, tombol sageri.my.id | |

**Getar pada hitungan** berulang di setiap kelipatan (33, 66, 99) dan terpisah dari target. Saat keduanya jatuh bersamaan, pakai getar target saja.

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

## Bahasa
- Versi pertama: Indonesia, Inggris, Melayu, Arab. Delapan lainnya (Thai, Tagalog, Vietnam, Mandarin sederhana, Jepang, Korea, Spanyol, Portugis Brasil) menyusul setelah diperiksa, jadi jangan bisa dipilih dulu.
- Ejaan latin: Indonesia untuk bahasa Indonesia dan Melayu; ejaan internasional (misalnya "Subhan Allah") untuk bahasa lain.
- Bahasa Arab: tata letak kanan ke kiri, latin dan arti disembunyikan, termasuk pengaturan ukurannya. Teks Arab dibuat lebih besar. Angka tetap 0-9.
- Bahasa bisa diganti di Pengaturan tanpa membuka ulang aplikasi. Bahasa jam tidak ikut berubah.
- Sumber semua teks: `data/teks-antarmuka.json`. Unit test menjaga isi aplikasi tetap sama dengan berkas itu.

## Layar awal
Pertama kali: Dzikir bebas. Berikutnya: dzikir terakhir yang dipakai.
