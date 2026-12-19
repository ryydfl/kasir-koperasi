package kasir.util;

import kasir.model.AnggotaKoperasi;
import kasir.model.Pelanggan;
import kasir.model.PelangganUmum;
import kasir.model.Produk;
import kasir.model.ProdukSatuan;
import kasir.model.ProdukTimbang;

/** Membuat objek subclass yang tepat dari nilai kolom jenis di database. */
public final class ModelFactory {

    private ModelFactory() {
    }

    public static Pelanggan pelanggan(int id, String nama, String noHp, String jenis, String nim, String prodi) {
        if ("ANGGOTA".equals(jenis)) {
            return new AnggotaKoperasi(id, nama, noHp, nim, prodi);
        }
        return new PelangganUmum(id, nama, noHp);
    }

    public static Produk produk(int id, String kode, String nama, String jenis, long harga, double stok) {
        if ("TIMBANG".equals(jenis)) {
            return new ProdukTimbang(id, kode, nama, harga, stok);
        }
        return new ProdukSatuan(id, kode, nama, harga, stok);
    }
}
