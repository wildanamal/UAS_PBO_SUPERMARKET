package gui;

import service.KasirService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final String LAYAR_KASIR = "KASIR";
    public static final String LAYAR_PRODUK = "PRODUK";
    public static final String LAYAR_RIWAYAT = "RIWAYAT";

    private static final Color WARNA_HEADER = new Color(30, 58, 95);
    private static final Color WARNA_AKTIF = new Color(59, 130, 246);
    private static final Color WARNA_BIASA = new Color(241, 245, 249);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelUtama = new JPanel(cardLayout);

    private final KasirPanel kasirPanel;
    private final ProdukPanel produkPanel;
    private final RiwayatPanel riwayatPanel;

    private final JButton btnKasir = new JButton("Kasir");
    private final JButton btnProduk = new JButton("Kelola Produk");
    private final JButton btnRiwayat = new JButton("Riwayat Transaksi");

    public MainFrame(KasirService service) {
        setTitle("Sistem Kasir Supermarket Sederhana");
        setSize(1000, 620);
        setMinimumSize(new Dimension(880, 540));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Header Navigasi (NORTH)
        JPanel panelNav = new JPanel(new BorderLayout());
        panelNav.setBackground(WARNA_HEADER);
        panelNav.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        JLabel lblJudul = new JLabel("Sistem Kasir Supermarket");
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setFont(new Font("SansSerif", Font.BOLD, 16));
        panelNav.add(lblJudul, BorderLayout.WEST);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelTombol.setOpaque(false);

        btnKasir.setFocusPainted(false);
        btnProduk.setFocusPainted(false);
        btnRiwayat.setFocusPainted(false);

        btnKasir.addActionListener(e -> bukaLayar(LAYAR_KASIR));
        btnProduk.addActionListener(e -> bukaLayar(LAYAR_PRODUK));
        btnRiwayat.addActionListener(e -> bukaLayar(LAYAR_RIWAYAT));

        panelTombol.add(btnKasir);
        panelTombol.add(btnProduk);
        panelTombol.add(btnRiwayat);
        panelNav.add(panelTombol, BorderLayout.EAST);

        // Panel Utama CardLayout (CENTER)
        kasirPanel = new KasirPanel(service);
        produkPanel = new ProdukPanel(service);
        riwayatPanel = new RiwayatPanel(service);

        panelUtama.add(kasirPanel, LAYAR_KASIR);
        panelUtama.add(produkPanel, LAYAR_PRODUK);
        panelUtama.add(riwayatPanel, LAYAR_RIWAYAT);

        add(panelNav, BorderLayout.NORTH);
        add(panelUtama, BorderLayout.CENTER);

        bukaLayar(LAYAR_KASIR);
    }

    public void bukaLayar(String nama) {
        cardLayout.show(panelUtama, nama);
        aturGayaTombol(btnKasir, LAYAR_KASIR.equals(nama));
        aturGayaTombol(btnProduk, LAYAR_PRODUK.equals(nama));
        aturGayaTombol(btnRiwayat, LAYAR_RIWAYAT.equals(nama));

        if (LAYAR_KASIR.equals(nama)) {
            kasirPanel.muatData();
        } else if (LAYAR_PRODUK.equals(nama)) {
            produkPanel.muatData();
        } else if (LAYAR_RIWAYAT.equals(nama)) {
            riwayatPanel.muatData();
        }
    }

    private void aturGayaTombol(JButton btn, boolean aktif) {
        btn.setFont(new Font("SansSerif", aktif ? Font.BOLD : Font.PLAIN, 12));
        if (aktif) {
            btn.setBackground(WARNA_AKTIF);
            btn.setForeground(Color.WHITE);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
        } else {
            btn.setBackground(WARNA_BIASA);
            btn.setForeground(Color.DARK_GRAY);
            btn.setOpaque(true);
            btn.setBorderPainted(true);
        }
    }
}
