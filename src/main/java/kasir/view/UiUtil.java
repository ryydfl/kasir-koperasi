package kasir.view;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import kasir.service.AturanBisnisException;
import kasir.util.PesanError;

/** Helper kecil untuk tampilan: dialog pesan, model tabel, tata letak form. */
final class UiUtil {

    private UiUtil() {
    }

    static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    static void peringatan(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Validasi", JOptionPane.WARNING_MESSAGE);
    }

    static void error(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    static boolean konfirmasi(Component induk, String pesan) {
        return JOptionPane.showConfirmDialog(induk, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Menampilkan exception dengan pesan yang ramah (Q1). */
    static void tampilkan(Component induk, Exception e) {
        if (e instanceof IllegalArgumentException || e instanceof AturanBisnisException) {
            peringatan(induk, e.getMessage());
        } else if (e instanceof SQLException sql) {
            error(induk, PesanError.ramah(sql));
        } else {
            error(induk, "Terjadi kesalahan: " + e.getMessage());
        }
    }

    static DefaultTableModel modelTabel(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int baris, int kolomIdx) {
                return false;
            }
        };
    }

    static void rataKanan(JTable tabel, int... kolom) {
        DefaultTableCellRenderer kanan = new DefaultTableCellRenderer();
        kanan.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int k : kolom) {
            tabel.getColumnModel().getColumn(k).setCellRenderer(kanan);
        }
    }

    /** Menambah satu baris "label : komponen" pada panel ber-GridBagLayout. */
    static void barisForm(JPanel panel, int baris, String label, JComponent komponen) {
        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = baris;
        kiri.anchor = GridBagConstraints.WEST;
        kiri.insets = new Insets(3, 6, 3, 6);
        panel.add(new JLabel(label), kiri);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = baris;
        kanan.weightx = 1;
        kanan.fill = GridBagConstraints.HORIZONTAL;
        kanan.insets = new Insets(3, 6, 3, 6);
        panel.add(komponen, kanan);
    }

    static JPanel panelForm() {
        return new JPanel(new GridBagLayout());
    }
}
