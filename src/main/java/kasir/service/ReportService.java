package kasir.service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import kasir.model.DetailPenjualan;
import kasir.model.Penjualan;
import kasir.model.RekapPelanggan;
import kasir.util.Format;

/**
 * Pembuat laporan L1 (bukti penjualan) dan L2 (rekap per periode).
 * Satu sumber data menghasilkan HTML untuk preview/cetak dan PDF untuk ekspor.
 */
public class ReportService {

    public static final String NAMA_USAHA = "KOPERASI MAHASISWA";

    private static final Font JUDUL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
    private static final Font TEBAL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    private static final Font BIASA = FontFactory.getFont(FontFactory.HELVETICA, 9);

    // ==================================================================
    // L1 - Bukti penjualan
    // ==================================================================

    public String buktiHtml(Penjualan p) {
        StringBuilder h = new StringBuilder();
        h.append("<html><body style='font-family:SansSerif;font-size:11pt'>");
        h.append("<h2 align='center'>").append(NAMA_USAHA).append("</h2>");
        h.append("<p align='center'>Bukti Penjualan</p><hr>");
        h.append("<table cellpadding='2'>");
        baris(h, "No. Transaksi", p.getNomor());
        baris(h, "Tanggal", Format.tanggalWaktu(p.getTanggal()));
        baris(h, "Pelanggan", p.getPelanggan().getNama() + " (" + p.getPelanggan().getJenis() + ")");
        baris(h, "Kasir", p.getPetugas().getNama());
        baris(h, "Status", p.getStatus().name());
        h.append("</table><br>");

        h.append("<table border='1' cellpadding='4' cellspacing='0' width='100%'>");
        h.append("<tr bgcolor='#dddddd'><th>No</th><th>Kode</th><th>Nama Produk</th>")
         .append("<th align='right'>Harga</th><th align='right'>Jumlah</th><th align='right'>Subtotal</th></tr>");
        int no = 1;
        for (DetailPenjualan d : p.getDetail()) {
            h.append("<tr><td align='center'>").append(no++).append("</td>")
             .append("<td>").append(Format.esc(d.getProduk().getKode())).append("</td>")
             .append("<td>").append(Format.esc(d.getProduk().getNama())).append("</td>")
             .append("<td align='right'>").append(Format.rupiah(d.getHargaSatuan())).append("</td>")
             .append("<td align='right'>").append(Format.jumlah(d.getJumlah())).append(' ')
             .append(d.getProduk().getSatuan()).append("</td>")
             .append("<td align='right'>").append(Format.rupiah(d.getSubtotal())).append("</td></tr>");
        }
        h.append("</table><br><table align='right' cellpadding='2'>");
        h.append("<tr><td>Total</td><td align='right'>").append(Format.rupiah(p.getTotal())).append("</td></tr>");
        h.append("<tr><td>Diskon (").append(Format.persen(p.getDiskonPersen())).append(")</td><td align='right'>")
         .append(Format.rupiah(p.getDiskon())).append("</td></tr>");
        h.append("<tr><td><b>Total Bayar</b></td><td align='right'><b>")
         .append(Format.rupiah(p.getTotalBayar())).append("</b></td></tr>");
        h.append("</table><br clear='all'><hr><p align='center'>Terima kasih telah berbelanja</p>");
        h.append("</body></html>");
        return h.toString();
    }

    public void eksporBuktiPdf(Penjualan p, File tujuan) throws IOException, DocumentException {
        Document doc = new Document(PageSize.A5);
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(tujuan));
            doc.open();
            tulisJudul(doc, "Bukti Penjualan");

            PdfPTable info = new PdfPTable(new float[] {1.3f, 3f});
            info.setWidthPercentage(100);
            infoBaris(info, "No. Transaksi", p.getNomor());
            infoBaris(info, "Tanggal", Format.tanggalWaktu(p.getTanggal()));
            infoBaris(info, "Pelanggan", p.getPelanggan().getNama() + " (" + p.getPelanggan().getJenis() + ")");
            infoBaris(info, "Kasir", p.getPetugas().getNama());
            infoBaris(info, "Status", p.getStatus().name());
            doc.add(info);
            doc.add(new Paragraph(" "));

