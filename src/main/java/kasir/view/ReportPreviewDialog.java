package kasir.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.awt.print.PrinterException;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Preview laporan (HTML) dengan tombol cetak dan ekspor PDF. */
final class ReportPreviewDialog extends JDialog {

    /** Aksi ekspor PDF ke file tujuan. */
    @FunctionalInterface
    interface EksporPdf {
        void ekspor(File tujuan) throws Exception;
    }

    private final JEditorPane editor = new JEditorPane();
    private final EksporPdf eksporPdf;
    private final String namaFileAwal;

    private ReportPreviewDialog(Window induk, String judul, String html, String namaFileAwal, EksporPdf eksporPdf) {
        super(induk, judul, ModalityType.APPLICATION_MODAL);
        this.eksporPdf = eksporPdf;
        this.namaFileAwal = namaFileAwal;

        editor.setContentType("text/html");
        editor.setEditable(false);
        editor.setText(html);
        editor.setCaretPosition(0);

        JButton btnPdf = new JButton("Ekspor PDF");
        JButton btnCetak = new JButton("Cetak");
        JButton btnTutup = new JButton("Tutup");
        btnPdf.addActionListener(e -> ekspor());
        btnCetak.addActionListener(e -> cetak());
        btnTutup.addActionListener(e -> dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnPdf);
        tombol.add(btnCetak);
        tombol.add(btnTutup);

        add(new JScrollPane(editor), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
        setSize(760, 560);
        setLocationRelativeTo(induk);
    }

    static void tampilkan(Component induk, String judul, String html, String namaFileAwal, EksporPdf eksporPdf) {
        Window window = SwingUtilities.getWindowAncestor(induk);
        new ReportPreviewDialog(window, judul, html, namaFileAwal, eksporPdf).setVisible(true);
    }

    private void cetak() {
        try {
            editor.print();
        } catch (PrinterException e) {
            UiUtil.error(this, "Gagal mencetak: " + e.getMessage());
        }
    }

    private void ekspor() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan PDF");
        pemilih.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        pemilih.setSelectedFile(new File(namaFileAwal + ".pdf"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File tujuan = pemilih.getSelectedFile();
        if (!tujuan.getName().toLowerCase().endsWith(".pdf")) {
            tujuan = new File(tujuan.getParentFile(), tujuan.getName() + ".pdf");
        }
        try {
            eksporPdf.ekspor(tujuan);
        } catch (Exception e) {
            UiUtil.error(this, "Gagal membuat PDF: " + e.getMessage());
            return;
        }
        if (UiUtil.konfirmasi(this, "PDF tersimpan di:\n" + tujuan.getAbsolutePath() + "\n\nBuka sekarang?")) {
            try {
                Desktop.getDesktop().open(tujuan);
            } catch (IOException | UnsupportedOperationException e) {
                UiUtil.info(this, "Tidak dapat membuka PDF otomatis. Buka manual dari lokasi di atas.");
            }
        }
    }
}
