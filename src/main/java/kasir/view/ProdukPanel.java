package kasir.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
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

import kasir.dao.ProdukDao;
import kasir.model.Produk;
import kasir.util.Format;
import kasir.util.ModelFactory;
import kasir.util.Validasi;

/** CRUD master Produk (D3): validasi, cek kode duplikat, pencarian. */
class ProdukPanel extends JPanel implements Refreshable {

    private final ProdukDao dao = new ProdukDao();

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"SATUAN", "TIMBANG"});
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {"SEMUA", "SATUAN", "TIMBANG"});

    private final DefaultTableModel model =
            UiUtil.modelTabel("ID", "Kode", "Nama", "Jenis", "Harga", "Stok", "Satuan");
    private final JTable tabel = new JTable(model);

    private List<Produk> data = new ArrayList<>();
    private Produk terpilih;

    ProdukPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = UiUtil.panelForm();
        form.setBorder(BorderFactory.createTitledBorder("Data Produk"));
        UiUtil.barisForm(form, 0, "Kode *", txtKode);
        UiUtil.barisForm(form, 1, "Nama *", txtNama);
        UiUtil.barisForm(form, 2, "Jenis", cmbJenis);
        UiUtil.barisForm(form, 3, "Harga (Rp / pcs atau kg) *", txtHarga);
        UiUtil.barisForm(form, 4, "Stok (pcs atau kg) *", txtStok);

        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        btnTambah.addActionListener(e -> tambah());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnBersih.addActionListener(e -> bersihkan());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersih);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(form, BorderLayout.CENTER);
        atas.add(tombol, BorderLayout.SOUTH);

        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> muatData());
        txtCari.addActionListener(e -> muatData());
        cmbFilter.addActionListener(e -> muatData());
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cari.add(new JLabel("Cari kode / nama:"));
        cari.add(txtCari);
        cari.add(new JLabel("Jenis:"));
        cari.add(cmbFilter);
        cari.add(btnCari);

        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris();
            }
        });
        UiUtil.rataKanan(tabel, 4, 5);

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        muatData();
    }

    private void muatData() {
        try {
            String filter = (String) cmbFilter.getSelectedItem();
            data = dao.cari(txtCari.getText(), "SEMUA".equals(filter) ? null : filter);
        } catch (SQLException e) {
            UiUtil.tampilkan(this, e);
            return;
        }
        model.setRowCount(0);
        for (Produk p : data) {
            model.addRow(new Object[] {p.getId(), p.getKode(), p.getNama(), p.getJenis(),
                    Format.rupiah(p.getHarga()), Format.jumlah(p.getStok()), p.getSatuan()});
        }
        terpilih = null;
    }

    private void pilihBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(baris), 0);
        for (Produk p : data) {
            if (p.getId() == id) {
                terpilih = p;
                txtKode.setText(p.getKode());
                txtNama.setText(p.getNama());
                cmbJenis.setSelectedItem(p.getJenis());
                txtHarga.setText(String.valueOf(p.getHarga()));
                txtStok.setText(Format.jumlah(p.getStok()));
                return;
            }
        }
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        cmbJenis.setSelectedIndex(0);
        txtKode.requestFocusInWindow();
    }

    private Produk dariForm(int id) throws SQLException {
        String kode = Validasi.wajibIsi(txtKode.getText(), "Kode");
        String nama = Validasi.wajibIsi(txtNama.getText(), "Nama");
        long harga = Validasi.bulat(txtHarga.getText(), "Harga");
        double stok = Validasi.angka(txtStok.getText(), "Stok");
        // model memvalidasi sisanya (harga > 0, stok >= 0, stok satuan bulat)
        Produk p = ModelFactory.produk(id, kode, nama, (String) cmbJenis.getSelectedItem(), harga, stok);
        if (dao.kodeSudahAda(p.getKode(), id)) {
            throw new IllegalArgumentException("Kode produk " + p.getKode() + " sudah dipakai");
        }
        return p;
    }

    private void tambah() {
        try {
            Produk p = dariForm(0);
            dao.simpan(p);
            UiUtil.info(this, "Produk '" + p.getNama() + "' berhasil ditambahkan");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih produk pada tabel terlebih dahulu");
            return;
        }
        try {
            Produk p = dariForm(terpilih.getId());
            dao.ubah(p);
            UiUtil.info(this, "Data produk berhasil diubah");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih produk pada tabel terlebih dahulu");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus produk '" + terpilih.getNama() + "'?")) {
            return;
        }
        try {
            dao.hapus(terpilih.getId());
            bersihkan();
            muatData();
        } catch (SQLException e) {
            UiUtil.tampilkan(this, e);
        }
    }
}
