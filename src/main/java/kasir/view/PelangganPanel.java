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

import kasir.dao.PelangganDao;
import kasir.model.AnggotaKoperasi;
import kasir.model.Pelanggan;
import kasir.model.PelangganUmum;
import kasir.util.Format;
import kasir.util.Validasi;

/** CRUD master Pelanggan (D3): validasi, cek NIM duplikat, pencarian. */
class PelangganPanel extends JPanel implements Refreshable {

    private final PelangganDao dao = new PelangganDao();

    private final JTextField txtNama = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[] {"UMUM", "ANGGOTA"});
    private final JTextField txtNim = new JTextField();
    private final JTextField txtProdi = new JTextField();
    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[] {"SEMUA", "UMUM", "ANGGOTA"});

    private final DefaultTableModel model =
            UiUtil.modelTabel("ID", "Nama", "No HP", "Jenis", "NIM", "Prodi", "Diskon");
    private final JTable tabel = new JTable(model);

    private List<Pelanggan> data = new ArrayList<>();
    private Pelanggan terpilih;

    PelangganPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = UiUtil.panelForm();
        form.setBorder(BorderFactory.createTitledBorder("Data Pelanggan"));
        UiUtil.barisForm(form, 0, "Nama *", txtNama);
        UiUtil.barisForm(form, 1, "No HP", txtHp);
        UiUtil.barisForm(form, 2, "Jenis", cmbJenis);
        UiUtil.barisForm(form, 3, "NIM (anggota)", txtNim);
        UiUtil.barisForm(form, 4, "Prodi (anggota)", txtProdi);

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
        cari.add(new JLabel("Cari nama / NIM:"));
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
        cmbJenis.addActionListener(e -> aturKolomAnggota());

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(cari, BorderLayout.NORTH);
        tengah.add(new JScrollPane(tabel), BorderLayout.CENTER);

        add(atas, BorderLayout.NORTH);
        add(tengah, BorderLayout.CENTER);
        aturKolomAnggota();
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
        for (Pelanggan p : data) {
            model.addRow(new Object[] {p.getId(), p.getNama(), p.getNoHp(), p.getJenis(),
                    p.getNim() == null ? "" : p.getNim(), p.getProdi() == null ? "" : p.getProdi(),
                    Format.persen(p.getDiskonPersen())});
        }
        terpilih = null;
    }

    private void pilihBaris() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        int id = (Integer) model.getValueAt(tabel.convertRowIndexToModel(baris), 0);
        for (Pelanggan p : data) {
            if (p.getId() == id) {
                terpilih = p;
                txtNama.setText(p.getNama());
                txtHp.setText(p.getNoHp());
                cmbJenis.setSelectedItem(p.getJenis());
                txtNim.setText(p.getNim() == null ? "" : p.getNim());
                txtProdi.setText(p.getProdi() == null ? "" : p.getProdi());
                return;
            }
        }
    }

    private void aturKolomAnggota() {
        boolean anggota = "ANGGOTA".equals(cmbJenis.getSelectedItem());
        txtNim.setEnabled(anggota);
        txtProdi.setEnabled(anggota);
        if (!anggota) {
            txtNim.setText("");
            txtProdi.setText("");
        }
    }

    private void bersihkan() {
        terpilih = null;
        tabel.clearSelection();
        txtNama.setText("");
        txtHp.setText("");
        txtNim.setText("");
        txtProdi.setText("");
        cmbJenis.setSelectedIndex(0);
        txtNama.requestFocusInWindow();
    }

    /** Membangun objek dari form; setter model melempar IllegalArgumentException bila tidak sah. */
    private Pelanggan dariForm(int id) throws SQLException {
        String nama = Validasi.wajibIsi(txtNama.getText(), "Nama");
        if ("ANGGOTA".equals(cmbJenis.getSelectedItem())) {
            AnggotaKoperasi a = new AnggotaKoperasi(id, nama, txtHp.getText(), txtNim.getText(), txtProdi.getText());
            if (dao.nimSudahAda(a.getNim(), id)) {
                throw new IllegalArgumentException("NIM " + a.getNim() + " sudah terdaftar");
            }
            return a;
        }
        return new PelangganUmum(id, nama, txtHp.getText());
    }

    private void tambah() {
        try {
            Pelanggan p = dariForm(0);
            dao.simpan(p);
            UiUtil.info(this, "Pelanggan '" + p.getNama() + "' berhasil ditambahkan");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
        }
    }

    private void ubah() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih pelanggan pada tabel terlebih dahulu");
            return;
        }
        try {
            Pelanggan p = dariForm(terpilih.getId());
            dao.ubah(p);
            UiUtil.info(this, "Data pelanggan berhasil diubah");
            bersihkan();
            muatData();
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
        }
    }

    private void hapus() {
        if (terpilih == null) {
            UiUtil.peringatan(this, "Pilih pelanggan pada tabel terlebih dahulu");
            return;
        }
        if (!UiUtil.konfirmasi(this, "Hapus pelanggan '" + terpilih.getNama() + "'?")) {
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
