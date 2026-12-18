package kasir.model;

/**
 * Superclass abstract objek yang dijual (F3). Cara menghitung subtotal
 * ditentukan subclass sehingga total transaksi cukup di-loop tanpa
 * instanceof / if jenis (F4 polymorphism).
 */
public abstract class Produk {

    private int id;
    private String kode;
    private String nama;
    private long harga;
    private double stok;

    public Produk() {
    }

    public Produk(int id, String kode, String nama, long harga, double stok) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode produk tidak boleh kosong");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama produk tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public long getHarga() {
        return harga;
    }

    public void setHarga(long harga) {
        if (harga <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0");
        }
        this.harga = harga;
    }

    public double getStok() {
        return stok;
    }

    public void setStok(double stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        if (!isDesimalDiizinkan() && stok % 1 != 0) {
            throw new IllegalArgumentException("Stok produk satuan harus bilangan bulat");
        }
        this.stok = stok;
    }

    /** Validasi jumlah beli; melempar IllegalArgumentException bila tidak sah. */
    public void validasiJumlah(double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        if (!isDesimalDiizinkan() && jumlah % 1 != 0) {
            throw new IllegalArgumentException("Jumlah produk satuan harus bilangan bulat");
        }
    }

    /** Subtotal untuk sejumlah barang - aturan harga dioverride subclass. */
    public abstract long hitungSubtotal(double jumlah);

    /** Apakah jumlah/stok boleh pecahan (kg)? */
    public abstract boolean isDesimalDiizinkan();

    /** Nilai kolom jenis di database: SATUAN / TIMBANG. */
    public abstract String getJenis();

    /** Satuan tampilan: pcs / kg. */
    public abstract String getSatuan();

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
