# Sistem Manajemen Rumah Sakit Rawat Inap — B3

Proyek Java CLI untuk UAS PBO kelompok Aquilae Quinque (25SI2). Implementasi memakai Java 17, tanpa package dan tanpa database eksternal. Data disimpan in-memory dan akan kembali ke data seed ketika program dimulai ulang.

## Checklist 20 fitur UTS dan UAS

Seluruh fitur pada daftar kebutuhan telah disediakan dalam aplikasi CLI:

| No. | Fitur yang diminta | Implementasi |
|---:|---|---|
| 1 | Registrasi kamar VIP/1/2/3/ICU dan tarif per malam | Menu 2 — Registrasi Kamar |
| 2 | Cek ketersediaan kamar sebelum admisi | `findAvailableRoom()` dipanggil sebelum pasien di-admit |
| 3 | `RoomNotAvailableException` saat kamar penuh | Exception khusus pada proses admisi dan transfer |
| 4 | Admisi/check-in pasien dan assign dokter | Menu 3 — Admisi Pasien |
| 5 | Assign perawat per shift ke kamar | Menu 4 — Pagi/Siang/Malam |
| 6 | Input kondisi harian/tanda vital/catatan | Menu 5 — DailyRecord |
| 7 | Input tindakan medis dan biaya | Menu 6 |
| 8 | Input obat/infus harian dan biaya | Menu 7 |
| 9 | Hitung biaya harian kamar + tindakan + obat | `calculateDailyCost()` |
| 10 | Rekap harian per pasien melalui CLI | Menu 8 |
| 11 | Discharge pasien dan generate tagihan final | Menu 11 |
| 12 | Cetak tagihan per kategori, subtotal kategori, dan total | Menu 13 / hasil Menu 11 |
| 13 | Klaim asuransi: tanggungan dan sisa pembayaran | Menu 12 |
| 14 | Iterator untuk DailyRecord per pasien | Menu 16 dan `DailyRecordIterator` |
| 15 | Permintaan dan pencatatan hasil laboratorium | Menu 9 |
| 16 | Transfer pasien antar kamar | Menu 10 |
| 17 | Laporan occupancy kamar harian | Menu 14, dilengkapi tanggal laporan dan ringkasan per kelas |
| 18 | Laporan pendapatan per kategori | Menu 15 |
| 19 | Facade untuk billing komprehensif | `HospitalBillingFacade` |
| 20 | Notifikasi kamar kosong (Observer) | `RoomNotificationService` dan Menu 17 |

Fitur pendukung: dashboard, data master dokter/perawat, dan riwayat pasien. Aplikasi langsung membuka menu utama tanpa meminta username atau password; seluruh menu dapat diakses dalam mode demo.

## Persyaratan
- JDK 17 atau lebih baru.
- Maven 3.8+ (untuk menjalankan unit test).

## Menjalankan aplikasi
Dari folder proyek:

```bash
javac -d out src/*.java
java -cp out Main
```

## Mode penggunaan\n\nAplikasi dibuka langsung ke menu utama tanpa login. Seluruh menu tersedia untuk demonstrasi UAS. Karena autentikasi dan pembatasan role dinonaktifkan pada antarmuka CLI, gunakan mode ini hanya untuk simulasi akademik, bukan operasional nyata.\n\n## Menjalankan unit test

```bash
mvn test
```

Terdapat 19 unit test JUnit 5 pada `tests/HospitalManagementTest.java`, termasuk pengujian subtotal tagihan, tanggal laporan occupancy, dan pendapatan per kategori.

## Struktur folder

```text
UAS_B3_Manajemen_Rumah_Sakit/
├── src/
│   ├── Main.java
│   ├── App.java
│   ├── Models.java
│   ├── Database.java
│   └── Exceptions.java
├── tests/
│   └── HospitalManagementTest.java
├── docs/
│   └── ERD.sql
├── pom.xml
├── README.md
└── .gitignore
```

## Design patterns
1. **Facade** — `HospitalBillingFacade` menyederhanakan pembuatan tagihan final dari kamar, tindakan, obat/infus, dan laboratorium.
2. **Iterator** — `DailyRecordIterator` menyediakan penelusuran catatan harian pasien secara berurutan.
3. **Observer** — `RoomNotificationService` mengirim pemberitahuan ketika kamar menjadi kosong.

## Bukti penerapan SOLID
- **S — Single Responsibility:** `HospitalService` menangani alur bisnis dan `HospitalBillingFacade` menangani komposisi tagihan. Antarmuka CLI dibuat tanpa login agar demonstrasi dapat langsung dimulai.
- **O — Open/Closed:** kelas abstrak `Room` memungkinkan penambahan tipe kamar baru melalui subclass tanpa mengubah logika pemakaian kamar.
- **L — Liskov Substitution:** `VIPRoom`, `Class1Room`, `Class2Room`, `Class3Room`, dan `ICURoom` dapat digunakan sebagai `Room`.
- **D — Dependency Inversion:** `HospitalService` menerima abstraksi `BillingGenerator`, bukan bergantung langsung pada implementasi billing tertentu.

## Catatan batasan
Aplikasi ini merupakan simulasi pembelajaran. Data tidak persisten, login dinonaktifkan pada antarmuka demo, dan biaya laboratorium disimulasikan tetap Rp100.000 per permintaan. Jangan gunakan untuk operasional rumah sakit nyata.


## Perbaikan notifikasi kamar kosong (versi website)

Bagian Notifikasi Kamar Kosong sekarang menampilkan seluruh kamar yang sedang tersedia sejak dashboard dibuka, bukan hanya menampilkan log setelah pasien discharge atau transfer. Log Observer dari proses discharge/transfer tetap ditampilkan sebagai riwayat notifikasi. Dashboard memperbarui data secara otomatis setiap 15 detik.
