# Kasir Koperasi Mahasiswa

Aplikasi desktop kasir koperasi mahasiswa (UAS Praktek Pemrograman Berorientasi Objek, SOB213).
Dibangun dengan **Java 17**, **Swing**, **SQL Server (JDBC)**, **Maven**, dan **OpenPDF**.

## Fitur

- Login petugas (password disimpan sebagai hash SHA-256).
- CRUD pelanggan (Umum / Anggota Koperasi) dengan pencarian dan validasi NIM unik.
- CRUD produk (Satuan / Timbang) dengan pencarian, validasi, dan pengelolaan stok.
- Transaksi penjualan: keranjang, diskon polimorfis per jenis pelanggan, pengurangan stok,
  pembatalan transaksi, serta bukti transaksi (HTML/PDF).
- Riwayat transaksi dengan filter status, rentang tanggal, dan kata kunci.
- Laporan rekap penjualan per pelanggan (HTML/PDF).
- Demo polimorfisme tanpa database (`--demo`).

## Kebutuhan

- JDK 17 atau lebih baru
- Maven 3.9+
- SQL Server (diuji pada SQL Server 2025) dengan TCP/IP aktif di port 1433

## Menyiapkan Database

Jalankan skrip T-SQL yang membuat database `kasir_koperasi`, login aplikasi `kasir_app`,
tabel, dan data contoh:

```bash
sqlcmd -S localhost -E -C -I -f 65001 -i database/kasir_koperasi.sql
```

Konfigurasi koneksi ada di `db.properties`. Aplikasi memakai login SQL Server (`kasir_app`),
bukan Windows Authentication, agar dapat terhubung lewat JDBC tanpa DLL tambahan.

## Menjalankan Aplikasi

```bash
mvn -q compile
mvn exec:java
```

Atau buat JAR lalu jalankan:

```bash
mvn -q package
java -jar target/kasir-koperasi-1.0.0.jar
```

Mode demo polimorfisme tanpa database:

```bash
java -jar target/kasir-koperasi-1.0.0.jar --demo
```

## Akun Contoh

| Username | Password   | Nama                   |
|----------|------------|------------------------|
| `admin`  | `admin123` | Administrator Koperasi |
| `kasir1` | `kasir123` | Kasir Satu             |

## Pengujian

```bash
mvn -q test
```

Unit test model tidak membutuhkan database.

## Struktur Proyek

```
database/kasir_koperasi.sql    Skrip database SQL Server + data contoh
db.properties                  Konfigurasi koneksi JDBC
src/main/java/kasir/
  Main.java                    Titik masuk aplikasi
  DemoPolimorfisme.java        Demo polimorfisme tanpa database
  model/                       Kelas domain (Pelanggan, Produk, Penjualan, dll.)
  dao/                         Akses database (JDBC)
  service/                     Aturan bisnis dan laporan
  util/                        Koneksi, format, validasi, hash, sesi
  view/                        Antarmuka Swing
src/test/java/kasir/model/     Unit test model
```
