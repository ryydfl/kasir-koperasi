package kasir;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import kasir.view.LoginFrame;

/**
 * Titik masuk aplikasi.
 *   GUI    : mvn exec:java   atau   java -jar target/kasir-koperasi-1.0.0.jar
 *   Konsol : tambahkan argumen --demo (contoh polymorphism tanpa database)
 */
public class Main {

    public static void main(String[] args) {
        if (args.length > 0 && "--demo".equals(args[0])) {
            DemoPolimorfisme.jalankan();
            return;
        }
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // tetap pakai tampilan bawaan
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
