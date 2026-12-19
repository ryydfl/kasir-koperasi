package kasir.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class pembuat koneksi JDBC; konfigurasi dibaca dari db.properties. */
public final class Koneksi {

    private static Properties props;

    private Koneksi() {
    }

    private static synchronized Properties muatKonfigurasi() {
        if (props != null) {
            return props;
        }
        Properties p = new Properties();
        File file = new File("db.properties");
        try (InputStream in = file.exists()
                ? new FileInputStream(file)
                : Koneksi.class.getResourceAsStream("/db.properties")) {
            if (in == null) {
                throw new IllegalStateException(
                        "File db.properties tidak ditemukan. Jalankan aplikasi dari folder proyek.");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca db.properties: " + e.getMessage(), e);
        }
        props = p;
        return p;
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        Properties p = muatKonfigurasi();
        String url = p.getProperty("db.url");
        try {
            return DriverManager.getConnection(url,
                    p.getProperty("db.user", "root"),
                    p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException(
                    "Tidak dapat terhubung ke SQL Server. Pastikan SQL Server berjalan, database "
                            + "kasir_koperasi sudah diimpor, dan db.properties benar.\nDetail: " + e.getMessage(),
                    e.getSQLState(), e.getErrorCode(), e);
        }
    }
}
