package kasir.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Helper validasi input teks dari form. Semua error berupa IllegalArgumentException. */
public final class Validasi {

    private Validasi() {
    }

    public static String wajibIsi(String nilai, String label) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong");
        }
        return nilai.trim();
    }

    public static double angka(String nilai, String label) {
        String teks = wajibIsi(nilai, label).replace(',', '.');
        try {
            double d = Double.parseDouble(teks);
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                throw new NumberFormatException();
            }
            return d;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka");
        }
    }

    public static long bulat(String nilai, String label) {
        String teks = wajibIsi(nilai, label).replace(".", "");
        try {
            return Long.parseLong(teks);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa bilangan bulat");
        }
    }

    /** Format tanggal yyyy-MM-dd. */
    public static LocalDate tanggal(String nilai, String label) {
        try {
            return LocalDate.parse(wajibIsi(nilai, label));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " harus berformat yyyy-MM-dd (contoh 2026-12-18)");
        }
    }
}
