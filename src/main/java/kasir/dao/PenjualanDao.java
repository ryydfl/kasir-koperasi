package kasir.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import kasir.model.DetailPenjualan;
import kasir.model.Penjualan;
import kasir.model.Petugas;
import kasir.model.Pelanggan;
import kasir.model.Produk;
// TODO-HARI-5: aktifkan saat RekapPelanggan di-commit
// import kasir.model.RekapPelanggan;
import kasir.model.RiwayatPenjualan;
import kasir.model.StatusPenjualan;
import kasir.util.Koneksi;
import kasir.util.ModelFactory;

/**
 * Akses data penjualan. Method yang menerima Connection dipakai PenjualanService
 * agar header, detail, dan stok berada dalam satu transaksi JDBC.
 */
public class PenjualanDao {

    private static final String SELECT_HEADER =
            "SELECT p.id, p.nomor, p.tanggal, p.diskon_persen, p.status, "
          + "       pl.id AS pl_id, pl.nama AS pl_nama, pl.no_hp AS pl_hp, pl.jenis AS pl_jenis, "
          + "       pl.nim AS pl_nim, pl.prodi AS pl_prodi, "
          + "       pt.id AS pt_id, pt.username AS pt_username, pt.nama AS pt_nama "
          + "FROM penjualan p "
          + "JOIN pelanggan pl ON pl.id = p.pelanggan_id "
          + "JOIN petugas pt ON pt.id = p.petugas_id ";

    // ------------------------------------------------------------------
    // Penulisan (di dalam transaksi)
    // ------------------------------------------------------------------

