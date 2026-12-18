package gui;

import exception.KasirException;
import model.Produk;
import model.ProdukKedaluwarsa;
import model.ProdukUmum;
import service.KasirService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ProdukPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final KasirService service;

    private final JTextField txtId = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Umum", "Kedaluwarsa"});
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JTextField txtTglExp = new JTextField();

    private final DefaultTableModel modelProduk;
    private final JTable tblProduk;
    private final JButton btnSimpan = new JButton("Tambah Produk");
    private List<Produk> daftarProduk = new ArrayList<>();
    private String idProdukTerpilih = null;

    public ProdukPanel(KasirService service) {
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Form Input 2 Kolom
        JPanel panelAtas = new JPanel(new BorderLayout(8, 8));
        panelAtas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Form Kelola Produk & Stok"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));

        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId.setEditable(false);
        txtId.setBackground(new Color(241, 245, 249));
        txtId.setToolTipText("ID dibuat otomatis secara berurutan saat menambah produk baru");

        txtTglExp.setToolTipText("Format: YYYY-MM-DD (contoh: 2026-12-31)");
        txtTglExp.setEnabled(false);
        cmbJenis.addActionListener(e -> perbaruiStatusTanggal());

        // Baris 0: ID | Nama
        tambahField(panelForm, gbc, 0, 0, "ID Produk (Otomatis):", txtId);
        tambahField(panelForm, gbc, 2, 0, "Nama Produk:", txtNama);

        // Baris 1: Jenis | Tgl Kedaluwarsa
        tambahField(panelForm, gbc, 0, 1, "Jenis Produk:", cmbJenis);
        tambahField(panelForm, gbc, 2, 1, "Tgl Kedaluwarsa (YYYY-MM-DD):", txtTglExp);

        // Baris 2: Harga | Stok
        tambahField(panelForm, gbc, 0, 2, "Harga (Rp):", txtHarga);
        tambahField(panelForm, gbc, 2, 2, "Stok:", txtStok);

        // Baris Tombol
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnTambahStok = new JButton("Tambah Stok");
        JButton btnHapus = new JButton("Hapus Produk");
        JButton btnReset = new JButton("Produk Baru / Reset");

        btnSimpan.addActionListener(e -> onSimpan());
        btnTambahStok.addActionListener(e -> onTambahStok());
        btnHapus.addActionListener(e -> onHapus());
        btnReset.addActionListener(e -> resetForm());

        panelTombol.add(btnSimpan);
        panelTombol.add(btnTambahStok);
        panelTombol.add(btnHapus);
        panelTombol.add(btnReset);

        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        // Tabel Daftar Produk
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

        tblProduk.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariBarisTerpilih();
            }
        });

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBorder(BorderFactory.createTitledBorder("Daftar Produk"));
        panelTabel.add(new JScrollPane(tblProduk), BorderLayout.CENTER);

        add(panelAtas, BorderLayout.NORTH);
        add(panelTabel, BorderLayout.CENTER);
    }

    private void tambahField(
            JPanel panel,
            GridBagConstraints gbc,
            int col,
            int row,
            String label,
            java.awt.Component comp
    ) {
        gbc.gridx = col;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = col + 1;
        gbc.weightx = 0.5;
        panel.add(comp, gbc);
    }

    private void perbaruiStatusTanggal() {
        boolean kedaluwarsa = "Kedaluwarsa".equals(cmbJenis.getSelectedItem());
        txtTglExp.setEnabled(kedaluwarsa);
        if (!kedaluwarsa) {
            txtTglExp.setText("");
        }
    }

    public void muatData() {
        try {
            daftarProduk = service.getSemuaProduk();
            modelProduk.setRowCount(0);
            for (Produk p : daftarProduk) {
                modelProduk.addRow(new Object[]{
                        p.getId(),
                        p.getNama(),
                        p.getJenis(),
                        String.format("Rp%,.0f", p.getHarga()),
                        p.getStok(),
                        p.getInfo()
                });
            }
            if (idProdukTerpilih == null) {
                perbaruiPreviewIdBaru();
            }
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void perbaruiPreviewIdBaru() {
        try {
            txtId.setText(service.buatIdProdukBerikutnya() + " (Otomatis)");
        } catch (KasirException ex) {
            txtId.setText("(Otomatis)");
        }
    }

    private void isiFormDariBarisTerpilih() {
        int baris = tblProduk.getSelectedRow();
        if (baris < 0 || baris >= daftarProduk.size()) {
            return;
        }
        Produk p = daftarProduk.get(baris);
        idProdukTerpilih = p.getId();
        txtId.setText(p.getId());
        btnSimpan.setText("Simpan Perubahan");
        txtNama.setText(p.getNama());
        txtHarga.setText(p.getHarga() == Math.floor(p.getHarga())
                ? String.format("%.0f", p.getHarga())
                : String.valueOf(p.getHarga()));
        txtStok.setText(String.valueOf(p.getStok()));

        if (p instanceof ProdukKedaluwarsa pk) {
            cmbJenis.setSelectedItem("Kedaluwarsa");
            txtTglExp.setEnabled(true);
            txtTglExp.setText(pk.getTanggalKedaluwarsa().toString());
        } else {
            cmbJenis.setSelectedItem("Umum");
            txtTglExp.setEnabled(false);
            txtTglExp.setText("");
        }
    }

    private void onSimpan() {
        String nama = txtNama.getText().trim();
        String teksHarga = txtHarga.getText().trim();
        String teksStok = txtStok.getText().trim();

        if (nama.isEmpty() || teksHarga.isEmpty() || teksStok.isEmpty()) {
            tampilPeringatan("Nama, Harga, dan Stok wajib diisi.");
            return;
        }

        double harga;
        int stok;
        try {
            harga = Double.parseDouble(teksHarga);
            stok = Integer.parseInt(teksStok);
        } catch (NumberFormatException ex) {
            tampilPeringatan("Harga harus berupa angka dan Stok harus berupa bilangan bulat.");
            return;
        }

        try {
            boolean modeTambah = (idProdukTerpilih == null);
            String id = modeTambah ? service.buatIdProdukBerikutnya() : idProdukTerpilih;

            Produk produk;
            if ("Kedaluwarsa".equals(cmbJenis.getSelectedItem())) {
                String teksTgl = txtTglExp.getText().trim();
                if (teksTgl.isEmpty()) {
                    tampilPeringatan("Tanggal kedaluwarsa wajib diisi (format YYYY-MM-DD).");
                    return;
                }
                LocalDate tglExp;
                try {
                    tglExp = LocalDate.parse(teksTgl);
                } catch (DateTimeParseException ex) {
                    tampilPeringatan("Format tanggal kedaluwarsa tidak valid. Gunakan YYYY-MM-DD (contoh: 2026-12-31).");
                    return;
                }
                produk = new ProdukKedaluwarsa(id, nama, harga, stok, tglExp);
            } else {
                produk = new ProdukUmum(id, nama, harga, stok);
            }

            service.simpanProduk(produk);
            String aksi = modeTambah ? "ditambahkan" : "diperbarui";
            JOptionPane.showMessageDialog(
                    this,
                    "Produk '" + produk.getNama() + "' (ID: " + produk.getId() + ") berhasil " + aksi + "."
            );
            resetForm();
            muatData();
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void onTambahStok() {
        if (idProdukTerpilih == null) {
            tampilPeringatan("Pilih produk dari tabel terlebih dahulu.");
            return;
        }
        String id = idProdukTerpilih;

        String input = JOptionPane.showInputDialog(
                this,
                "Masukkan jumlah stok yang akan ditambahkan untuk produk '" + id + "':",
                "Tambah Stok",
                JOptionPane.QUESTION_MESSAGE
        );
        if (input == null) {
            return;
        }

        int tambahan;
        try {
            tambahan = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            tampilPeringatan("Jumlah tambahan stok harus berupa bilangan bulat.");
            return;
        }

        try {
            service.tambahStok(id, tambahan);
            JOptionPane.showMessageDialog(this, "Stok produk '" + id + "' berhasil ditambahkan.");
            resetForm();
            muatData();
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void onHapus() {
        if (idProdukTerpilih == null) {
            tampilPeringatan("Pilih produk dari tabel yang ingin dihapus terlebih dahulu.");
            return;
        }
        String id = idProdukTerpilih;

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus produk '" + id + "'?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.hapusProduk(id);
            JOptionPane.showMessageDialog(this, "Produk '" + id + "' berhasil dihapus.");
            resetForm();
            muatData();
        } catch (KasirException ex) {
            tampilPeringatan(ex.getMessage());
        }
    }

    private void resetForm() {
        idProdukTerpilih = null;
        btnSimpan.setText("Tambah Produk");
        txtNama.setText("");
        cmbJenis.setSelectedItem("Umum");
        txtHarga.setText("");
        txtStok.setText("");
        txtTglExp.setText("");
        txtTglExp.setEnabled(false);
        tblProduk.clearSelection();
        perbaruiPreviewIdBaru();
    }

    private void tampilPeringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }
}
