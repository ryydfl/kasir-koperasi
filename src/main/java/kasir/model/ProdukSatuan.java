package kasir.model;

/** Produk yang dijual per pcs: subtotal = harga x jumlah. */
public class ProdukSatuan extends Produk {

    public ProdukSatuan() {
        super();
    }

    public ProdukSatuan(int id, String kode, String nama, long harga, double stok) {
        super(id, kode, nama, harga, stok);
    }

    @Override
    public long hitungSubtotal(double jumlah) {
        return getHarga() * Math.round(jumlah);
    }

    @Override
    public boolean isDesimalDiizinkan() {
        return false;
    }

    @Override
    public String getJenis() {
        return "SATUAN";
    }

    @Override
    public String getSatuan() {
        return "pcs";
    }
}
