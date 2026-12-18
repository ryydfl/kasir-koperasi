package kasir.model;

/** Anggota koperasi (mahasiswa): diskon 10%, maksimal 15 jenis produk per transaksi. */
public class AnggotaKoperasi extends Pelanggan {

    private String nim;
    private String prodi;

    public AnggotaKoperasi() {
        super();
    }

    public AnggotaKoperasi(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);   // super(...)
        setNim(nim);
        setProdi(prodi);
    }

    @Override
    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM anggota tidak boleh kosong");
        }
        if (!nim.trim().matches("\\d{5,20}")) {
            throw new IllegalArgumentException("NIM harus berupa angka (5-20 digit)");
        }
        this.nim = nim.trim();
    }

    @Override
    public String getProdi() {
        return prodi;
    }

    public void setProdi(String prodi) {
        this.prodi = (prodi == null) ? "" : prodi.trim();
    }

    @Override
    public double getDiskonPersen() {
        return 10;
    }

    @Override
    public int getMaksJenisItem() {
        return 15;
    }

    @Override
    public String getJenis() {
        return "ANGGOTA";
    }
}
