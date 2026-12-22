package kasir.model;

/** Satu baris laporan rekap penjualan per pelanggan (L2). */
public record RekapPelanggan(
        String pelanggan,
        String jenis,
        int jumlahTransaksi,
        int jumlahItem,
        long totalBelanja,
        long totalDiskon) {

    public long totalBayar() {
        return totalBelanja - totalDiskon;
    }
}
