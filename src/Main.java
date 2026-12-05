import exception.KasirException;
import gui.MainFrame;
import service.KasirService;
import storage.MysqlPenyimpanan;
import storage.PenyimpananData;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Gunakan Look and Feel default Swing apabila tidak tersedia.
        }

        SwingUtilities.invokeLater(() -> {
            try {
                // Dependency Injection (DIP): KasirService menerima interface PenyimpananData
                PenyimpananData storage = new MysqlPenyimpanan();
                KasirService service = new KasirService(storage);

                MainFrame frame = new MainFrame(service);
                frame.setVisible(true);
            } catch (KasirException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Gagal menjalankan aplikasi karena koneksi database bermasalah:\n\n"
                                + e.getMessage() + "\n\n"
                                + "Pastikan MySQL 8.4 berjalan dan environment variable DB_URL, DB_USER, DB_PASS sesuai.",
                        "Kesalahan Koneksi MySQL",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });
    }
}
