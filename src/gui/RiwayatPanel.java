package gui;

import exception.KasirException;
import model.Transaksi;
import service.KasirService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RiwayatPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final KasirService service;

    private final DefaultTableModel modelRiwayat;
    private final JTable tblRiwayat;
    private final JTextArea areaStruk = new JTextArea();
    private List<Transaksi> daftarTransaksi = new ArrayList<>();

    public RiwayatPanel(KasirService service) {
        this.service = service;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Panel Kiri: Tombol Refresh & Tabel Riwayat
        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));
        panelKiri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Daftar Riwayat Transaksi"),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> muatData());
        panelAtas.add(btnRefresh);

        modelRiwayat = new DefaultTableModel(
                new Object[]{"No. Trx", "Tanggal", "Total", "Bayar", "Kembalian"}, 0
        ) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRiwayat = new JTable(modelRiwayat);
        tblRiwayat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRiwayat.setRowHeight(24);
        tblRiwayat.getTableHeader().setReorderingAllowed(false);

        tblRiwayat.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                tampilkanStrukTerpilih();
            }
        });

        panelKiri.add(panelAtas, BorderLayout.NORTH);
        panelKiri.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);

        // Panel Kanan: Area Struk
        JPanel panelKanan = new JPanel(new BorderLayout());
        panelKanan.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Detail Struk Transaksi"),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        areaStruk.setEditable(false);
        areaStruk.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        areaStruk.setMargin(new Insets(10, 10, 10, 10));
        panelKanan.add(new JScrollPane(areaStruk), BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelKiri, panelKanan);
        splitPane.setResizeWeight(0.58);
        splitPane.setDividerLocation(550);
        add(splitPane, BorderLayout.CENTER);
    }

    public void muatData() {
        try {
            daftarTransaksi = service.getRiwayatTransaksi();
            modelRiwayat.setRowCount(0);
            areaStruk.setText("");

            for (Transaksi trx : daftarTransaksi) {
                modelRiwayat.addRow(new Object[]{
                        trx.getNoTrx(),
                        trx.getTanggal().format(FORMAT_TANGGAL),
                        String.format("Rp%,.0f", trx.getTotal()),
                        String.format("Rp%,.0f", trx.getBayar()),
                        String.format("Rp%,.0f", trx.getKembalian())
                });
            }

            if (!daftarTransaksi.isEmpty()) {
                tblRiwayat.setRowSelectionInterval(0, 0);
            } else {
                areaStruk.setText("Belum ada riwayat transaksi tersimpan.");
            }
        } catch (KasirException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void tampilkanStrukTerpilih() {
        int baris = tblRiwayat.getSelectedRow();
        if (baris < 0 || baris >= daftarTransaksi.size()) {
            areaStruk.setText("");
            return;
        }
        areaStruk.setText(daftarTransaksi.get(baris).formatStruk());
        areaStruk.setCaretPosition(0);
    }
}
