package kasir.model;

/** Pelanggan umum: tanpa diskon, maksimal 5 jenis produk per transaksi. */
public class PelangganUmum extends Pelanggan {

    public PelangganUmum() {
        super();
    }

    public PelangganUmum(int id, String nama, String noHp) {
        super(id, nama, noHp);
    }

    @Override
    public double getDiskonPersen() {
        return 0;
    }

    @Override
    public int getMaksJenisItem() {
        return 5;
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }
}
