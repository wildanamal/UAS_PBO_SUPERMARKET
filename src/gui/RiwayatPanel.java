package gui;

import exception.KasirException;
import model.Transaksi;
import service.KasirService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RiwayatPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Locale LOCALE_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final DateTimeFormatter FORMAT_HARI =
            DateTimeFormatter.ofPattern("dd MMM yyyy", LOCALE_ID);
    private static final DateTimeFormatter FORMAT_BULAN =
            DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_ID);

    private static final String PERIODE_SEMUA = "Semua";
    private static final String PERIODE_MINGGU = "Per Minggu";
    private static final String PERIODE_BULAN = "Per Bulan";
    private static final String PERIODE_TAHUN = "Per Tahun";

    private final KasirService service;

    private final JComboBox<String> cmbPeriode = new JComboBox<>(new String[]{
            PERIODE_SEMUA, PERIODE_MINGGU, PERIODE_BULAN, PERIODE_TAHUN
    });
    private final JButton btnSebelumnya = new JButton("<");
    private final JButton btnBerikutnya = new JButton(">");
    private final JButton btnSaatIni = new JButton("Saat Ini");
    private final JLabel lblRentangPeriode = new JLabel("Menampilkan semua transaksi");
    private final JLabel lblRingkasan = new JLabel("Jumlah Transaksi: 0  |  Total Pendapatan: Rp0");

    private final DefaultTableModel modelRiwayat;
    private final JTable tblRiwayat;
    private final JTextArea areaStruk = new JTextArea();
    private List<Transaksi> daftarTransaksi = new ArrayList<>();
    private LocalDate tanggalAcuan = LocalDate.now();

    public RiwayatPanel(KasirService service) {
        this.service = service;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Panel Kiri: Filter Periode, Tabel Riwayat, dan Ringkasan
        JPanel panelKiri = new JPanel(new BorderLayout(8, 8));
        panelKiri.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Daftar Riwayat Transaksi"),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        // Baris 1 Kontrol: Pilihan Periode & Tombol Refresh
        JPanel barisFilter = new JPanel(new BorderLayout(6, 0));
        JPanel panelPilihPeriode = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelPilihPeriode.add(new JLabel("Filter Periode:"));
        panelPilihPeriode.add(cmbPeriode);

        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> muatData());

        barisFilter.add(panelPilihPeriode, BorderLayout.WEST);
        barisFilter.add(btnRefresh, BorderLayout.EAST);

        // Baris 2 Kontrol: Navigasi Periode (< Rentang > Saat Ini)
        JPanel barisNavPeriode = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnSebelumnya.setToolTipText("Periode sebelumnya");
        btnBerikutnya.setToolTipText("Periode berikutnya");
        btnSaatIni.setToolTipText("Kembali ke periode saat ini");
        lblRentangPeriode.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRentangPeriode.setForeground(new Color(30, 58, 95));

        barisNavPeriode.add(btnSebelumnya);
        barisNavPeriode.add(btnBerikutnya);
        barisNavPeriode.add(btnSaatIni);
        barisNavPeriode.add(lblRentangPeriode);

        cmbPeriode.addActionListener(e -> {
            tanggalAcuan = LocalDate.now();
            muatData();
        });
        btnSebelumnya.addActionListener(e -> geserPeriode(-1));
        btnBerikutnya.addActionListener(e -> geserPeriode(1));
        btnSaatIni.addActionListener(e -> {
            tanggalAcuan = LocalDate.now();
            muatData();
        });

        JPanel panelAtas = new JPanel(new GridLayout(2, 1, 0, 6));
        panelAtas.add(barisFilter);
        panelAtas.add(barisNavPeriode);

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

        // Ringkasan Periode di Bagian Bawah Tabel
        JPanel panelRingkasan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panelRingkasan.setBackground(new Color(241, 245, 249));
        panelRingkasan.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
        lblRingkasan.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRingkasan.setForeground(new Color(30, 58, 95));
        panelRingkasan.add(lblRingkasan);

        panelKiri.add(panelAtas, BorderLayout.NORTH);
        panelKiri.add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
        panelKiri.add(panelRingkasan, BorderLayout.SOUTH);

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

        perbaruiKontrolPeriode();
    }

    private void geserPeriode(int langkah) {
        String periode = getPeriodeAktif();
        if (PERIODE_MINGGU.equals(periode)) {
            tanggalAcuan = tanggalAcuan.plusWeeks(langkah);
        } else if (PERIODE_BULAN.equals(periode)) {
            tanggalAcuan = tanggalAcuan.plusMonths(langkah);
        } else if (PERIODE_TAHUN.equals(periode)) {
            tanggalAcuan = tanggalAcuan.plusYears(langkah);
        } else {
            return;
        }
        muatData();
    }

    private String getPeriodeAktif() {
        Object terpilih = cmbPeriode.getSelectedItem();
        return terpilih != null ? terpilih.toString() : PERIODE_SEMUA;
    }

    private void perbaruiKontrolPeriode() {
        String periode = getPeriodeAktif();
        boolean bisaNavigasi = !PERIODE_SEMUA.equals(periode);
        btnSebelumnya.setEnabled(bisaNavigasi);
        btnBerikutnya.setEnabled(bisaNavigasi);
        btnSaatIni.setEnabled(bisaNavigasi);

        if (PERIODE_MINGGU.equals(periode)) {
            LocalDate mulai = tanggalAcuan.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate akhir = tanggalAcuan.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            lblRentangPeriode.setText(mulai.format(FORMAT_HARI) + " - " + akhir.format(FORMAT_HARI));
        } else if (PERIODE_BULAN.equals(periode)) {
            lblRentangPeriode.setText(tanggalAcuan.format(FORMAT_BULAN));
        } else if (PERIODE_TAHUN.equals(periode)) {
            lblRentangPeriode.setText("Tahun " + tanggalAcuan.getYear());
        } else {
            lblRentangPeriode.setText("Menampilkan semua transaksi");
        }
    }

    public void muatData() {
        perbaruiKontrolPeriode();
        String periode = getPeriodeAktif();
        try {
            if (PERIODE_MINGGU.equals(periode)) {
                daftarTransaksi = service.getRiwayatTransaksiMingguan(tanggalAcuan);
            } else if (PERIODE_BULAN.equals(periode)) {
                daftarTransaksi = service.getRiwayatTransaksiBulanan(
                        tanggalAcuan.getYear(),
                        tanggalAcuan.getMonthValue()
                );
            } else if (PERIODE_TAHUN.equals(periode)) {
                daftarTransaksi = service.getRiwayatTransaksiTahunan(tanggalAcuan.getYear());
            } else {
                daftarTransaksi = service.getRiwayatTransaksi();
            }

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

            double totalPendapatan = service.hitungTotalPendapatan(daftarTransaksi);
            lblRingkasan.setText(String.format(
                    "Jumlah Transaksi: %d  |  Total Pendapatan: Rp%,.0f",
                    daftarTransaksi.size(),
                    totalPendapatan
            ));

            if (!daftarTransaksi.isEmpty()) {
                tblRiwayat.setRowSelectionInterval(0, 0);
            } else if (PERIODE_SEMUA.equals(periode)) {
                areaStruk.setText("Belum ada riwayat transaksi tersimpan.");
            } else {
                areaStruk.setText("Tidak ada transaksi pada periode " + lblRentangPeriode.getText() + ".");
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
