package service;

import exception.KasirException;
import model.ItemKeranjang;
import model.Keranjang;
import model.Produk;
import model.Transaksi;
import storage.PenyimpananData;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

public class KasirService {

    private final PenyimpananData db;
    private final Keranjang keranjang = new Keranjang();

    public KasirService(PenyimpananData db) {
        if (db == null) {
            throw new IllegalArgumentException("PenyimpananData tidak boleh kosong.");
        }
        this.db = db;
    }

    public List<Produk> getSemuaProduk() throws KasirException {
        return db.ambilSemuaProduk();
    }

    public List<Produk> cariProduk(String keyword) throws KasirException {
        List<Produk> semua = db.ambilSemuaProduk();
        if (keyword == null || keyword.isBlank()) {
            return semua;
        }
        String filter = keyword.trim().toLowerCase();
        List<Produk> hasil = new ArrayList<>();
        for (Produk p : semua) {
            if (p.getId().toLowerCase().contains(filter) || p.getNama().toLowerCase().contains(filter)) {
                hasil.add(p);
            }
        }
        return hasil;
    }

    public String buatIdProdukBerikutnya() throws KasirException {
        return db.buatIdProdukBerikutnya();
    }

    public void simpanProduk(Produk p) throws KasirException {
        if (p == null) {
            throw new KasirException("Data produk tidak boleh kosong.");
        }
        db.simpanProduk(p);
    }

    public void hapusProduk(String id) throws KasirException {
        db.hapusProduk(id);
    }

    public void tambahStok(String id, int jumlah) throws KasirException {
        Produk produk = ambilProdukWajibAda(id);
        produk.tambahStok(jumlah);
        db.simpanProduk(produk);
    }

    public Keranjang getKeranjang() {
        return keranjang;
    }

    public void tambahKeKeranjang(String idProduk, int jumlah) throws KasirException {
        Produk produk = ambilProdukWajibAda(idProduk);
        keranjang.tambah(produk, jumlah);
    }

    public void ubahJumlahKeranjang(String idProduk, int jumlah) throws KasirException {
        Produk produk = ambilProdukWajibAda(idProduk);
        if (produk.isKedaluwarsa()) {
            throw new KasirException("Produk '" + produk.getNama() + "' sudah kedaluwarsa.");
        }
        if (!produk.cekStokCukup(jumlah)) {
            throw new KasirException("Stok produk '" + produk.getNama() + "' tidak mencukupi. Tersedia: " + produk.getStok());
        }
        keranjang.ubahJumlah(produk.getId(), jumlah);
    }

    public void hapusDariKeranjang(String idProduk) throws KasirException {
        keranjang.hapus(idProduk);
    }

    public void kosongkanKeranjang() {
        keranjang.kosongkan();
    }

    public Transaksi checkout(double uangBayar) throws KasirException {
        if (keranjang.isKosong()) {
            throw new KasirException("Keranjang masih kosong. Tambahkan barang sebelum checkout.");
        }

        List<ItemKeranjang> itemValid = new ArrayList<>();
        for (ItemKeranjang item : keranjang.getDaftarItem()) {
            Produk produkTerbaru = ambilProdukWajibAda(item.getProduk().getId());
            if (produkTerbaru.isKedaluwarsa()) {
                throw new KasirException("Produk '" + produkTerbaru.getNama() + "' sudah kedaluwarsa.");
            }
            if (!produkTerbaru.cekStokCukup(item.getJumlah())) {
                throw new KasirException(
                        "Stok produk '" + produkTerbaru.getNama() + "' tidak mencukupi. Tersedia: " + produkTerbaru.getStok()
                );
            }
            itemValid.add(new ItemKeranjang(produkTerbaru, item.getJumlah()));
        }

        String noTrx = db.buatNomorTransaksiBerikutnya();
        Transaksi trx = new Transaksi(noTrx, itemValid, uangBayar);
        db.simpanTransaksiDanKurangiStok(trx);
        keranjang.kosongkan();
        return trx;
    }

    public List<Transaksi> getRiwayatTransaksi() throws KasirException {
        return db.ambilSemuaTransaksi();
    }

    public List<Transaksi> getRiwayatTransaksiMingguan(LocalDate tanggalAcuan) throws KasirException {
        LocalDate acuan = (tanggalAcuan != null) ? tanggalAcuan : LocalDate.now();
        LocalDate mulaiMinggu = acuan.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate akhirMinggu = acuan.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        return db.ambilTransaksiByRentangTanggal(mulaiMinggu, akhirMinggu);
    }

    public List<Transaksi> getRiwayatTransaksiBulanan(int tahun, int bulan) throws KasirException {
        YearMonth ym = YearMonth.of(tahun, bulan);
        return db.ambilTransaksiByRentangTanggal(ym.atDay(1), ym.atEndOfMonth());
    }

    public List<Transaksi> getRiwayatTransaksiTahunan(int tahun) throws KasirException {
        LocalDate awalTahun = LocalDate.of(tahun, 1, 1);
        LocalDate akhirTahun = LocalDate.of(tahun, 12, 31);
        return db.ambilTransaksiByRentangTanggal(awalTahun, akhirTahun);
    }

    public double hitungTotalPendapatan(List<Transaksi> daftarTransaksi) {
        if (daftarTransaksi == null) {
            return 0;
        }
        double total = 0;
        for (Transaksi trx : daftarTransaksi) {
            total += trx.getTotal();
        }
        return total;
    }

    private Produk ambilProdukWajibAda(String id) throws KasirException {
        if (id == null || id.isBlank()) {
            throw new KasirException("ID produk tidak boleh kosong.");
        }
        Produk produk = db.cariProdukById(id.trim());
        if (produk == null) {
            throw new KasirException("Produk dengan ID '" + id.trim() + "' tidak ditemukan.");
        }
        return produk;
    }
}
