package kasir;

import java.util.ArrayList;
import java.util.List;

import kasir.model.AnggotaKoperasi;
import kasir.model.Pelanggan;
import kasir.model.PelangganUmum;
import kasir.model.Penjualan;
import kasir.model.Produk;
import kasir.model.ProdukSatuan;
import kasir.model.ProdukTimbang;
import kasir.util.Format;

/** Demo konsol polymorphism (target Hari 1): java -jar kasir-koperasi.jar --demo */
final class DemoPolimorfisme {

    private DemoPolimorfisme() {
    }

    static void jalankan() {
        // upcasting: semua disimpan sebagai Produk / Pelanggan
        List<Produk> produk = new ArrayList<>();
        produk.add(new ProdukSatuan(1, "P001", "Indomie Goreng", 3500, 100));
        produk.add(new ProdukTimbang(2, "P005", "Beras Premium", 14000, 40));
        produk.add(new ProdukTimbang(3, "P006", "Gula Pasir", 17000, 30));

        List<Pelanggan> pelanggan = new ArrayList<>();
        pelanggan.add(new PelangganUmum(1, "Pelanggan Umum", ""));
        pelanggan.add(new AnggotaKoperasi(2, "Dirova", "081234567890", "202351001", "Sistem Informasi"));

        System.out.println("=== Subtotal tiap produk (dynamic binding) ===");
        double[] jumlah = {4, 1.5, 0.75};
        for (int i = 0; i < produk.size(); i++) {
            Produk p = produk.get(i);
            System.out.printf("%-16s %s x %s %-3s = %s%n", p.getNama(), Format.rupiah(p.getHarga()),
                    Format.jumlah(jumlah[i]), p.getSatuan(), Format.rupiah(p.hitungSubtotal(jumlah[i])));
        }

        System.out.println("\n=== Total & diskon per jenis pelanggan (overriding) ===");
        for (Pelanggan pl : pelanggan) {
            Penjualan trx = new Penjualan(pl, null);
            for (int i = 0; i < produk.size(); i++) {
                trx.tambahDetail(produk.get(i), jumlah[i]);
            }
            System.out.printf("%-16s [%s] maks %d jenis item | total %s | diskon %s (%s) | bayar %s%n",
                    pl.getNama(), pl.getJenis(), pl.getMaksJenisItem(), Format.rupiah(trx.getTotal()),
                    Format.rupiah(trx.getDiskon()), Format.persen(trx.getDiskonPersen()),
                    Format.rupiah(trx.getTotalBayar()));
        }
    }
}
