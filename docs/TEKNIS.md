# Catatan teknis

Fakta di bawah dicek 24 Desember 2026. Periksa lagi dokumentasi resmi sebelum dipakai.

## Perangkat
- Galaxy Watch 7 40 mm: Exynos W1000, RAM 2 GB, 432 x 432 px, 300 mAh.
- One UI 9 Watch (Wear OS 7) mulai dirilis global 21 Desember 2026, jadi jam bisa memakai Wear OS 6 atau 7. **Versi di jam Geri belum diketahui, tanyakan.**
- Tombol Home tidak bisa diblokir. Simpan hitungan setiap perubahan.

## Pinch
- Samsung tidak membuka gestur pinch bawaannya untuk aplikasi lain, menurut README Anis.
- API resmi `Modifier.oneHandedGesture` memerlukan Wear OS 7 (API 37). Dokumentasi menyebut Pixel Watch 3 ke atas; dukungan Galaxy Watch **belum terbukti**. Pada perangkat tanpa dukungan, API ini tidak melakukan apa-apa.
- Jalur utama: detektor sendiri dari akselerometer dan giroskop. Titik awal untuk double pinch: dua hentakan berjarak 100-500 ms saat pergelangan tidak berputar. Kalibrasi di jam Geri.
- Buat alat rekam sensor sederhana di build debug untuk mengumpulkan contoh pinch dan gerakan biasa.
- Jangan sampai satu pinch terhitung dua kali jika kedua jalur aktif bersamaan.
- API sistem tidak mengirim gestur saat layar mati atau ambient. Mode redup harus tetap berada di mode interaktif.
- Getaran jam dapat mengganggu akselerometer. Abaikan sensor sesaat setelah bergetar.

## Layar
- Jaga layar menyala hanya selama sesi, dan turunkan kecerahan jendela di mode redup.
- Ukur pemakaian baterai di jam. Belum ada angka.

## Tautan
- Gestur: https://developer.android.com/training/wearables/compose/one-handed-gestures
- Memulai Wear OS: https://developer.android.com/training/wearables/get-started/creating
