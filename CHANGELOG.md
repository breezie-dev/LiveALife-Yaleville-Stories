# Changelog

## 3.1.0 — Perbaikan quest Balai Desa dan lemari pakaian baru

**Perbaikan bug**
- Quest **Kenalan di Balai Desa** tidak lagi macet di 1/2. Penyebabnya: quest hanya mendengar kejadian `TALK` yang dikirim sekali per warga per hari, jadi penampil yang sudah disapa sebelum quest diterima (atau di hari yang sama) tidak pernah terhitung. Sekarang ada kejadian `MEET` untuk setiap percakapan.
- Simpanan lama yang sudah tersangkut otomatis diperbaiki saat dimuat: penampil yang pernah diajak bicara langsung dihitung, sehingga hadiah bisa diklaim ke Naya.
- Naya kini menyebut siapa yang belum disapa saat ditanya tentang quest.
- Tiga test lama yang gagal di 3.0.2 diperbaiki (urutan pintu di `MapNavigationTest` tertukar, test Village Explorer belum memasukkan Balai Desa).
- Avatar Arka tidak lagi memakai jas abu-abu di atas pakaian hadiah.

**Lemari pakaian**
- Empat pakaian dari aset pemain (`pakaian.jpeg`): Gaun Hati Limau, Kaos Panggung Hijau, Jersey Basket Oranye, Tank Top Merah Muda. Gambar dipotong mengikuti grid piksel aslinya dan disimpan sebagai sprite di `WardrobeArt`.
- Aset buatan sendiri dengan gaya yang sama: Topi Pet Biru, Kupluk Rajut, Topi Bucket Krem, Celana Jeans, Celana Kain Krem, Celana Jogger Abu, Rok Lipit Ungu, Celana Pendek Basket, Sepatu Kets Biru, Sepatu Bot Kulit.
- Slot lemari baru **Bawahan** dan **Sepatu** (total 6 slot). Semua pakaian tampil di sprite pemain dari 4 arah.
- Hadiah: Bu Rahma → Gaun, Naya → Kemeja Panitia + Kaos Hijau, Kakek Anto (Jalan Sehat) → Tank Top, Healthy Lifestyle → Jersey + Celana Pendek, Village Explorer → Topi Bucket. Barang lain dijual di Butik Warung.
- Pemain lama otomatis menerima pakaian dari quest yang sudah pernah diselesaikan.
- Etalase "Pakaian baru" setelah klaim hadiah, dengan pilihan **Pakai sekarang** atau **Simpan di lemari**.
- Profil menampilkan kartu pakaian yang sedang dipakai; tab Koleksi "Kosmetik" menjadi "Lemari"; Butik diurutkan per kategori dan diberi petunjuk gulir.

## 3.0.2 — Warga baru, quest Balai Desa, dan pembatas panggung

- Balai Desa kini diisi tiga warga baru dengan sprite orisinal: Naya (koordinator acara), Seno (operator suara), dan Maya (penari pembuka). Interior Balai Desa tidak lagi memakai NPC lama.
- Ditambahkan quest EPIC satu kali **Kenalan di Balai Desa** dari Naya. Pemain perlu menyapa Seno dan Maya setelah menerima quest.
- Hadiah quest adalah **Kemeja Panitia Festival**, pakaian kasual teal dengan lis sederhana dan celana gelap. Pakaian bisa dipakai dari menu Koleksi dan tampil pada sprite pemain.
- Panggung diberi pagar pembatas pixel-art dan collider solid yang mencakup tirai serta lantai panggung. Pemain tidak bisa berjalan menembus atau berdiri di dalam panggung; area penonton tetap terbuka untuk interaksi hiburan.
- Village Explorer kini juga menghitung Balai Desa sebagai lokasi yang harus dikunjungi.
- Ditambahkan regression test untuk warga baru, alur quest dan unlock pakaian, serta area collision panggung.

## 3.0.1 — Perbaikan navigasi dan Balai Desa

- Balai Desa di bagian atas Alun-alun sekarang menjadi lokasi interior yang dapat dimasuki, dengan panggung kecil dan warga yang hadir di dalamnya.
- Pemain dapat menikmati pertunjukan warga untuk memulihkan **+5 energi sekali setiap hari dalam game**.
- Collision bangunan dipisahkan menjadi dinding sisi dan ambang pintu; area pintu tidak lagi tertutup collider dinding.
- Celah pagar di depan Rumah Kamu dibuka agar pintu rumah dapat dicapai.
- Sofa di Perpustakaan, bangku Gym, dan rak tengah Warung dipindahkan dari jalur pintu interior.
- Collision memakai toleransi sub-piksel kecil agar pemain tidak tersangkut pada batas objek karena presisi floating-point.
- Ditambahkan `MapNavigationTest` untuk menguji dinding, pintu, jalur gerak aktual, lokasi Balai Desa, dan koridor keluar interior.

Gameplay utama, quest, karakter, progres, penyimpanan, dan gaya pixel-art yang sudah ada tetap dipertahankan.
