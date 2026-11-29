# Live a Life: Yaleville Stories

Selamat datang di **Yaleville!** Live a Life: Yaleville Stories adalah game simulasi kehidupan bergaya pixel-art. Jelajahi desa, kenali warganya, jalani keseharian, dan bangun ceritamu sendiri melalui berbagai aktivitas dan quest.

### Tentang Game
Di Yaleville, kamu bebas menjelajahi berbagai tempat dan menentukan kegiatan yang ingin dilakukan. Temui penduduk desa, berbincang dengan mereka, bantu menyelesaikan keperluan warga, dan temukan cerita yang terbuka seiring perjalananmu.
Beberapa hal yang bisa kamu lakukan di dalam game:
- **Menjelajahi Yaleville** — kunjungi alun-alun, taman, balai desa, rumah, pusat kebugaran, toko, butik, dan perpustakaan.
- **Berkenalan dengan warga** — ajak penduduk desa berbincang, bangun hubungan, dan ikuti cerita mereka.
- **Mengerjakan quest** — terima tugas dari warga atau papan quest, selesaikan tujuan, lalu dapatkan koin dan hadiah.
- **Menjalani aktivitas harian** — atur kegiatan dan energi karakter sepanjang hari.
- **Berbelanja dan mengoleksi barang** — temukan pakaian, furnitur, serta berbagai item yang bisa diperoleh selama bermain.
- **Membuka jurnal permainan** — pantau quest, prestasi, koleksi, profil, dan peta melalui menu yang tersedia.
- **Menikmati perubahan suasana desa** — waktu dan musim memengaruhi tampilan dunia Yaleville.

## Teknologi

- Java 17 atau lebih baru
- Maven
- JavaFX 21
- JUnit 5 untuk pengujian

## Menjalankan dari source code

Pastikan Java dan Maven sudah terpasang, lalu jalankan perintah berikut dari folder proyek:

```bash
mvn clean test
mvn javafx:run
```

Di Windows, tersedia juga `run-dev.bat`. Di Linux/macOS, gunakan `./run-dev.sh`.

## Cara Memasang dan Menjalankan Game
### Windows — versi siap dimainkan
Untuk bermain, unduh paket game Windows dari bagian Releases pada halaman GitHub proyek ini. Pilih file LiveALifeYalevilleStories_Windows_Final.zip atau installer LiveALifeYalevilleStories_Setup.exe apabila tersedia.

Jika mengunduh file ZIP:
1. Unduh file ZIP dari bagian Releases.
2. Klik kanan file ZIP, lalu pilih Extract All atau Ekstrak Semua.
3. Tunggu sampai seluruh isi ZIP selesai diekstrak ke sebuah folder.
4. Buka folder hasil ekstraksi.
5. Klik dua kali LiveALifeYalevilleStories.exe untuk menjalankan game.
Jika mengunduh installer:
1. Jalankan LiveALifeYalevilleStories_Setup.exe.
2. Ikuti petunjuk instalasi yang muncul.
3. Setelah selesai, buka game melalui shortcut yang dibuat installer atau dari folder instalasinya.
Paket Windows sudah menyertakan runtime Java dan JavaFX yang dibutuhkan. Jadi, kamu tidak perlu memasang Java secara terpisah untuk memainkan paket tersebut. Game juga dapat dimainkan secara offline setelah paket selesai diunduh.
> **Catatan:** Unduh paket siap dimainkan dari bagian Releases. Menu **Code → Download ZIP** hanya mengunduh source code proyek, bukan paket game Windows yang bisa langsung dijalankan.

Jika Windows menampilkan peringatan SmartScreen, pastikan file berasal dari halaman Releases proyek yang benar. Aplikasi belum menggunakan sertifikat penandatanganan penerbit, sehingga Windows mungkin belum mengenali penerbitnya.

## Kalender permainan

Setiap musim berlangsung selama tujuh hari. Urutan siklus kalender bawaan game adalah:

| Hari | Musim |
|---|---|
| 1–7 | Semi |
| 8–14 | Panas |
| 15–21 | Gugur |
| 22–28 | Dingin |

Setelah Hari ke-28, siklus kembali ke musim semi. Dengan demikian, **Hari ke-22 termasuk musim dingin**.

## Struktur proyek

- `src/main/java/` — source code aplikasi dan game
- `src/test/java/` — pengujian otomatis
- `docs/` — dokumentasi dan screenshot
- `packaging/windows/` — berkas pendukung paket Windows
- `scripts/` — skrip build
- `pom.xml` — konfigurasi Maven dan dependensi

## Penyimpanan dan Bantuan
Progres permainan tersimpan secara otomatis. File penyimpanan Windows berada di:
```bash
%APPDATA%\LiveALifeYalevilleStories\save.properties
```
Untuk mencadangkan progres, salin folder `LiveALifeYalevilleStories` dari lokasi tersebut ke tempat penyimpanan lain. Menghapus folder aplikasi tidak otomatis menghapus file simpanan.

Jika tampilan game terlihat aneh atau layar menjadi hitam, tutup game lalu jalankan **Mode Aman (grafis software).bat** dari folder game. Mode ini menggunakan pemrosesan grafis melalui CPU.
