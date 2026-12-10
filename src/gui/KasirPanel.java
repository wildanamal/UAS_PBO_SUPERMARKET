package gui;

import exception.KasirException;
import model.BisaDicetak;
import model.ItemKeranjang;
import model.Produk;
import model.Transaksi;
import service.KasirService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class KasirPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final KasirService service;

    private final JTextField txtCari = new JTextField();
    private final JTextField txtJumlah = new JTextField("1", 5);
    private final JTextField txtBayar = new JTextField();
    private final JLabel lblTotal = new JLabel("Total Belanja: Rp0");

    private final DefaultTableModel modelProduk;
    private final JTable tblProduk;
    private final DefaultTableModel modelKeranjang;
    private final JTable tblKeranjang;

    public KasirPanel(KasirService service) {
        this.service = service;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Model & Tabel Produk
        modelProduk = new DefaultTableModel(
                new Object[]{"ID", "Nama", "Jenis", "Harga", "Stok", "Info"}, 0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblProduk = new JTable(modelProduk);
        tblProduk.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProduk.setRowHeight(24);
        tblProduk.getTableHeader().setReorderingAllowed(false);

        // Model & Tabel Keranjang
        modelKeranjang = new DefaultTableModel(
                new Object[]{"ID", "Nama", "Harga", "Jumlah", "Subtotal"}, 0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKeranjang = new JTable(modelKeranjang);
        tblKeranjang.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblKeranjang.setRowHeight(24);
        tblKeranjang.getTableHeader().setReorderingAllowed(false);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buatPanelKatalog(), buatPanelKeranjang());
        splitPane.setResizeWeight(0.54);
        splitPane.setDividerLocation(510);
        add(splitPane, BorderLayout.CENTER);
    }

    private JPanel buatPanelKatalog() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Katalog Produk"),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JPanel panelCari = new JPanel(new BorderLayout(6, 0));
        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> onCari());
        txtCari.addActionListener(e -> onCari());
        panelCari.add(new JLabel("Cari (ID / Nama):"), BorderLayout.WEST);
        panelCari.add(txtCari, BorderLayout.CENTER);
        panelCari.add(btnCari, BorderLayout.EAST);

        JPanel panelTambah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnTambah = new JButton("Tambah ke Keranjang");
        btnTambah.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTambah.addActionListener(e -> onTambah());
        panelTambah.add(new JLabel("Jumlah:"));
        panelTambah.add(txtJumlah);
        panelTambah.add(btnTambah);

        panel.add(panelCari, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblProduk), BorderLayout.CENTER);
        panel.add(panelTambah, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buatPanelKeranjang() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Keranjang & Pembayaran"),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JPanel panelAksiKeranjang = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton btnHapus = new JButton("Hapus Item");
        JButton btnKosongkan = new JButton("Kosongkan");
        btnHapus.addActionListener(e -> onHapus());
        btnKosongkan.addActionListener(e -> onKosongkan());
        panelAksiKeranjang.add(btnHapus);
        panelAksiKeranjang.add(btnKosongkan);

        JPanel panelBayar = new JPanel(new GridBagLayout());
        panelBayar.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTotal.setForeground(new Color(30, 58, 95));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panelBayar.add(lblTotal, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0.0;
        panelBayar.add(new JLabel("Uang Bayar (Rp):"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panelBayar.add(txtBayar, gbc);

        JButton btnBayar = new JButton("Bayar & Cetak Struk");
        btnBayar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnBayar.addActionListener(e -> onBayar());
        txtBayar.addActionListener(e -> onBayar());

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 4, 2, 4);
        panelBayar.add(btnBayar, gbc);

        JPanel panelBawah = new JPanel(new BorderLayout(0, 6));
        panelBawah.add(panelAksiKeranjang, BorderLayout.NORTH);
        panelBawah.add(panelBayar, BorderLayout.SOUTH);

        panel.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        panel.add(panelBawah, BorderLayout.SOUTH);
        return panel;
    }

    public void muatData() {
        muatTabelProduk(txtCari.getText());
        muatTabelKeranjang();
    }

    private void onCari() {
        muatTabelProduk(txtCari.getText());
    }

    private void muatTabelProduk(String keyword) {
        try {
            List<Produk> daftar = service.cariProduk(keyword);
            modelProduk.setRowCount(0);
            for (Produk p : daftar) {
                modelProduk.addRow(new Object[]{
                        p.getId(),
                        p.getNama(),
                        p.getJenis(),
                        String.format("Rp%,.0f", p.getHarga()),
                        p.getStok(),
                        p.getInfo()
                });
            }
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void muatTabelKeranjang() {
        modelKeranjang.setRowCount(0);
        for (ItemKeranjang item : service.getKeranjang().getDaftarItem()) {
            modelKeranjang.addRow(new Object[]{
                    item.getProduk().getId(),
                    item.getProduk().getNama(),
                    String.format("Rp%,.0f", item.getProduk().getHarga()),
                    item.getJumlah(),
                    String.format("Rp%,.0f", item.hitungSubtotal())
            });
        }
        lblTotal.setText(String.format("Total Belanja: Rp%,.0f", service.getKeranjang().hitungTotal()));
    }

    private void onTambah() {
        int baris = tblProduk.getSelectedRow();
        if (baris < 0) {
            tampilPeringatan("Pilih produk di katalog sebelah kiri terlebih dahulu.");
            return;
        }
        String teksJumlah = txtJumlah.getText().trim();
        if (teksJumlah.isEmpty()) {
            tampilPeringatan("Jumlah barang wajib diisi.");
            return;
        }

        int jumlah;
        try {
            jumlah = Integer.parseInt(teksJumlah);
        } catch (NumberFormatException ex) {
            tampilPeringatan("Jumlah harus berupa bilangan bulat yang valid.");
            return;
        }

        String idProduk = String.valueOf(modelProduk.getValueAt(baris, 0));
        try {
            service.tambahKeKeranjang(idProduk, jumlah);
            txtJumlah.setText("1");
            muatTabelKeranjang();
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void onHapus() {
        int baris = tblKeranjang.getSelectedRow();
        if (baris < 0) {
            tampilPeringatan("Pilih item di keranjang yang ingin dihapus.");
            return;
        }
        String idProduk = String.valueOf(modelKeranjang.getValueAt(baris, 0));
        try {
            service.hapusDariKeranjang(idProduk);
            muatTabelKeranjang();
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void onKosongkan() {
        service.kosongkanKeranjang();
        muatTabelKeranjang();
    }

    private void onBayar() {
        String teksBayar = txtBayar.getText().trim();
        if (teksBayar.isEmpty()) {
            tampilPeringatan("Masukkan nominal uang bayar terlebih dahulu.");
            return;
        }

        double uangBayar;
        try {
            uangBayar = Double.parseDouble(teksBayar);
        } catch (NumberFormatException ex) {
            tampilPeringatan("Nominal uang bayar harus berupa angka yang valid.");
            return;
        }

        try {
            Transaksi trx = service.checkout(uangBayar);
            BisaDicetak struk = trx;
            tampilkanStruk(struk.formatStruk());
            txtBayar.setText("");
            muatData();
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void tampilkanStruk(String isiStruk) {
        JTextArea area = new JTextArea(isiStruk);
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        area.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(380, 320));
        JOptionPane.showMessageDialog(this, scroll, "Struk Pembayaran", JOptionPane.INFORMATION_MESSAGE);
    }

    private void tampilPeringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
