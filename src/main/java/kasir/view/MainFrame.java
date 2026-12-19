package kasir.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;

import kasir.util.Session;

/** Menu utama: menu bar di atas, panel isi berganti dengan CardLayout. */
public class MainFrame extends JFrame {

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final Map<String, JPanel> halaman = new LinkedHashMap<>();

    public MainFrame() {
        super("Kasir Koperasi Mahasiswa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // TODO-HARI-4: aktifkan saat KasirPanel dan RiwayatPanel di-commit
        // daftarkan("kasir", new KasirPanel());
        // daftarkan("riwayat", new RiwayatPanel());
        daftarkan("pelanggan", new PelangganPanel());
        // TODO-HARI-3: aktifkan saat ProdukPanel di-commit
        // daftarkan("produk", new ProdukPanel());
        // TODO-HARI-5: aktifkan saat RekapPanel di-commit
        // daftarkan("rekap", new RekapPanel());

        JMenuBar bar = new JMenuBar();
        // TODO-HARI-4: aktifkan saat KasirPanel dan RiwayatPanel di-commit
        // JMenu transaksi = new JMenu("Transaksi");
        // transaksi.add(menu("Kasir (Penjualan Baru)", "kasir"));
        // transaksi.add(menu("Riwayat Transaksi", "riwayat"));
        JMenu master = new JMenu("Master Data");
        master.add(menu("Data Pelanggan", "pelanggan"));
        // TODO-HARI-3: aktifkan saat ProdukPanel di-commit
        // master.add(menu("Data Produk", "produk"));
        // TODO-HARI-5: aktifkan saat RekapPanel di-commit
        // JMenu laporan = new JMenu("Laporan");
        // laporan.add(menu("Rekap Penjualan per Periode", "rekap"));
        JMenu akun = new JMenu("Akun");
        JMenuItem keluar = new JMenuItem("Logout");
        keluar.addActionListener(e -> logout());
        akun.add(keluar);
        // bar.add(transaksi);
        bar.add(master);
        // bar.add(laporan);
        bar.add(akun);
        setJMenuBar(bar);

        JLabel status = new JLabel("  Petugas: " + Session.getPetugas().getNama()
                + " (" + Session.getPetugas().getUsername() + ")");
        status.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        add(isi, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setMinimumSize(new Dimension(980, 640));
        setSize(1100, 700);
        setLocationRelativeTo(null);
        // TODO-HARI-4: aktifkan kembali saat KasirPanel di-commit
        // tampilkan("kasir");
    }

    private void daftarkan(String nama, JPanel panel) {
        halaman.put(nama, panel);
        isi.add(panel, nama);
    }

    private JMenuItem menu(String teks, String nama) {
        JMenuItem item = new JMenuItem(teks);
        item.addActionListener(e -> tampilkan(nama));
        return item;
    }

    private void tampilkan(String nama) {
        JPanel panel = halaman.get(nama);
        if (panel instanceof Refreshable r) {
            r.refresh();
        }
        kartu.show(isi, nama);
    }

    private void logout() {
        if (UiUtil.konfirmasi(this, "Keluar dari akun ini?")) {
            Session.setPetugas(null);
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
