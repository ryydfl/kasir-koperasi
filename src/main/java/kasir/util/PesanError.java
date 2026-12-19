package kasir.util;

import java.sql.SQLException;

/** Mengubah SQLException menjadi pesan yang ramah pengguna (Q1). */
public final class PesanError {

    private PesanError() {
    }

    public static String ramah(SQLException e) {
        switch (e.getErrorCode()) {
            case 2627:
            case 2601:
                return "Data duplikat: nilai tersebut sudah dipakai data lain.";
            case 547: {
                String detail = e.getMessage() == null ? "" : e.getMessage();
                if (detail.contains("REFERENCE constraint")) {
                    return "Data tidak dapat dihapus karena masih dipakai data lain (misalnya sudah ada transaksi).";
                }
                return "Data terkait tidak ditemukan (relasi tidak valid).";
            }
            case 18456:
                return "Login SQL Server ditolak. Periksa db.user dan db.password di db.properties.";
            case 4060:
                return "Database kasir_koperasi belum ada. Impor database/kasir_koperasi.sql terlebih dahulu.";
            default:
                String sqlState = e.getSQLState();
                if (sqlState != null && sqlState.startsWith("08")) {
                    return "Tidak dapat terhubung ke SQL Server. Pastikan server SQL Server berjalan.\n" + e.getMessage();
                }
                return "Terjadi kesalahan database:\n" + e.getMessage();
        }
    }
}
