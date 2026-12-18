package kasir.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format tampilan: rupiah, jumlah, tanggal, dan escape HTML. */
public final class Format {

    private static final DecimalFormatSymbols SIMBOL = new DecimalFormatSymbols(new Locale("id", "ID"));
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Format() {
    }

    public static String rupiah(long nilai) {
        return "Rp" + new DecimalFormat("#,##0", SIMBOL).format(nilai);
    }

    /** 4.0 -> "4", 1.5 -> "1,5", 0.75 -> "0,75". */
    public static String jumlah(double nilai) {
        return new DecimalFormat("#,##0.##", SIMBOL).format(nilai);
    }

    public static String persen(double nilai) {
        return new DecimalFormat("#.##", SIMBOL).format(nilai) + "%";
    }

    public static String tanggal(LocalDate t) {
        return t.format(TANGGAL);
    }

    public static String tanggalWaktu(LocalDateTime t) {
        return t.format(WAKTU);
    }

    public static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
