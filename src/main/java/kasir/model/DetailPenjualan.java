package kasir.model;

/**
 * Baris detail penjualan. Composition: hanya hidup di dalam Penjualan.
 * Subtotal dihitung polimorfis lewat Produk.hitungSubtotal().
 */
public class DetailPenjualan {

    private final Produk produk;
    private final double jumlah;

    public DetailPenjualan(Produk produk, double jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong");
        }
        produk.validasiJumlah(jumlah);
        this.produk = produk;
        this.jumlah = jumlah;
    }

    public Produk getProduk() {
        return produk;
    }

    public double getJumlah() {
        return jumlah;
    }

    public long getHargaSatuan() {
        return produk.getHarga();
    }

    public long getSubtotal() {
        return produk.hitungSubtotal(jumlah);   // dynamic binding
    }
}
