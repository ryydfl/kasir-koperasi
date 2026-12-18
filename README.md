# Kasir Koperasi Mahasiswa

Aplikasi desktop kasir koperasi mahasiswa (UAS Praktek Pemrograman Berorientasi Objek, SOB213).
Dibangun dengan **Java 17**, **Swing**, **SQL Server (JDBC)**, **Maven**, dan **OpenPDF**.

> Status: Hari 1 — baru berisi model domain, utilitas format, dan demo polymorphism.
> README lengkap akan diperbarui pada Hari 5.

## Kebutuhan

- JDK 17 atau lebih baru
- Maven 3.9+

## Build

```bash
mvn -q compile
```

Menjalankan demo polymorphism tanpa database:

```bash
mvn -q compile exec:java
```

## Struktur Proyek

```
src/main/java/kasir/
  Main.java                    Titik masuk aplikasi
  DemoPolimorfisme.java        Demo polimorfisme tanpa database
  model/                       Kelas domain (Pelanggan, Produk, Penjualan, dll.)
  util/                        Format angka/tanggal
```
