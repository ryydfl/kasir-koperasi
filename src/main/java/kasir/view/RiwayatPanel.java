package kasir.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import kasir.dao.PenjualanDao;
import kasir.model.Penjualan;
import kasir.model.RiwayatPenjualan;
import kasir.model.StatusPenjualan;
import kasir.service.PenjualanService;
// TODO-HARI-5: aktifkan saat ReportService di-commit
// import kasir.service.ReportService;
import kasir.util.Format;
import kasir.util.Validasi;

/** Daftar transaksi dengan filter gabungan status + rentang tanggal, bukti (L1), dan pembatalan. */
class RiwayatPanel extends JPanel implements Refreshable {

    private final PenjualanDao dao = new PenjualanDao();
    private final PenjualanService service = new PenjualanService();
    // TODO-HARI-5: aktifkan saat ReportService di-commit
    // private final ReportService laporan = new ReportService();

    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[] {"SEMUA", "SELESAI", "BATAL"});
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final JTextField txtCari = new JTextField(14);

    private final DefaultTableModel model =
            UiUtil.modelTabel("No. Transaksi", "Tanggal", "Pelanggan", "Kasir", "Total", "Diskon", "Total Bayar", "Status");
    private final JTable tabel = new JTable(model);
    private final JLabel lblRingkas = new JLabel(" ");

    private List<RiwayatPenjualan> data = new ArrayList<>();

    RiwayatPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnCari = new JButton("Tampilkan");
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filter.setBorder(BorderFactory.createTitledBorder("Filter"));
        filter.add(new JLabel("Status:"));
        filter.add(cmbStatus);
        filter.add(new JLabel("Dari (yyyy-MM-dd):"));
        filter.add(txtDari);
        filter.add(new JLabel("Sampai:"));
        filter.add(txtSampai);
        filter.add(new JLabel("No / pelanggan:"));
        filter.add(txtCari);
        filter.add(btnCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiUtil.rataKanan(tabel, 4, 5, 6);

        // TODO-HARI-5: aktifkan saat ReportPreviewDialog dan ReportService di-commit
        // JButton btnBukti = new JButton("Lihat Bukti / Cetak");
        JButton btnBatal = new JButton("Batalkan Transaksi");
        // btnBukti.addActionListener(e -> lihatBukti());
        btnBatal.addActionListener(e -> batalkan());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(lblRingkas);
        // tombol.add(btnBukti);
        tombol.add(btnBatal);

        add(filter, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);

        LocalDate hariIni = LocalDate.now();
        txtDari.setText(hariIni.withDayOfMonth(1).toString());
        txtSampai.setText(hariIni.toString());
    }

    @Override
    public void refresh() {
        muatData();
    }

    private void muatData() {
        try {
            LocalDate dari = Validasi.tanggal(txtDari.getText(), "Tanggal awal");
            LocalDate sampai = Validasi.tanggal(txtSampai.getText(), "Tanggal akhir");
            if (dari.isAfter(sampai)) {
                throw new IllegalArgumentException("Tanggal awal tidak boleh setelah tanggal akhir");
            }
            data = dao.cariRiwayat((String) cmbStatus.getSelectedItem(), dari, sampai, txtCari.getText());
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
            return;
        }
        model.setRowCount(0);
        long jumlahBayar = 0;
        for (RiwayatPenjualan r : data) {
            model.addRow(new Object[] {r.nomor(), Format.tanggalWaktu(r.tanggal()), r.pelanggan(), r.petugas(),
                    Format.rupiah(r.total()), Format.rupiah(r.diskon()), Format.rupiah(r.totalBayar()),
                    r.status()});
            if (r.status() == StatusPenjualan.SELESAI) {
                jumlahBayar += r.totalBayar();
            }
        }
        lblRingkas.setText(data.size() + " transaksi | Pendapatan (selesai): " + Format.rupiah(jumlahBayar) + "   ");
    }

    private String nomorTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            UiUtil.peringatan(this, "Pilih transaksi pada tabel terlebih dahulu");
            return null;
        }
        return (String) model.getValueAt(baris, 0);
    }

    // TODO-HARI-5: aktifkan saat ReportService dan ReportPreviewDialog di-commit
    // private void lihatBukti() {
    //     String nomor = nomorTerpilih();
    //     if (nomor == null) {
    //         return;
    //     }
    //     try {
    //         Penjualan p = dao.cariByNomor(nomor);
    //         if (p == null) {
    //             UiUtil.peringatan(this, "Transaksi tidak ditemukan");
    //             return;
    //         }
    //         ReportPreviewDialog.tampilkan(this, "Bukti " + nomor, laporan.buktiHtml(p), nomor,
    //                 tujuan -> laporan.eksporBuktiPdf(p, tujuan));
    //     } catch (SQLException e) {
    //         UiUtil.tampilkan(this, e);
    //     }
    // }

    private void batalkan() {
        String nomor = nomorTerpilih();
        if (nomor == null) {
            return;
        }
        if (!UiUtil.konfirmasi(this, "Batalkan transaksi " + nomor + "?\nStok produk akan dikembalikan.")) {
            return;
        }
        try {
            service.batalkan(nomor);
            UiUtil.info(this, "Transaksi " + nomor + " dibatalkan dan stok dikembalikan");
            muatData();
        } catch (SQLException e) {
            UiUtil.tampilkan(this, e);
        } catch (RuntimeException e) {
            UiUtil.tampilkan(this, e);
        }
    }
}
