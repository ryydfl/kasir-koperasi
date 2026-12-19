package kasir.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import kasir.dao.PetugasDao;
import kasir.model.Petugas;
import kasir.util.Session;
import kasir.util.Validasi;

public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);
    private final PetugasDao petugasDao = new PetugasDao();

    public LoginFrame() {
        super("Login - Kasir Koperasi Mahasiswa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel judul = new JLabel("KASIR KOPERASI MAHASISWA", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));
        JLabel sub = new JLabel("Silakan login sebagai petugas", SwingConstants.CENTER);

        JPanel atas = new JPanel(new BorderLayout(0, 4));
        atas.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        atas.add(judul, BorderLayout.CENTER);
        atas.add(sub, BorderLayout.SOUTH);

        JPanel form = UiUtil.panelForm();
        form.setBorder(BorderFactory.createEmptyBorder(4, 16, 4, 16));
        UiUtil.barisForm(form, 0, "Username", txtUsername);
        UiUtil.barisForm(form, 1, "Password", txtPassword);

        JButton btnLogin = new JButton("Login");
        JButton btnKeluar = new JButton("Keluar");
        btnLogin.addActionListener(e -> login());
        btnKeluar.addActionListener(e -> System.exit(0));
        txtPassword.addActionListener(e -> login());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        getRootPane().setDefaultButton(btnLogin);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bawah.setBorder(BorderFactory.createEmptyBorder(4, 0, 12, 0));
        bawah.add(btnLogin);
        bawah.add(btnKeluar);

        add(atas, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void login() {
        try {
            String username = Validasi.wajibIsi(txtUsername.getText(), "Username");
            String password = Validasi.wajibIsi(new String(txtPassword.getPassword()), "Password");
            Petugas petugas = petugasDao.login(username, password);
            if (petugas == null) {
                UiUtil.peringatan(this, "Username atau password salah");
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
                return;
            }
            Session.setPetugas(petugas);
            new MainFrame().setVisible(true);
            dispose();
        } catch (IllegalArgumentException | SQLException e) {
            UiUtil.tampilkan(this, e);
        } catch (IllegalStateException e) {
            // db.properties tidak ada / tidak terbaca
            UiUtil.error(this, e.getMessage());
        }
    }
}