            PdfPTable tabel = new PdfPTable(new float[] {0.6f, 1.2f, 3f, 1.6f, 1.4f, 1.8f});
            tabel.setWidthPercentage(100);
            tabel.setHeaderRows(1);
            for (String k : new String[] {"No", "Kode", "Nama Produk", "Harga", "Jumlah", "Subtotal"}) {
                sel(tabel, k, TEBAL, Element.ALIGN_CENTER, true);
            }
            int no = 1;
            for (DetailPenjualan d : p.getDetail()) {
                sel(tabel, String.valueOf(no++), BIASA, Element.ALIGN_CENTER, false);
                sel(tabel, d.getProduk().getKode(), BIASA, Element.ALIGN_LEFT, false);
                sel(tabel, d.getProduk().getNama(), BIASA, Element.ALIGN_LEFT, false);
                sel(tabel, Format.rupiah(d.getHargaSatuan()), BIASA, Element.ALIGN_RIGHT, false);
                sel(tabel, Format.jumlah(d.getJumlah()) + " " + d.getProduk().getSatuan(),
                        BIASA, Element.ALIGN_RIGHT, false);
                sel(tabel, Format.rupiah(d.getSubtotal()), BIASA, Element.ALIGN_RIGHT, false);
            }
            doc.add(tabel);
            doc.add(new Paragraph(" "));

            PdfPTable total = new PdfPTable(new float[] {3f, 2f});
            total.setWidthPercentage(55);
            total.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalBaris(total, "Total", Format.rupiah(p.getTotal()), BIASA);
            totalBaris(total, "Diskon (" + Format.persen(p.getDiskonPersen()) + ")",
                    Format.rupiah(p.getDiskon()), BIASA);
            totalBaris(total, "Total Bayar", Format.rupiah(p.getTotalBayar()), TEBAL);
            doc.add(total);

