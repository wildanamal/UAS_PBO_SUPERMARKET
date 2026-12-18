package storage;

import exception.KasirException;
import model.ItemKeranjang;
import model.Produk;
import model.ProdukKedaluwarsa;
import model.ProdukUmum;
import model.Transaksi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MysqlPenyimpanan implements PenyimpananData {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/kasir_supermarket";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASS = "";
    private static final String PARAM_MYSQL84 =
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final DateTimeFormatter FORMAT_NOMOR = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final String url;
    private final String user;
    private final String pass;

    public MysqlPenyimpanan() throws KasirException {
        this(
                ambilEnv("DB_URL", DEFAULT_URL),
                ambilEnv("DB_USER", DEFAULT_USER),
                ambilEnv("DB_PASS", DEFAULT_PASS)
        );
    }

    public MysqlPenyimpanan(String url, String user, String pass) throws KasirException {
        this.url = (url == null || url.isBlank()) ? DEFAULT_URL : url.trim();
        this.user = (user == null || user.isBlank()) ? DEFAULT_USER : user.trim();
        this.pass = pass == null ? DEFAULT_PASS : pass;
        inisialisasiTabel();
    }

    private static String ambilEnv(String key, String fallback) {
        String val = System.getenv(key);
        if (val != null && !val.isBlank()) {
            return val;
        }
        Map<String, String> envFile = bacaFileEnv();
        if (envFile.containsKey(key)) {
            return envFile.get(key);
        }
        return fallback;
    }

    private static Map<String, String> bacaFileEnv() {
        Map<String, String> hasil = new HashMap<>();
        Path[] kandidat = {Path.of(".env"), Path.of("UAS_PBO_SUPERMARKET", ".env")};
        for (Path path : kandidat) {
            if (!Files.isRegularFile(path)) {
                continue;
            }
            try {
                for (String baris : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    String bersih = baris.trim();
                    int idx = bersih.indexOf('=');
                    if (bersih.isEmpty() || bersih.startsWith("#") || idx <= 0) {
                        continue;
                    }
                    String k = bersih.substring(0, idx).trim();
                    String v = bersih.substring(idx + 1).trim();
                    if (v.length() >= 2 && ((v.startsWith("\"") && v.endsWith("\""))
                            || (v.startsWith("'") && v.endsWith("'")))) {
                        v = v.substring(1, v.length() - 1);
                    }
                    hasil.put(k, v);
                }
                break;
            } catch (IOException ignored) {
                // Gunakan fallback default apabila .env gagal dibaca.
            }
        }
        return hasil;
    }

    private Connection bukaKoneksi() throws SQLException {
        return bukaKoneksiUrl(url);
    }

    private Connection bukaKoneksiUrl(String targetUrl) throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC (mysql-connector-j) tidak ditemukan di classpath.", e);
        }
        String finalUrl = targetUrl.contains("allowPublicKeyRetrieval")
                ? targetUrl
                : targetUrl + (targetUrl.contains("?") ? "&" : "?") + PARAM_MYSQL84;
        return DriverManager.getConnection(finalUrl, user, pass);
    }

    private void inisialisasiTabel() throws KasirException {
        buatDatabaseJikaBelumAda();

        try (Connection conn = bukaKoneksi();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS products (
                        id VARCHAR(30) PRIMARY KEY,
                        nama VARCHAR(120) NOT NULL,
                        jenis VARCHAR(20) NOT NULL,
                        harga DOUBLE NOT NULL,
                        stok INT NOT NULL,
                        tanggal_kedaluwarsa DATE NULL
                    ) ENGINE=InnoDB
                    """);

            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS transactions (
                        no_trx VARCHAR(30) PRIMARY KEY,
                        tanggal DATETIME NOT NULL,
                        total DOUBLE NOT NULL,
                        bayar DOUBLE NOT NULL,
                        kembalian DOUBLE NOT NULL
                    ) ENGINE=InnoDB
                    """);

            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS transaction_items (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        no_trx VARCHAR(30) NOT NULL,
                        id_produk VARCHAR(30) NOT NULL,
                        nama_produk VARCHAR(120) NOT NULL,
                        harga_satuan DOUBLE NOT NULL,
                        jumlah INT NOT NULL,
                        FOREIGN KEY (no_trx) REFERENCES transactions(no_trx) ON DELETE CASCADE,
                        FOREIGN KEY (id_produk) REFERENCES products(id) ON DELETE RESTRICT
                    ) ENGINE=InnoDB
                    """);

            isiDataAwalJikaKosong(conn);
        } catch (SQLException e) {
            throw new KasirException("Gagal menginisialisasi tabel MySQL: " + e.getMessage(), e);
        }
    }

    private void buatDatabaseJikaBelumAda() throws KasirException {
        String tanpaQuery = url.contains("?") ? url.substring(0, url.indexOf('?')) : url;
        int idxSlash = tanpaQuery.lastIndexOf('/');
        if (idxSlash <= "jdbc:mysql://".length() || idxSlash == tanpaQuery.length() - 1) {
            return;
        }
        String serverUrl = tanpaQuery.substring(0, idxSlash + 1);
        String namaDb = tanpaQuery.substring(idxSlash + 1);
        if (!namaDb.matches("[a-zA-Z0-9_]+")) {
            return;
        }
        try (Connection conn = bukaKoneksiUrl(serverUrl);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + namaDb + "`");
        } catch (SQLException e) {
            throw new KasirException("Gagal terhubung ke MySQL (" + url + "): " + e.getMessage(), e);
        }
    }

    private void isiDataAwalJikaKosong(Connection conn) throws SQLException, KasirException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM products")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }

        List<Produk> awal = new ArrayList<>();
        awal.add(new ProdukUmum("P001", "Sabun Mandi Cair", 22000, 20));
        awal.add(new ProdukUmum("P002", "Tisu Wajah 250 Sheet", 14000, 30));
        awal.add(new ProdukKedaluwarsa("P003", "Susu UHT Full Cream", 19000, 15, LocalDate.now().plusDays(30)));
        awal.add(new ProdukKedaluwarsa("P004", "Roti Tawar Gandum", 15000, 10, LocalDate.now().minusDays(3)));

        for (Produk p : awal) {
            simpanProdukDenganKoneksi(conn, p);
        }
    }

    @Override
    public List<Produk> ambilSemuaProduk() throws KasirException {
        List<Produk> hasil = new ArrayList<>();
        String sql = "SELECT id, nama, jenis, harga, stok, tanggal_kedaluwarsa FROM products ORDER BY id ASC";
        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(petakanProduk(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new KasirException("Gagal mengambil daftar produk dari MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public Produk cariProdukById(String id) throws KasirException {
        if (id == null || id.isBlank()) {
            return null;
        }
        String sql = "SELECT id, nama, jenis, harga, stok, tanggal_kedaluwarsa FROM products WHERE UPPER(id) = UPPER(?)";
        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakanProduk(rs) : null;
            }
        } catch (SQLException e) {
            throw new KasirException("Gagal mencari produk '" + id + "': " + e.getMessage(), e);
        }
    }

    @Override
    public String buatIdProdukBerikutnya() throws KasirException {
        int maxUrutan = 0;
        String sql = "SELECT id FROM products";
        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                if (id != null) {
                    String bersih = id.trim().toUpperCase();
                    if (bersih.startsWith("P") && bersih.length() > 1) {
                        String angka = bersih.substring(1);
                        if (angka.matches("\\d+")) {
                            int nomor = Integer.parseInt(angka);
                            if (nomor > maxUrutan) {
                                maxUrutan = nomor;
                            }
                        }
                    }
                }
            }
            return String.format("P%03d", maxUrutan + 1);
        } catch (SQLException e) {
            throw new KasirException("Gagal membuat ID produk berikutnya: " + e.getMessage(), e);
        }
    }

    @Override
    public void simpanProduk(Produk produk) throws KasirException {
        if (produk == null) {
            throw new KasirException("Produk yang akan disimpan tidak boleh kosong.");
        }
        try (Connection conn = bukaKoneksi()) {
            simpanProdukDenganKoneksi(conn, produk);
        } catch (SQLException e) {
            throw new KasirException("Gagal menyimpan produk '" + produk.getId() + "': " + e.getMessage(), e);
        }
    }

    private void simpanProdukDenganKoneksi(Connection conn, Produk produk) throws SQLException {
        String sql = """
                INSERT INTO products (id, nama, jenis, harga, stok, tanggal_kedaluwarsa)
                VALUES (?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    nama = VALUES(nama),
                    jenis = VALUES(jenis),
                    harga = VALUES(harga),
                    stok = VALUES(stok),
                    tanggal_kedaluwarsa = VALUES(tanggal_kedaluwarsa)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produk.getId());
            ps.setString(2, produk.getNama());
            ps.setString(3, produk.getJenis());
            ps.setDouble(4, produk.getHarga());
            ps.setInt(5, produk.getStok());
            if (produk instanceof ProdukKedaluwarsa pk) {
                ps.setDate(6, Date.valueOf(pk.getTanggalKedaluwarsa()));
            } else {
                ps.setNull(6, Types.DATE);
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void hapusProduk(String id) throws KasirException {
        if (id == null || id.isBlank()) {
            throw new KasirException("ID produk tidak boleh kosong.");
        }
        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE UPPER(id) = UPPER(?)")) {
            ps.setString(1, id.trim());
            if (ps.executeUpdate() == 0) {
                throw new KasirException("Produk dengan ID '" + id.trim() + "' tidak ditemukan.");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new KasirException("Produk '" + id.trim() + "' tidak dapat dihapus karena sudah ada di riwayat transaksi.", e);
        } catch (SQLException e) {
            throw new KasirException("Gagal menghapus produk '" + id.trim() + "': " + e.getMessage(), e);
        }
    }

    @Override
    public void simpanTransaksiDanKurangiStok(Transaksi transaksi) throws KasirException {
        if (transaksi == null) {
            throw new KasirException("Data transaksi tidak boleh kosong.");
        }

        try (Connection conn = bukaKoneksi()) {
            conn.setAutoCommit(false);
            try {
                // 1. Kunci baris & verifikasi stok terbaru
                try (PreparedStatement psCek = conn.prepareStatement(
                        "SELECT nama, stok FROM products WHERE UPPER(id) = UPPER(?) FOR UPDATE")) {
                    for (ItemKeranjang item : transaksi.getDaftarItem()) {
                        psCek.setString(1, item.getProduk().getId());
                        try (ResultSet rs = psCek.executeQuery()) {
                            if (!rs.next()) {
                                throw new KasirException("Produk '" + item.getProduk().getId() + "' tidak ditemukan.");
                            }
                            int tersedia = rs.getInt("stok");
                            if (tersedia < item.getJumlah()) {
                                throw new KasirException("Stok '" + rs.getString("nama")
                                        + "' tidak cukup. Tersedia: " + tersedia);
                            }
                        }
                    }
                }

                // 2. Insert header transaksi
                try (PreparedStatement psTrx = conn.prepareStatement(
                        "INSERT INTO transactions (no_trx, tanggal, total, bayar, kembalian) VALUES (?, ?, ?, ?, ?)")) {
                    psTrx.setString(1, transaksi.getNoTrx());
                    psTrx.setTimestamp(2, Timestamp.valueOf(transaksi.getTanggal()));
                    psTrx.setDouble(3, transaksi.getTotal());
                    psTrx.setDouble(4, transaksi.getBayar());
                    psTrx.setDouble(5, transaksi.getKembalian());
                    psTrx.executeUpdate();
                }

                // 3. Insert item transaksi
                try (PreparedStatement psItem = conn.prepareStatement(
                        "INSERT INTO transaction_items (no_trx, id_produk, nama_produk, harga_satuan, jumlah) VALUES (?, ?, ?, ?, ?)")) {
                    for (ItemKeranjang item : transaksi.getDaftarItem()) {
                        psItem.setString(1, transaksi.getNoTrx());
                        psItem.setString(2, item.getProduk().getId());
                        psItem.setString(3, item.getProduk().getNama());
                        psItem.setDouble(4, item.getProduk().getHarga());
                        psItem.setInt(5, item.getJumlah());
                        psItem.addBatch();
                    }
                    psItem.executeBatch();
                }

                // 4. Kurangi stok produk
                try (PreparedStatement psStok = conn.prepareStatement(
                        "UPDATE products SET stok = stok - ? WHERE UPPER(id) = UPPER(?) AND stok >= ?")) {
                    for (ItemKeranjang item : transaksi.getDaftarItem()) {
                        psStok.setInt(1, item.getJumlah());
                        psStok.setString(2, item.getProduk().getId());
                        psStok.setInt(3, item.getJumlah());
                        if (psStok.executeUpdate() == 0) {
                            throw new KasirException("Stok produk '" + item.getProduk().getNama() + "' tidak mencukupi.");
                        }
                    }
                }

                conn.commit();
            } catch (KasirException e) {
                rollbackAman(conn);
                throw e;
            } catch (SQLException e) {
                rollbackAman(conn);
                throw new KasirException("Gagal menyimpan transaksi secara atomik: " + e.getMessage(), e);
            }
        } catch (SQLException e) {
            throw new KasirException("Kesalahan koneksi MySQL saat transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaksi> ambilSemuaTransaksi() throws KasirException {
        return ambilTransaksiInternal(null, null);
    }

    @Override
    public List<Transaksi> ambilTransaksiByRentangTanggal(LocalDate tanggalMulai, LocalDate tanggalSelesai)
            throws KasirException {
        if (tanggalMulai == null || tanggalSelesai == null) {
            throw new KasirException("Rentang tanggal transaksi tidak boleh kosong.");
        }
        if (tanggalSelesai.isBefore(tanggalMulai)) {
            throw new KasirException("Tanggal selesai tidak boleh lebih awal dari tanggal mulai.");
        }
        return ambilTransaksiInternal(tanggalMulai, tanggalSelesai);
    }

    private List<Transaksi> ambilTransaksiInternal(LocalDate tanggalMulai, LocalDate tanggalSelesai)
            throws KasirException {
        boolean pakaiFilter = (tanggalMulai != null && tanggalSelesai != null);
        Timestamp mulaiTs = pakaiFilter ? Timestamp.valueOf(tanggalMulai.atStartOfDay()) : null;
        Timestamp batasAkhirTs = pakaiFilter ? Timestamp.valueOf(tanggalSelesai.plusDays(1).atStartOfDay()) : null;

        List<Transaksi> hasil = new ArrayList<>();
        try (Connection conn = bukaKoneksi()) {
            Map<String, List<ItemKeranjang>> petaItem = new HashMap<>();
            String sqlItems = pakaiFilter
                    ? """
                      SELECT ti.no_trx, ti.id_produk, ti.nama_produk, ti.harga_satuan, ti.jumlah
                      FROM transaction_items ti
                      JOIN transactions t ON ti.no_trx = t.no_trx
                      WHERE t.tanggal >= ? AND t.tanggal < ?
                      ORDER BY ti.id ASC
                      """
                    : "SELECT no_trx, id_produk, nama_produk, harga_satuan, jumlah FROM transaction_items ORDER BY id ASC";

            try (PreparedStatement ps = conn.prepareStatement(sqlItems)) {
                if (pakaiFilter) {
                    ps.setTimestamp(1, mulaiTs);
                    ps.setTimestamp(2, batasAkhirTs);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String noTrx = rs.getString("no_trx");
                        Produk snapshot = new ProdukUmum(
                                rs.getString("id_produk"),
                                rs.getString("nama_produk"),
                                rs.getDouble("harga_satuan"),
                                0
                        );
                        petaItem.computeIfAbsent(noTrx, k -> new ArrayList<>())
                                .add(new ItemKeranjang(snapshot, rs.getInt("jumlah")));
                    }
                }
            }

            String sqlTrx = pakaiFilter
                    ? """
                      SELECT no_trx, tanggal, total, bayar, kembalian
                      FROM transactions
                      WHERE tanggal >= ? AND tanggal < ?
                      ORDER BY tanggal DESC, no_trx DESC
                      """
                    : "SELECT no_trx, tanggal, total, bayar, kembalian FROM transactions ORDER BY tanggal DESC, no_trx DESC";

            try (PreparedStatement ps = conn.prepareStatement(sqlTrx)) {
                if (pakaiFilter) {
                    ps.setTimestamp(1, mulaiTs);
                    ps.setTimestamp(2, batasAkhirTs);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String noTrx = rs.getString("no_trx");
                        List<ItemKeranjang> items = petaItem.get(noTrx);
                        if (items != null && !items.isEmpty()) {
                            hasil.add(new Transaksi(
                                    noTrx,
                                    rs.getTimestamp("tanggal").toLocalDateTime(),
                                    items,
                                    rs.getDouble("total"),
                                    rs.getDouble("bayar"),
                                    rs.getDouble("kembalian")
                            ));
                        }
                    }
                }
            }
            return hasil;
        } catch (SQLException e) {
            throw new KasirException("Gagal mengambil riwayat transaksi dari MySQL: " + e.getMessage(), e);
        }
    }

    @Override
    public String buatNomorTransaksiBerikutnya() throws KasirException {
        String prefix = "TRX-" + LocalDate.now().format(FORMAT_NOMOR) + "-";
        int urutan = 1;
        String sql = "SELECT no_trx FROM transactions WHERE no_trx LIKE ? ORDER BY no_trx DESC LIMIT 1";
        try (Connection conn = bukaKoneksi();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String terakhir = rs.getString("no_trx");
                    if (terakhir != null && terakhir.length() > prefix.length()) {
                        try {
                            urutan = Integer.parseInt(terakhir.substring(prefix.length())) + 1;
                        } catch (NumberFormatException ignored) {
                            urutan = 1;
                        }
                    }
                }
            }
            return String.format("%s%03d", prefix, urutan);
        } catch (SQLException e) {
            throw new KasirException("Gagal membuat nomor transaksi berikutnya: " + e.getMessage(), e);
        }
    }

    private Produk petakanProduk(ResultSet rs) throws SQLException, KasirException {
        String id = rs.getString("id");
        String nama = rs.getString("nama");
        String jenis = rs.getString("jenis");
        double harga = rs.getDouble("harga");
        int stok = rs.getInt("stok");
        Date exp = rs.getDate("tanggal_kedaluwarsa");

        if ("Kedaluwarsa".equalsIgnoreCase(jenis) && exp != null) {
            return new ProdukKedaluwarsa(id, nama, harga, stok, exp.toLocalDate());
        }
        return new ProdukUmum(id, nama, harga, stok);
    }

    private void rollbackAman(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Abaikan error tambahan saat rollback.
        }
    }
}
