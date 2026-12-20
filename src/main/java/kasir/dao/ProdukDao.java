package kasir.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import kasir.model.Produk;
import kasir.util.Koneksi;
import kasir.util.ModelFactory;

public class ProdukDao implements Dao<Produk> {

    private static final String SELECT =
            "SELECT id, kode, nama, jenis, harga, stok FROM produk";

    @Override
    public void simpan(Produk p) throws SQLException {
        String sql = "INSERT INTO produk (kode, nama, jenis, harga, stok) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenis());
            ps.setLong(4, p.getHarga());
            ps.setDouble(5, p.getStok());
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Produk p) throws SQLException {
        String sql = "UPDATE produk SET kode = ?, nama = ?, jenis = ?, harga = ?, stok = ? WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenis());
            ps.setLong(4, p.getHarga());
            ps.setDouble(5, p.getStok());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produk WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Produk> cariSemua() throws SQLException {
        return cari("", null);
    }

    /** Overloading 1: cari berdasarkan kode / nama. */
    public List<Produk> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, null);
    }

    /** Overloading 2: cari berdasarkan kode / nama dan jenis (SATUAN / TIMBANG, null = semua). */
    public List<Produk> cari(String kataKunci, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE (kode LIKE ? OR nama LIKE ?)");
        if (jenis != null && !jenis.isBlank()) {
            sql.append(" AND jenis = ?");
        }
        sql.append(" ORDER BY kode");
        List<Produk> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            String pola = "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (jenis != null && !jenis.isBlank()) {
                ps.setString(3, jenis);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(petakan(rs));
                }
            }
        }
        return hasil;
    }

    /** Cek kode duplikat (excludeId = id yang sedang diubah, 0 untuk data baru). */
    public boolean kodeSudahAda(String kode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produk WHERE kode = ? AND id <> ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // ---- operasi stok di dalam transaksi (memakai Connection milik service) ----

    /** Membaca stok dan mengunci barisnya sampai commit/rollback. */
    public double stokTerkunci(Connection c, int produkId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT stok FROM produk WITH (UPDLOCK, ROWLOCK) WHERE id = ?")) {
            ps.setInt(1, produkId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Produk dengan id " + produkId + " tidak ditemukan");
                }
                return rs.getDouble(1);
            }
        }
    }

    public void kurangiStok(Connection c, int produkId, double jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE produk SET stok = stok - ? WHERE id = ? AND stok >= ?")) {
            ps.setDouble(1, jumlah);
            ps.setInt(2, produkId);
            ps.setDouble(3, jumlah);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("Stok tidak mencukupi untuk produk id " + produkId);
            }
        }
    }

    public void tambahStok(Connection c, int produkId, double jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE produk SET stok = stok + ? WHERE id = ?")) {
            ps.setDouble(1, jumlah);
            ps.setInt(2, produkId);
            ps.executeUpdate();
        }
    }

    private Produk petakan(ResultSet rs) throws SQLException {
        return ModelFactory.produk(rs.getInt("id"), rs.getString("kode"), rs.getString("nama"),
                rs.getString("jenis"), rs.getLong("harga"), rs.getDouble("stok"));
    }
}
