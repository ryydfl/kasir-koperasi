package kasir.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import kasir.dao.PenjualanDao;
import kasir.model.RekapPelanggan;
import kasir.service.ReportService;
import kasir.util.Format;
import kasir.util.Validasi;

/** L2: rekap penjualan per pelanggan pada rentang tanggal (JOIN + agregasi). */
class RekapPanel extends JPanel implements Refreshable {

    private final PenjualanDao dao = new PenjualanDao();
    private final ReportService laporan = new ReportService();

    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final DefaultTableModel model = UiUtil.modelTabel(
            "Pelanggan", "Jenis", "Transaksi", "Item", "Total Belanja", "Diskon", "Total Bayar");
    private final JTable tabel = new JTable(model);

    private List<RekapPelanggan> data = new ArrayList<>();
    private LocalDate dari;
    private LocalDate sampai;

    RekapPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnTampil = new JButton("Tampilkan");
        JButton btnPreview = new JButton("Preview / Cetak / PDF");
        btnTampil.addActionListener(e -> muatData());
        btnPreview.addActionListener(e -> preview());

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.setBorder(BorderFactory.createTitledBorder("Periode"));
        filter.add(new JLabel("Dari (yyyy-MM-dd):"));
        filter.add(txtDari);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtSampai);
        filter.add(btnTampil);
        filter.add(btnPreview);

        UiUtil.rataKanan(tabel, 2, 3, 4, 5, 6);
        add(filter, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        LocalDate hariIni = LocalDate.now();
        txtDari.setText(hariIni.withDayOfMonth(1).toString());
        txtSampai.setText(hariIni.toString());
    }

    @Override
    public void refresh() {
        muatData();
    }

    private boolean muatData() {
        try {
            LocalDate d = Validasi.tanggal(txtDari.getText(), "Tanggal awal");
            LocalDate s = Validasi.tanggal(txtSampai.getText(), "Tanggal akhir");
            if (d.isAfter(s)) {
                throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir");
            }
            data = dao.rekapPerPelanggan(d, s);
            dari = d;
            sampai = s;
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
            return false;
        }
        model.setRowCount(0);
        for (RekapPelanggan r : data) {
            model.addRow(new Object[] {r.pelanggan(), r.jenis(), r.jumlahTransaksi(), r.jumlahItem(),
                    Format.rupiah(r.totalBelanja()), Format.rupiah(r.totalDiskon()), Format.rupiah(r.totalBayar())});
        }
        return true;
    }

    private void preview() {
        if (!muatData()) {
            return;
        }
        if (data.isEmpty()) {
            UiUtil.info(this, "Tidak ada transaksi selesai pada periode tersebut");
            return;
        }
        final List<RekapPelanggan> isi = data;
        final LocalDate awal = dari;
        final LocalDate akhir = sampai;
        ReportPreviewDialog.tampilkan(this, "Rekap Penjualan", laporan.rekapHtml(isi, awal, akhir),
                "rekap-" + awal + "-sd-" + akhir, tujuan -> laporan.eksporRekapPdf(isi, awal, akhir, tujuan));
    }
}