            Paragraph penutup = new Paragraph("\nTerima kasih telah berbelanja", BIASA);
            penutup.setAlignment(Element.ALIGN_CENTER);
            doc.add(penutup);
        } finally {
            doc.close();
        }
    }

    // ==================================================================
    // L2 - Rekap per periode
    // ==================================================================

    public String rekapHtml(List<RekapPelanggan> data, LocalDate dari, LocalDate sampai) {
        StringBuilder h = new StringBuilder();
        h.append("<html><body style='font-family:SansSerif;font-size:11pt'>");
        h.append("<h2 align='center'>").append(NAMA_USAHA).append("</h2>");
        h.append("<p align='center'>Rekap Penjualan per Pelanggan<br>Periode ")
         .append(Format.tanggal(dari)).append(" s/d ").append(Format.tanggal(sampai)).append("</p><hr>");
        h.append("<table border='1' cellpadding='4' cellspacing='0' width='100%'>");
        h.append("<tr bgcolor='#dddddd'><th>No</th><th>Pelanggan</th><th>Jenis</th>")
         .append("<th align='right'>Transaksi</th><th align='right'>Item</th>")
         .append("<th align='right'>Total Belanja</th><th align='right'>Diskon</th>")
         .append("<th align='right'>Total Bayar</th></tr>");
        int no = 1;
        int trx = 0;
        int item = 0;
        long belanja = 0;
        long diskon = 0;
        for (RekapPelanggan r : data) {
            h.append("<tr><td align='center'>").append(no++).append("</td>")
             .append("<td>").append(Format.esc(r.pelanggan())).append("</td>")
             .append("<td>").append(r.jenis()).append("</td>")
             .append("<td align='right'>").append(r.jumlahTransaksi()).append("</td>")
             .append("<td align='right'>").append(r.jumlahItem()).append("</td>")
             .append("<td align='right'>").append(Format.rupiah(r.totalBelanja())).append("</td>")
             .append("<td align='right'>").append(Format.rupiah(r.totalDiskon())).append("</td>")
             .append("<td align='right'>").append(Format.rupiah(r.totalBayar())).append("</td></tr>");
            trx += r.jumlahTransaksi();
            item += r.jumlahItem();
            belanja += r.totalBelanja();
            diskon += r.totalDiskon();
        }
        h.append("<tr bgcolor='#eeeeee'><td colspan='3'><b>TOTAL</b></td>")
         .append("<td align='right'><b>").append(trx).append("</b></td>")
         .append("<td align='right'><b>").append(item).append("</b></td>")
         .append("<td align='right'><b>").append(Format.rupiah(belanja)).append("</b></td>")
         .append("<td align='right'><b>").append(Format.rupiah(diskon)).append("</b></td>")
         .append("<td align='right'><b>").append(Format.rupiah(belanja - diskon)).append("</b></td></tr>");
        h.append("</table></body></html>");
        return h.toString();
    }

    public void eksporRekapPdf(List<RekapPelanggan> data, LocalDate dari, LocalDate sampai, File tujuan)
            throws IOException, DocumentException {
        Document doc = new Document(PageSize.A4.rotate());
        try {
            PdfWriter.getInstance(doc, new FileOutputStream(tujuan));
            doc.open();
            tulisJudul(doc, "Rekap Penjualan per Pelanggan");
            Paragraph periode = new Paragraph(
                    "Periode " + Format.tanggal(dari) + " s/d " + Format.tanggal(sampai), BIASA);
            periode.setAlignment(Element.ALIGN_CENTER);
            periode.setSpacingAfter(10);
            doc.add(periode);

            PdfPTable tabel = new PdfPTable(new float[] {0.6f, 3f, 1.3f, 1.3f, 1f, 2f, 2f, 2f});
            tabel.setWidthPercentage(100);
            tabel.setHeaderRows(1);
            for (String k : new String[] {"No", "Pelanggan", "Jenis", "Transaksi", "Item",
                    "Total Belanja", "Diskon", "Total Bayar"}) {
                sel(tabel, k, TEBAL, Element.ALIGN_CENTER, true);
            }
            int no = 1;
            int trx = 0;
            int item = 0;
            long belanja = 0;
            long diskon = 0;
            for (RekapPelanggan r : data) {
                sel(tabel, String.valueOf(no++), BIASA, Element.ALIGN_CENTER, false);
                sel(tabel, r.pelanggan(), BIASA, Element.ALIGN_LEFT, false);
                sel(tabel, r.jenis(), BIASA, Element.ALIGN_LEFT, false);
                sel(tabel, String.valueOf(r.jumlahTransaksi()), BIASA, Element.ALIGN_RIGHT, false);
                sel(tabel, String.valueOf(r.jumlahItem()), BIASA, Element.ALIGN_RIGHT, false);
                sel(tabel, Format.rupiah(r.totalBelanja()), BIASA, Element.ALIGN_RIGHT, false);
                sel(tabel, Format.rupiah(r.totalDiskon()), BIASA, Element.ALIGN_RIGHT, false);
                sel(tabel, Format.rupiah(r.totalBayar()), BIASA, Element.ALIGN_RIGHT, false);
                trx += r.jumlahTransaksi();
                item += r.jumlahItem();
                belanja += r.totalBelanja();
                diskon += r.totalDiskon();
            }
            sel(tabel, "", TEBAL, Element.ALIGN_LEFT, true);
            sel(tabel, "TOTAL", TEBAL, Element.ALIGN_LEFT, true);
            sel(tabel, "", TEBAL, Element.ALIGN_LEFT, true);
            sel(tabel, String.valueOf(trx), TEBAL, Element.ALIGN_RIGHT, true);
            sel(tabel, String.valueOf(item), TEBAL, Element.ALIGN_RIGHT, true);
            sel(tabel, Format.rupiah(belanja), TEBAL, Element.ALIGN_RIGHT, true);
            sel(tabel, Format.rupiah(diskon), TEBAL, Element.ALIGN_RIGHT, true);
            sel(tabel, Format.rupiah(belanja - diskon), TEBAL, Element.ALIGN_RIGHT, true);
            doc.add(tabel);
        } finally {
            doc.close();
        }
    }

    // ==================================================================
    // Helper
    // ==================================================================

    private void baris(StringBuilder h, String label, String nilai) {
        h.append("<tr><td>").append(label).append("</td><td>: ").append(Format.esc(nilai)).append("</td></tr>");
    }

    private void tulisJudul(Document doc, String subjudul) throws DocumentException {
        Paragraph a = new Paragraph(NAMA_USAHA, JUDUL);
        a.setAlignment(Element.ALIGN_CENTER);
        doc.add(a);
        Paragraph b = new Paragraph(subjudul, BIASA);
        b.setAlignment(Element.ALIGN_CENTER);
        b.setSpacingAfter(10);
        doc.add(b);
    }

    private void infoBaris(PdfPTable t, String label, String nilai) {
        PdfPCell a = new PdfPCell(new Phrase(label, BIASA));
        a.setBorder(0);
        PdfPCell b = new PdfPCell(new Phrase(": " + nilai, BIASA));
        b.setBorder(0);
        t.addCell(a);
        t.addCell(b);
    }

    private void totalBaris(PdfPTable t, String label, String nilai, Font font) {
        PdfPCell a = new PdfPCell(new Phrase(label, font));
        a.setBorder(0);
        PdfPCell b = new PdfPCell(new Phrase(nilai, font));
        b.setBorder(0);
        b.setHorizontalAlignment(Element.ALIGN_RIGHT);
        t.addCell(a);
        t.addCell(b);
    }

    private void sel(PdfPTable t, String teks, Font font, int rata, boolean abuAbu) {
        PdfPCell c = new PdfPCell(new Phrase(teks, font));
        c.setHorizontalAlignment(rata);
        c.setPadding(4);
        if (abuAbu) {
            c.setBackgroundColor(new java.awt.Color(0xDD, 0xDD, 0xDD));
        }
        t.addCell(c);
    }
}
