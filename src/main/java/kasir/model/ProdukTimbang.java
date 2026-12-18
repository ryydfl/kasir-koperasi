package kasir.model;

/**
 * Produk yang ditimbang (harga per kg). Subtotal dibulatkan ke Rp100
 * terdekat, seperti kebiasaan timbangan kasir.
 */
public class ProdukTimbang extends Produk {

    public ProdukTimbang() {
        super();
    }

    public ProdukTimbang(int id, String kode, String nama, long hargaPerKg, double stokKg) {
        super(id, kode, nama, hargaPerKg, stokKg);
    }

    @Override
    public long hitungSubtotal(double jumlahKg) {
        return Math.round(getHarga() * jumlahKg / 100.0) * 100L;
    }

    @Override
    public boolean isDesimalDiizinkan() {
        return true;
    }

    @Override
    public String getJenis() {
        return "TIMBANG";
    }

    @Override
    public String getSatuan() {
        return "kg";
    }
}
