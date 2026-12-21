package kasir.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import kasir.dao.PenjualanDao;
import kasir.dao.ProdukDao;
import kasir.model.DetailPenjualan;
import kasir.model.Penjualan;
import kasir.model.StatusPenjualan;
import kasir.util.Format;
import kasir.util.Koneksi;

/**
 * Aturan bisnis transaksi penjualan (D4). Header, detail, dan perubahan stok
 * disimpan dalam SATU transaksi JDBC: setAutoCommit(false), commit, rollback.
 */
public class PenjualanService {

    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final ProdukDao produkDao = new ProdukDao();

    /** Aturan yang bisa diperiksa tanpa database. */
    public void validasi(Penjualan p) {
        if (p.getPelanggan() == null) {
            throw new AturanBisnisException("Pelanggan harus dipilih");
        }
        if (p.getPetugas() == null) {
            throw new AturanBisnisException("Petugas belum login");
        }
        if (p.getDetail().isEmpty()) {
            throw new AturanBisnisException("Keranjang masih kosong");
        }
        int batas = p.getPelanggan().getMaksJenisItem();   // dynamic binding
        if (p.getDetail().size() > batas) {
            throw new AturanBisnisException("Pelanggan " + p.getPelanggan().getNama()
                    + " (" + p.getPelanggan().getJenis() + ") hanya boleh membeli maksimal "
                    + batas + " jenis produk per transaksi");
        }
    }

    /** Menyimpan penjualan dan mengurangi stok. Nomor dan id terisi pada objek bila berhasil. */
    public void simpan(Penjualan p) throws SQLException {
        validasi(p);

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                // urutkan berdasarkan id produk agar urutan penguncian konsisten (hindari deadlock)
                List<DetailPenjualan> urut = new ArrayList<>(p.getDetail());
                urut.sort(Comparator.comparingInt(d -> d.getProduk().getId()));

                for (DetailPenjualan d : urut) {
                    double stok = produkDao.stokTerkunci(c, d.getProduk().getId());
                    if (stok < d.getJumlah()) {
                        throw new AturanBisnisException("Stok " + d.getProduk().getNama()
                                + " tidak cukup (tersedia " + Format.jumlah(stok) + " "
                                + d.getProduk().getSatuan() + ", diminta "
                                + Format.jumlah(d.getJumlah()) + ")");
                    }
                }

                p.setNomor(penjualanDao.buatNomor(c, p.getTanggal().toLocalDate()));
                penjualanDao.simpan(c, p);
                for (DetailPenjualan d : urut) {
                    penjualanDao.simpanDetail(c, p.getId(), d);
                    produkDao.kurangiStok(c, d.getProduk().getId(), d.getJumlah());
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                p.setNomor(null);
                p.setId(0);
                throw e;
            }
        }
    }

    /** Membatalkan transaksi SELESAI dan mengembalikan stok. */
    public void batalkan(String nomor) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (!penjualanDao.batalkan(c, nomor)) {
                    throw new AturanBisnisException("Transaksi " + nomor
                            + " tidak ditemukan atau sudah dibatalkan");
                }
                Penjualan p = penjualanDao.cariByNomor(c, nomor);
                if (p.getStatus() != StatusPenjualan.BATAL) {
                    throw new IllegalStateException("Status transaksi tidak berubah");
                }
                for (DetailPenjualan d : p.getDetail()) {
                    produkDao.tambahStok(c, d.getProduk().getId(), d.getJumlah());
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
