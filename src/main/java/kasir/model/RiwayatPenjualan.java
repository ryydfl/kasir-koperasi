package kasir.model;

import java.time.LocalDateTime;

/** Ringkasan satu baris riwayat transaksi (untuk tabel daftar transaksi). */
public record RiwayatPenjualan(
        String nomor,
        LocalDateTime tanggal,
        String pelanggan,
        String petugas,
        long total,
        double diskonPersen,
        StatusPenjualan status) {

    public long diskon() {
        return Math.round(total * diskonPersen / 100.0);
    }

    public long totalBayar() {
        return total - diskon();
    }
}
