# Live a Life: Yaleville Stories

Game simulasi kehidupan bergaya pixel-art yang berlatar di desa Yaleville. Pemain dapat menjelajahi lokasi, berinteraksi dengan warga, menyelesaikan quest, mengembangkan persahabatan, mengumpulkan dekorasi, dan mengikuti pergantian musim.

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

## Membuat paket Windows

Skrip pembuatan paket tersedia di `build-windows.bat` dan `build-windows.ps1`. Hasil build disimpan di folder `target/` atau folder keluaran yang ditentukan skrip. Hasil build tidak disimpan di Git karena dapat dibuat ulang dari source code.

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

## Catatan repository

Folder hasil build (`target/`), paket runtime Windows hasil pengujian (`gametest/`), serta file save lokal dikecualikan oleh `.gitignore`. Simpan file distribusi seperti `.zip` atau installer sebagai GitHub Release, bukan sebagai source code di repository.
