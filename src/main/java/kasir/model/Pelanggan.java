package kasir.model;

/**
 * Superclass abstract aktor pembeli (F2 encapsulation, F3 inheritance).
 * Aturan diskon dan batas jenis item per transaksi ditentukan subclass (F4 overriding).
 */
public abstract class Pelanggan {

    private int id;
    private String nama;
    private String noHp = "";

    /** Constructor kosong (F1). */
    public Pelanggan() {
    }

    /** Constructor berparameter (F1). */
    public Pelanggan(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama pelanggan tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            this.noHp = "";
            return;
        }
        if (!noHp.trim().matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa 8-15 digit angka");
        }
        this.noHp = noHp.trim();
    }

    /** NIM hanya dimiliki anggota koperasi; default null. */
    public String getNim() {
        return null;
    }

    /** Prodi hanya dimiliki anggota koperasi; default null. */
    public String getProdi() {
        return null;
    }

    /** Persentase diskon (0-100) untuk jenis pelanggan ini. */
    public abstract double getDiskonPersen();

    /** Batas jumlah jenis produk (baris) dalam satu transaksi. */
    public abstract int getMaksJenisItem();

    /** Nilai kolom jenis di database: UMUM / ANGGOTA. */
    public abstract String getJenis();

    @Override
    public String toString() {
        return nama;
    }
}
