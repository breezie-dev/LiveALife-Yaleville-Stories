<h1>🌿 Live a Life: Yaleville Stories</h1>
  <p><strong>A little life, a thousand stories in Yaleville.</strong></p>

  <p>
    Sebuah game simulasi kehidupan bergaya <em>pixel-art</em> tentang menjelajahi desa,
    bertemu orang-orang baru, menjalani keseharian, dan menciptakan ceritamu sendiri.
  </p>
  
## ✨ Selamat datang di Yaleville!
Yaleville adalah desa kecil yang menyimpan banyak cerita. Kamu bebas menentukan bagaimana menghabiskan hari: berjalan-jalan, mengunjungi tempat favorit, mengobrol dengan warga, membantu mereka menyelesaikan sesuatu, atau sekadar menikmati suasana desa.

Tidak harus terburu-buru. Jalani hari demi hari dan temukan pengalamanmu sendiri di Yaleville.

### 🍃 Tentang Game
| 🌼 Aktivitas | 🧺 Cerita di Yaleville |
|---|---|
| **Jelajahi desa** | Kunjungi alun-alun, taman, balai desa, rumah warga, pusat kebugaran, warung, butik, dan perpustakaan. |
| **Kenali penduduk** | Temui warga, ajak mereka berbincang, bangun hubungan, dan ikuti cerita mereka. |
| **Selesaikan quest** | Terima tugas dari warga atau papan quest, selesaikan tujuan, lalu kumpulkan koin dan hadiah. |
| **Jalani keseharian** | Atur kegiatan dan energi karakter sepanjang hari. |
| **Kumpulkan barang** | Berbelanja pakaian, furnitur, dan berbagai item selama petualanganmu. |
| **Buka jurnal** | Pantau quest, prestasi, koleksi, profil, dan peta melalui menu permainan. |
| **Nikmati perubahan suasana** | Saksikan waktu dan musim menghadirkan suasana berbeda di Yaleville. |

## Teknologi

- Java 17 atau lebih baru
- Maven
- JavaFX 21
- JUnit 5 untuk pengujian

## Menjalankan dari _Source Code_

Pastikan Java dan Maven sudah terpasang, lalu jalankan perintah berikut dari folder proyek:

```bash
mvn clean test
mvn javafx:run
```

Di Windows, tersedia juga `run-dev.bat`. Di Linux/macOS, gunakan `./run-dev.sh`.

## 💻 Cara Memasang dan Menjalankan Game
### Windows — versi siap dimainkan
Untuk bermain, unduh paket game Windows dari bagian Releases pada halaman GitHub proyek ini. Pilih file `LiveALifeYalevilleStories_Windows_Final.zip` atau installer `LiveALifeYalevilleStories_Setup.exe` apabila tersedia.

Jika mengunduh file ZIP:
1. Unduh file ZIP dari bagian Releases.
2. Klik kanan file ZIP, lalu pilih Extract All atau Ekstrak Semua.
3. Tunggu sampai seluruh isi ZIP selesai diekstrak ke sebuah folder.
4. Buka folder hasil ekstraksi.
5. Klik dua kali LiveALifeYalevilleStories.exe untuk menjalankan game.

Jika mengunduh installer:
1. Jalankan `LiveALifeYalevilleStories_Setup.exe`.
2. Ikuti petunjuk instalasi yang muncul.
3. Setelah selesai, buka game melalui shortcut yang dibuat installer atau dari folder instalasinya.

Paket Windows sudah menyertakan runtime Java dan JavaFX yang dibutuhkan. Jadi, kamu tidak perlu memasang Java secara terpisah untuk memainkan paket tersebut. Game juga dapat dimainkan secara offline setelah paket selesai diunduh.
> **Catatan:** Unduh paket siap dimainkan dari bagian Releases. Menu **Code → Download ZIP** hanya mengunduh _source code_ proyek, bukan paket game Windows yang bisa langsung dijalankan.

Jika Windows menampilkan peringatan SmartScreen, pastikan file berasal dari halaman Releases proyek yang benar. Aplikasi belum menggunakan sertifikat penandatanganan penerbit, sehingga Windows mungkin belum mengenali penerbitnya.

## Struktur proyek

- `src/main/java/` — source code aplikasi dan game
- `src/test/java/` — pengujian otomatis
- `docs/` — dokumentasi dan screenshot
- `packaging/windows/` — berkas pendukung paket Windows
- `scripts/` — skrip build
- `pom.xml` — konfigurasi Maven dan dependensi

## 💾 Penyimpanan dan Bantuan
Progres permainan tersimpan secara otomatis. File penyimpanan Windows berada di:
```bash
%APPDATA%\LiveALifeYalevilleStories\save.properties
```
Untuk mencadangkan progres, salin folder `LiveALifeYalevilleStories` dari lokasi tersebut ke tempat penyimpanan lain. Menghapus folder aplikasi tidak otomatis menghapus file simpanan.

### 🛠️ Mengatasi masalah tampilan
Apabila layar terlihat aneh, berkedip, atau menjadi hitam:
1. Tutup game.
2. Buka folder hasil ekstraksi.
3. Jalankan `Mode Aman (grafis software).bat`.
Mode ini menggunakan pemrosesan grafis melalui CPU sehingga tidak bergantung pada driver kartu grafis.

### Terima kasih sudah berkunjung ke Yaleville! 🌷
  Semoga kamu menemukan banyak cerita kecil yang menyenangkan di sini.

<sub>Made with care for everyone who wants to enjoy a little life in Yaleville.</sub>

<br>

  [Download Game](https://github.com/breezie-dev/LiveALife-Yaleville-Stories/releases/tag/v3.1.0)
  ·
  [Lihat Source Code](https://github.com/breezie-dev/LiveALife-Yaleville-Stories)
  ·
  [Laporkan Masalah](https://github.com/breezie-dev/LiveALife-Yaleville-Stories/issues)

</div>
