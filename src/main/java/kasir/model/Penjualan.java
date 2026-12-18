package kasir.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi penjualan.
 * - Aggregation ke Pelanggan (pelanggan tetap ada walau penjualan dihapus)
 * - Association ke Petugas
 * - Composition dengan DetailPenjualan (list dibuat dan dimiliki di sini)
 */
public class Penjualan {

    private int id;
    private String nomor;
    private LocalDateTime tanggal = LocalDateTime.now();
    private Pelanggan pelanggan;
    private Petugas petugas;
    private double diskonPersen;
    private StatusPenjualan status = StatusPenjualan.SELESAI;
    private final List<DetailPenjualan> detail = new ArrayList<>();

    public Penjualan() {
    }

    public Penjualan(Pelanggan pelanggan, Petugas petugas) {
        setPelanggan(pelanggan);
        this.petugas = petugas;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomor() {
        return nomor;
    }

    public void setNomor(String nomor) {
        this.nomor = nomor;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    /** Mengganti pelanggan sekaligus menyesuaikan diskon (polimorfis). */
    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan harus dipilih");
        }
        this.pelanggan = pelanggan;
        this.diskonPersen = pelanggan.getDiskonPersen();
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        this.petugas = petugas;
    }

    public double getDiskonPersen() {
        return diskonPersen;
    }

    /** Dipakai DAO saat memuat data lama (diskon yang berlaku saat transaksi). */
    public void setDiskonPersen(double diskonPersen) {
        this.diskonPersen = diskonPersen;
    }

    public StatusPenjualan getStatus() {
        return status;
    }

    public void setStatus(StatusPenjualan status) {
        this.status = status;
    }

    public List<DetailPenjualan> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    /** Overloading 1: tambah dari objek detail. Produk yang sama digabung. */
    public void tambahDetail(DetailPenjualan d) {
        for (int i = 0; i < detail.size(); i++) {
            DetailPenjualan lama = detail.get(i);
            if (lama.getProduk().getId() == d.getProduk().getId()) {
                detail.set(i, new DetailPenjualan(lama.getProduk(), lama.getJumlah() + d.getJumlah()));
                return;
            }
        }
        detail.add(d);
    }

    /** Overloading 2: tambah langsung dari produk dan jumlah. */
    public void tambahDetail(Produk produk, double jumlah) {
        tambahDetail(new DetailPenjualan(produk, jumlah));
    }

    public void hapusDetail(int indeks) {
        detail.remove(indeks);
    }

    public void kosongkanDetail() {
        detail.clear();
    }

    /** Total sebelum diskon: loop atas detail, tanpa instanceof / if jenis. */
    public long getTotal() {
        long total = 0;
        for (DetailPenjualan d : detail) {
            total += d.getSubtotal();
        }
        return total;
    }

    public long getDiskon() {
        return Math.round(getTotal() * diskonPersen / 100.0);
    }

    public long getTotalBayar() {
        return getTotal() - getDiskon();
    }
}
