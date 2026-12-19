-- =====================================================================
-- Script SQL Server - Kasir Koperasi Mahasiswa (UAS PBO, varian digit 4/5)
-- 5 tabel: petugas, pelanggan, produk, penjualan, detail_penjualan
-- Jalankan:  sqlcmd -S localhost -E -C -f 65001 -i database/kasir_koperasi.sql
-- =====================================================================

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

IF DB_ID(N'kasir_koperasi') IS NOT NULL
BEGIN
    ALTER DATABASE kasir_koperasi SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE kasir_koperasi;
END
GO

CREATE DATABASE kasir_koperasi;
GO

-- Login aplikasi (server-level, hanya dibuat bila belum ada)
IF SUSER_ID(N'kasir_app') IS NOT NULL
    DROP LOGIN kasir_app;
GO
CREATE LOGIN kasir_app WITH PASSWORD = N'KasirApp2026!', CHECK_POLICY = OFF;
GO

USE kasir_koperasi;
GO

CREATE USER kasir_app FOR LOGIN kasir_app;
ALTER ROLE db_owner ADD MEMBER kasir_app;
GO

-- ---------------------------------------------------------------------
-- DDL
-- ---------------------------------------------------------------------
CREATE TABLE petugas (
    id        INT IDENTITY(1,1) PRIMARY KEY,
    username  NVARCHAR(30)  NOT NULL UNIQUE,
    password  CHAR(64)      NOT NULL,            -- SHA-256 (hex)
    nama      NVARCHAR(80)  NOT NULL
);
GO

CREATE TABLE pelanggan (
    id     INT IDENTITY(1,1) PRIMARY KEY,
    nama   NVARCHAR(80) NOT NULL,
    no_hp  NVARCHAR(20) NOT NULL DEFAULT N'',
    jenis  NVARCHAR(10) NOT NULL CHECK (jenis IN (N'UMUM', N'ANGGOTA')),  -- UMUM / AnggotaKoperasi
    nim    NVARCHAR(20) NULL,                     -- hanya untuk ANGGOTA
    prodi  NVARCHAR(60) NULL
);
GO

-- UNIQUE hanya untuk NIM yang terisi (beberapa pelanggan umum ber-NIM NULL)
CREATE UNIQUE INDEX uq_pelanggan_nim ON pelanggan(nim) WHERE nim IS NOT NULL;
GO

CREATE TABLE produk (
    id     INT IDENTITY(1,1) PRIMARY KEY,
    kode   NVARCHAR(20)  NOT NULL UNIQUE,
    nama   NVARCHAR(80)  NOT NULL,
    jenis  NVARCHAR(10)  NOT NULL CHECK (jenis IN (N'SATUAN', N'TIMBANG')),  -- SATUAN: per pcs, TIMBANG: per kg
    harga  BIGINT        NOT NULL CHECK (harga > 0),
    stok   DECIMAL(10,2) NOT NULL CHECK (stok >= 0)
);
GO

CREATE TABLE penjualan (
    id             INT IDENTITY(1,1) PRIMARY KEY,
    nomor          NVARCHAR(20)  NOT NULL UNIQUE,   -- TRXyyyyMMddNNNN
    tanggal        DATETIME2     NOT NULL,
    pelanggan_id   INT           NOT NULL,
    petugas_id     INT           NOT NULL,
    diskon_persen  DECIMAL(5,2)  NOT NULL DEFAULT 0,
    status         NVARCHAR(10)  NOT NULL DEFAULT N'SELESAI'
                   CHECK (status IN (N'SELESAI', N'BATAL')),
    CONSTRAINT fk_penjualan_pelanggan FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(id),
    CONSTRAINT fk_penjualan_petugas   FOREIGN KEY (petugas_id)   REFERENCES petugas(id)
);
GO

CREATE TABLE detail_penjualan (
    id            INT IDENTITY(1,1) PRIMARY KEY,
    penjualan_id  INT           NOT NULL,
    produk_id     INT           NOT NULL,
    jumlah        DECIMAL(10,2) NOT NULL CHECK (jumlah > 0),
    harga_satuan  BIGINT        NOT NULL,
    subtotal      BIGINT        NOT NULL,
    CONSTRAINT fk_detail_penjualan FOREIGN KEY (penjualan_id) REFERENCES penjualan(id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_produk    FOREIGN KEY (produk_id)    REFERENCES produk(id)
);
GO

-- ---------------------------------------------------------------------
-- Data contoh
-- Login: admin / admin123   dan   kasir1 / kasir123
-- ---------------------------------------------------------------------
INSERT INTO petugas (username, password, nama) VALUES
 ('admin',  '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrator Koperasi'),
 ('kasir1', 'f02b7c1e519e4fa436147f7e1399974f9510aa9c8e0cb8be29151eb540f9d214', 'Kasir Satu');

INSERT INTO pelanggan (nama, no_hp, jenis, nim, prodi) VALUES
 ('Pelanggan Umum',   '',             'UMUM',    NULL,           NULL),
 ('Dirova',           '081234567890', 'ANGGOTA', '202351001',    'Sistem Informasi'),
 ('Andi Pratama',     '081300001111', 'ANGGOTA', '202351002',    'Sistem Informasi'),
 ('Siti Nurhaliza',   '081300002222', 'ANGGOTA', '202352010',    'Teknik Informatika'),
 ('Budi Santoso',     '081300003333', 'ANGGOTA', '202353021',    'Teknik Elektro'),
 ('Bu Sari (Kantin)', '081300004444', 'UMUM',    NULL,           NULL);

INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES
 ('P001', 'Indomie Goreng',     'SATUAN',  3500, 96),
 ('P002', 'Air Mineral 600 ml', 'SATUAN',  4000, 78),
 ('P003', 'Buku Tulis 38 Lbr',  'SATUAN',  5000, 47),
 ('P004', 'Pulpen Standard',    'SATUAN',  3000, 55),
 ('P005', 'Beras Premium',      'TIMBANG', 14000, 38.50),
 ('P006', 'Gula Pasir',         'TIMBANG', 17000, 29.25),
 ('P007', 'Telur Ayam',         'TIMBANG', 28000, 17.75),
 ('P008', 'Roti Tawar',         'SATUAN', 15000, 24);

-- 3 transaksi contoh (stok produk di atas sudah memperhitungkan penjualan ini)
INSERT INTO penjualan (nomor, tanggal, pelanggan_id, petugas_id, diskon_persen, status) VALUES
 ('TRX202612010001', '2026-12-01T09:15:00', 2, 1, 10, 'SELESAI'),
 ('TRX202612020001', '2026-12-02T11:30:00', 1, 2,  0, 'SELESAI'),
 ('TRX202612030001', '2026-12-03T14:05:00', 3, 2, 10, 'SELESAI');

INSERT INTO detail_penjualan (penjualan_id, produk_id, jumlah, harga_satuan, subtotal) VALUES
 (1, 1, 4.00,  3500, 14000),
 (1, 5, 1.50, 14000, 21000),
 (2, 2, 2.00,  4000,  8000),
 (2, 3, 3.00,  5000, 15000),
 (2, 6, 0.75, 17000, 12800),   -- timbang dibulatkan ke Rp100 terdekat
 (3, 7, 2.25, 28000, 63000),
 (3, 8, 1.00, 15000, 15000),
 (3, 4, 5.00,  3000, 15000);
GO
