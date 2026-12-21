package kasir.view;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import kasir.dao.PelangganDao;
import kasir.dao.PenjualanDao;
import kasir.dao.ProdukDao;
import kasir.model.DetailPenjualan;
import kasir.model.Pelanggan;
import kasir.model.Penjualan;
import kasir.model.Produk;
import kasir.service.PenjualanService;
// TODO-HARI-5: aktifkan saat ReportService di-commit
// import kasir.service.ReportService;
import kasir.util.Format;
import kasir.util.Session;
import kasir.util.Validasi;

/** Form transaksi master-detail: pilih pelanggan, tambah produk ke keranjang, simpan. */
class KasirPanel extends JPanel implements Refreshable {

    private final PelangganDao pelangganDao = new PelangganDao();
    private final ProdukDao produkDao = new ProdukDao();
    private final PenjualanDao penjualanDao = new PenjualanDao();
    private final PenjualanService service = new PenjualanService();
    // TODO-HARI-5: aktifkan saat ReportService di-commit
    // private final ReportService laporan = new ReportService();

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Produk> cmbProduk = new JComboBox<>();
    private final JTextField txtJumlah = new JTextField(6);
    private final JLabel lblSatuan = new JLabel("pcs");
    private final JLabel lblTanggal = new JLabel();
    private final JLabel lblTotal = new JLabel("Rp0");
    private final JLabel lblDiskon = new JLabel("Rp0");
    private final JLabel lblBayar = new JLabel("Rp0");

    private final DefaultTableModel model =
            UiUtil.modelTabel("No", "Kode", "Nama", "Harga", "Jumlah", "Subtotal");
    private final JTable tabel = new JTable(model);

    private Penjualan draft = new Penjualan();
    private boolean memuat;

    KasirPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---- header transaksi ----
        JPanel header = UiUtil.panelForm();
        header.setBorder(BorderFactory.createTitledBorder("Transaksi Penjualan"));
        UiUtil.barisForm(header, 0, "Kasir", new JLabel(Session.getPetugas() == null
                ? "-" : Session.getPetugas().getNama()));
        UiUtil.barisForm(header, 1, "Tanggal", lblTanggal);
        UiUtil.barisForm(header, 2, "Pelanggan", cmbPelanggan);