    /** Membuat nomor berikutnya: TRX + yyyyMMdd + urutan 4 digit. */
    public String buatNomor(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "TRX" + String.format("%04d%02d%02d",
                tanggal.getYear(), tanggal.getMonthValue(), tanggal.getDayOfMonth());
        String sql = "SELECT MAX(nomor) FROM penjualan WHERE nomor LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int urut = 1;
                if (rs.next() && rs.getString(1) != null) {
                    urut = Integer.parseInt(rs.getString(1).substring(awalan.length())) + 1;
                }
                return awalan + String.format("%04d", urut);
            }
        }
    }

    public void simpan(Connection c, Penjualan p) throws SQLException {
        String sql = "INSERT INTO penjualan (nomor, tanggal, pelanggan_id, petugas_id, diskon_persen, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNomor());
            ps.setTimestamp(2, Timestamp.valueOf(p.getTanggal()));
            ps.setInt(3, p.getPelanggan().getId());
            ps.setInt(4, p.getPetugas().getId());
            ps.setDouble(5, p.getDiskonPersen());
            ps.setString(6, p.getStatus().name());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        }
    }

    public void simpanDetail(Connection c, int penjualanId, DetailPenjualan d) throws SQLException {
        String sql = "INSERT INTO detail_penjualan (penjualan_id, produk_id, jumlah, harga_satuan, subtotal) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, penjualanId);
            ps.setInt(2, d.getProduk().getId());
            ps.setDouble(3, d.getJumlah());
            ps.setLong(4, d.getHargaSatuan());
            ps.setLong(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    /** Mengubah status SELESAI menjadi BATAL. @return true bila ada baris yang berubah. */
    public boolean batalkan(Connection c, String nomor) throws SQLException {
        String sql = "UPDATE penjualan SET status = 'BATAL' WHERE nomor = ? AND status = 'SELESAI'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomor);
            return ps.executeUpdate() == 1;
        }
    }

    // ------------------------------------------------------------------
    // Pembacaan
    // ------------------------------------------------------------------

    public Penjualan cariByNomor(String nomor) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariByNomor(c, nomor);
        }
    }

    public Penjualan cariByNomor(Connection c, String nomor) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_HEADER + "WHERE p.nomor = ?")) {
            ps.setString(1, nomor);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Penjualan p = petakanHeader(rs);
                muatDetail(c, p);
                return p;
            }
        }
    }

    /** Overloading 1: riwayat berdasarkan rentang tanggal. */
    public List<RiwayatPenjualan> cariRiwayat(LocalDate dari, LocalDate sampai) throws SQLException {
        return cariRiwayat("SEMUA", dari, sampai, "");
    }

    /** Overloading 2: filter gabungan status + rentang tanggal + kata kunci (nomor / nama pelanggan). */
    public List<RiwayatPenjualan> cariRiwayat(String status, LocalDate dari, LocalDate sampai, String kataKunci)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT p.nomor, p.tanggal, p.diskon_persen, p.status, pl.nama AS pl_nama, pt.nama AS pt_nama, "
              + "       (SELECT COALESCE(SUM(d.subtotal), 0) FROM detail_penjualan d WHERE d.penjualan_id = p.id) AS total "
              + "FROM penjualan p "
              + "JOIN pelanggan pl ON pl.id = p.pelanggan_id "
              + "JOIN petugas pt ON pt.id = p.petugas_id "
              + "WHERE CAST(p.tanggal AS DATE) BETWEEN ? AND ? AND (p.nomor LIKE ? OR pl.nama LIKE ?)");
        boolean pakaiStatus = status != null && !status.isBlank() && !"SEMUA".equals(status);
        if (pakaiStatus) {
            sql.append(" AND p.status = ?");
        }
        sql.append(" ORDER BY p.tanggal DESC, p.id DESC");

        List<RiwayatPenjualan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
            ps.setDate(1, Date.valueOf(dari));
            ps.setDate(2, Date.valueOf(sampai));
            ps.setString(3, pola);
            ps.setString(4, pola);
            if (pakaiStatus) {
                ps.setString(5, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RiwayatPenjualan(
                            rs.getString("nomor"),
                            rs.getTimestamp("tanggal").toLocalDateTime(),
                            rs.getString("pl_nama"),
                            rs.getString("pt_nama"),
                            rs.getLong("total"),
                            rs.getDouble("diskon_persen"),
                            StatusPenjualan.valueOf(rs.getString("status"))));
                }
            }
        }
        return hasil;
    }

    // TODO-HARI-5: aktifkan saat RekapPelanggan dan ReportService di-commit
    // /**
    //  * L2: rekap per pelanggan (hanya transaksi SELESAI) pada rentang tanggal.
    //  * JOIN penjualan - detail_penjualan - pelanggan, agregasi COUNT/SUM/GROUP BY.
    //  * Subquery menjumlahkan detail per transaksi dahulu agar pembulatan diskon
    //  * sama dengan yang tampil di bukti transaksi.
    //  */
    // public List<RekapPelanggan> rekapPerPelanggan(LocalDate dari, LocalDate sampai) throws SQLException {
    //     String sql =
    //             "SELECT pl.nama, pl.jenis, "
    //           + "       COUNT(*) AS jml_transaksi, "
    //           + "       SUM(t.jml_item) AS jml_item, "
    //           + "       SUM(t.total) AS total_belanja, "
    //           + "       SUM(ROUND(t.total * t.diskon_persen / 100, 0)) AS total_diskon "
    //           + "FROM ( "
    //           + "    SELECT p.id, p.pelanggan_id, p.diskon_persen, "
    //           + "           COUNT(d.id) AS jml_item, SUM(d.subtotal) AS total "
    //           + "    FROM penjualan p "
    //           + "    JOIN detail_penjualan d ON d.penjualan_id = p.id "
    //           + "    WHERE p.status = 'SELESAI' AND CAST(p.tanggal AS DATE) BETWEEN ? AND ? "
    //           + "    GROUP BY p.id, p.pelanggan_id, p.diskon_persen "
    //           + ") t "
    //           + "JOIN pelanggan pl ON pl.id = t.pelanggan_id "
    //           + "GROUP BY pl.id, pl.nama, pl.jenis "
    //           + "ORDER BY total_belanja DESC, pl.nama";
    //     List<RekapPelanggan> hasil = new ArrayList<>();
    //     try (Connection c = Koneksi.getConnection();
    //          PreparedStatement ps = c.prepareStatement(sql)) {
    //         ps.setDate(1, Date.valueOf(dari));
    //         ps.setDate(2, Date.valueOf(sampai));
    //         try (ResultSet rs = ps.executeQuery()) {
    //             while (rs.next()) {
    //                 hasil.add(new RekapPelanggan(
    //                         rs.getString("nama"),
    //                         rs.getString("jenis"),
    //                         rs.getInt("jml_transaksi"),
    //                         rs.getInt("jml_item"),
    //                         rs.getLong("total_belanja"),
    //                         rs.getLong("total_diskon")));
    //             }
    //         }
    //     }
    //     return hasil;
    // }

    // ------------------------------------------------------------------
    // Pemetaan
    // ------------------------------------------------------------------

    private Penjualan petakanHeader(ResultSet rs) throws SQLException {
        Pelanggan pelanggan = ModelFactory.pelanggan(rs.getInt("pl_id"), rs.getString("pl_nama"),
                rs.getString("pl_hp"), rs.getString("pl_jenis"), rs.getString("pl_nim"), rs.getString("pl_prodi"));
        Petugas petugas = new Petugas(rs.getInt("pt_id"), rs.getString("pt_username"), null,
                rs.getString("pt_nama"));

        Penjualan p = new Penjualan();
        p.setId(rs.getInt("id"));
        p.setNomor(rs.getString("nomor"));
        p.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
        p.setPelanggan(pelanggan);
        p.setPetugas(petugas);
        p.setDiskonPersen(rs.getDouble("diskon_persen"));   // diskon yang berlaku saat transaksi
        p.setStatus(StatusPenjualan.valueOf(rs.getString("status")));
        return p;
    }

    private void muatDetail(Connection c, Penjualan p) throws SQLException {
        String sql = "SELECT pr.id, pr.kode, pr.nama, pr.jenis, pr.stok, d.jumlah, d.harga_satuan "
                   + "FROM detail_penjualan d JOIN produk pr ON pr.id = d.produk_id "
                   + "WHERE d.penjualan_id = ? ORDER BY d.id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // harga memakai harga_satuan saat transaksi (snapshot), bukan harga produk sekarang
                    Produk produk = ModelFactory.produk(rs.getInt("id"), rs.getString("kode"),
                            rs.getString("nama"), rs.getString("jenis"), rs.getLong("harga_satuan"),
                            rs.getDouble("stok"));
                    p.tambahDetail(new DetailPenjualan(produk, rs.getDouble("jumlah")));
                }
            }
        }
    }
}
