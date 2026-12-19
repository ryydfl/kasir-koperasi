package kasir.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import kasir.model.Pelanggan;
import kasir.util.Koneksi;
import kasir.util.ModelFactory;

public class PelangganDao implements Dao<Pelanggan> {

    private static final String SELECT =
            "SELECT id, nama, no_hp, jenis, nim, prodi FROM pelanggan";

    @Override
    public void simpan(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, jenis, nim, prodi) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isiParameter(ps, p);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                if (kunci.next()) {
                    p.setId(kunci.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, jenis = ?, nim = ?, prodi = ? WHERE id = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, p);
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {
        return cari("", null);
    }

    /** Overloading 1: cari berdasarkan nama / NIM. */
    public List<Pelanggan> cari(String kataKunci) throws SQLException {
        return cari(kataKunci, null);
    }

    /** Overloading 2: cari berdasarkan nama / NIM dan jenis (UMUM / ANGGOTA, null = semua). */
    public List<Pelanggan> cari(String kataKunci, String jenis) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE (nama LIKE ? OR nim LIKE ?)");
        if (jenis != null && !jenis.isBlank()) {
            sql.append(" AND jenis = ?");
        }
        sql.append(" ORDER BY nama");
        List<Pelanggan> hasil = new ArrayList<>();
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

    /** Cek NIM duplikat (excludeId = id yang sedang diubah, 0 untuk data baru). */
    public boolean nimSudahAda(String nim, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pelanggan WHERE nim = ? AND id <> ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void isiParameter(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoHp());
        ps.setString(3, p.getJenis());
        if (p.getNim() == null) {
            ps.setNull(4, Types.VARCHAR);
            ps.setNull(5, Types.VARCHAR);
        } else {
            ps.setString(4, p.getNim());
            ps.setString(5, p.getProdi());
        }
    }

    private Pelanggan petakan(ResultSet rs) throws SQLException {
        return ModelFactory.pelanggan(rs.getInt("id"), rs.getString("nama"), rs.getString("no_hp"),
                rs.getString("jenis"), rs.getString("nim"), rs.getString("prodi"));
    }
}