        cmbPelanggan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                    boolean dipilih, boolean fokus) {
                super.getListCellRendererComponent(list, nilai, indeks, dipilih, fokus);
                if (nilai instanceof Pelanggan p) {
                    setText(p.getNama() + "  [" + p.getJenis() + ", diskon " + Format.persen(p.getDiskonPersen()) + "]");
                }
                return this;
            }
        });
        cmbProduk.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object nilai, int indeks,
                    boolean dipilih, boolean fokus) {
                super.getListCellRendererComponent(list, nilai, indeks, dipilih, fokus);
                if (nilai instanceof Produk p) {
                    setText(p.getKode() + " - " + p.getNama() + "  | " + Format.rupiah(p.getHarga())
                            + "/" + p.getSatuan() + "  | stok " + Format.jumlah(p.getStok()));
                }
                return this;
            }
        });
        cmbPelanggan.addActionListener(e -> gantiPelanggan());
        cmbProduk.addActionListener(e -> {
            Produk p = (Produk) cmbProduk.getSelectedItem();
            lblSatuan.setText(p == null ? "" : p.getSatuan());
        });

        // ---- baris tambah produk ----
        JButton btnTambah = new JButton("Tambah ke Keranjang");
        btnTambah.addActionListener(e -> tambahItem());
        txtJumlah.addActionListener(e -> tambahItem());
        JPanel tambah = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tambah.setBorder(BorderFactory.createTitledBorder("Tambah Produk"));
        tambah.add(new JLabel("Produk:"));
        tambah.add(cmbProduk);
        tambah.add(new JLabel("Jumlah:"));
        tambah.add(txtJumlah);
        tambah.add(lblSatuan);
        tambah.add(btnTambah);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(header, BorderLayout.NORTH);
        atas.add(tambah, BorderLayout.SOUTH);

        // ---- keranjang ----
        UiUtil.rataKanan(tabel, 3, 4, 5);
        JPanel tengah = new JPanel(new BorderLayout());
        tengah.setBorder(BorderFactory.createTitledBorder("Keranjang"));
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        // ---- total dan tombol ----
        Font besar = lblBayar.getFont().deriveFont(Font.BOLD, 18f);
        lblBayar.setFont(besar);
        JPanel total = UiUtil.panelForm();
        UiUtil.barisForm(total, 0, "Total", lblTotal);
        UiUtil.barisForm(total, 1, "Diskon", lblDiskon);
        UiUtil.barisForm(total, 2, "Total Bayar", lblBayar);

        JButton btnHapusItem = new JButton("Hapus Item Terpilih");
        JButton btnKosongkan = new JButton("Kosongkan");
        JButton btnSimpan = new JButton("Simpan Transaksi");
        btnHapusItem.addActionListener(e -> hapusItem());
        btnKosongkan.addActionListener(e -> mulaiBaru());
        btnSimpan.addActionListener(e -> simpan());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnHapusItem);
        tombol.add(btnKosongkan);
        tombol.add(btnSimpan);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(total, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        muatPilihan();
        mulaiBaru();
    }

    private void muatPilihan() {
        memuat = true;
        try {
            List<Pelanggan> pelanggan = pelangganDao.cariSemua();
            List<Produk> produk = produkDao.cariSemua();
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : pelanggan) {
                cmbPelanggan.addItem(p);
            }
            cmbProduk.removeAllItems();
            for (Produk p : produk) {
                cmbProduk.addItem(p);
            }
        } catch (SQLException e) {
            UiUtil.tampilkan(this, e);
        } finally {
            memuat = false;
        }
    }

    private void mulaiBaru() {
        draft = new Penjualan();
        draft.setPetugas(Session.getPetugas());
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (p != null) {
            draft.setPelanggan(p);
        }
        lblTanggal.setText(Format.tanggalWaktu(draft.getTanggal()));
        txtJumlah.setText("");
        refreshKeranjang();
    }

    private void gantiPelanggan() {
        if (memuat) {
            return;
        }
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (p != null) {
            draft.setPelanggan(p);
            refreshTotal();
        }
    }

    private void tambahItem() {
        try {
            Produk produk = (Produk) cmbProduk.getSelectedItem();
            if (produk == null) {
                throw new IllegalArgumentException("Pilih produk terlebih dahulu");
            }
            double jumlah = Validasi.angka(txtJumlah.getText(), "Jumlah");
            produk.validasiJumlah(jumlah);

            double sudahAda = 0;
            for (DetailPenjualan d : draft.getDetail()) {
                if (d.getProduk().getId() == produk.getId()) {
                    sudahAda = d.getJumlah();
                }
            }
            if (sudahAda + jumlah > produk.getStok()) {
                throw new IllegalArgumentException("Stok " + produk.getNama() + " tidak cukup (tersedia "
                        + Format.jumlah(produk.getStok()) + " " + produk.getSatuan() + ")");
            }
            draft.tambahDetail(produk, jumlah);
            txtJumlah.setText("");
            refreshKeranjang();
            txtJumlah.requestFocusInWindow();
        } catch (IllegalArgumentException e) {
            UiUtil.tampilkan(this, e);
        }
    }

    private void hapusItem() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            UiUtil.peringatan(this, "Pilih item pada keranjang terlebih dahulu");
            return;
        }
        draft.hapusDetail(baris);
        refreshKeranjang();
    }

    private void refreshKeranjang() {
        model.setRowCount(0);
        int no = 1;
        for (DetailPenjualan d : draft.getDetail()) {
            model.addRow(new Object[] {no++, d.getProduk().getKode(), d.getProduk().getNama(),
                    Format.rupiah(d.getHargaSatuan()),
                    Format.jumlah(d.getJumlah()) + " " + d.getProduk().getSatuan(),
                    Format.rupiah(d.getSubtotal())});
        }
        refreshTotal();
    }

    private void refreshTotal() {
        lblTotal.setText(Format.rupiah(draft.getTotal()));
        lblDiskon.setText(Format.rupiah(draft.getDiskon()) + " (" + Format.persen(draft.getDiskonPersen()) + ")");
        lblBayar.setText(Format.rupiah(draft.getTotalBayar()));
    }

    private void simpan() {
        try {
            service.simpan(draft);   // validasi aturan bisnis + transaksi JDBC
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
            return;
        } catch (RuntimeException e) {
            UiUtil.tampilkan(this, e);   // AturanBisnisException dan lainnya
            return;
        }

        // TODO-HARI-5: aktifkan saat ReportPreviewDialog dan ReportService di-commit
        // String nomor = draft.getNomor();
        // int pilihan = JOptionPane.showConfirmDialog(this,
        //         "Transaksi " + nomor + " berhasil disimpan.\nTotal bayar: "
        //                 + Format.rupiah(draft.getTotalBayar()) + "\n\nTampilkan bukti transaksi?",
        //         "Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        muatPilihan();      // stok produk sudah berubah
        mulaiBaru();
        // if (pilihan == JOptionPane.YES_OPTION) {
        //     tampilkanBukti(nomor);
        // }
    }

    // TODO-HARI-5: aktifkan saat ReportService dan ReportPreviewDialog di-commit
    // private void tampilkanBukti(String nomor) {
    //     try {
    //         Penjualan p = penjualanDao.cariByNomor(nomor);
    //         ReportPreviewDialog.tampilkan(this, "Bukti " + nomor, laporan.buktiHtml(p), nomor,
    //                 tujuan -> laporan.eksporBuktiPdf(p, tujuan));
    //     } catch (SQLException e) {
    //         UiUtil.tampilkan(this, e);
    //     }
    // }
}
