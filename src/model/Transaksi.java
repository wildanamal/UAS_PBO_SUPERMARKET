package model;

import exception.KasirException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Transaksi implements BisaDicetak {

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String noTrx;
    private final LocalDateTime tanggal;
    private final List<ItemKeranjang> daftarItem;
    private final double total;
    private final double bayar;
    private final double kembalian;

    public Transaksi(String noTrx, List<ItemKeranjang> daftarItem, double bayar) throws KasirException {
        if (noTrx == null || noTrx.isBlank()) {
            throw new KasirException("Nomor transaksi tidak boleh kosong.");
        }
        if (daftarItem == null || daftarItem.isEmpty()) {
            throw new KasirException("Daftar item transaksi tidak boleh kosong.");
        }

        double totalHitung = 0;
        for (ItemKeranjang item : daftarItem) {
            totalHitung += item.hitungSubtotal();
        }
        if (bayar < totalHitung) {
            throw new KasirException(
                    String.format("Uang bayar kurang. Total: Rp%,.0f, Dibayar: Rp%,.0f", totalHitung, bayar)
            );
        }

        this.noTrx = noTrx.trim();
        this.tanggal = LocalDateTime.now();
        this.daftarItem = new ArrayList<>(daftarItem);
        this.total = totalHitung;
        this.bayar = bayar;
        this.kembalian = bayar - totalHitung;
    }

    public Transaksi(
            String noTrx,
            LocalDateTime tanggal,
            List<ItemKeranjang> daftarItem,
            double total,
            double bayar,
            double kembalian
    ) throws KasirException {
        if (noTrx == null || noTrx.isBlank() || tanggal == null || daftarItem == null || daftarItem.isEmpty()) {
            throw new KasirException("Data riwayat transaksi tidak lengkap.");
        }
        this.noTrx = noTrx.trim();
        this.tanggal = tanggal;
        this.daftarItem = new ArrayList<>(daftarItem);
        this.total = total;
        this.bayar = bayar;
        this.kembalian = kembalian;
    }

    public String getNoTrx() {
        return noTrx;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public List<ItemKeranjang> getDaftarItem() {
        return Collections.unmodifiableList(new ArrayList<>(daftarItem));
    }

    public double getTotal() {
        return total;
    }

    public double getBayar() {
        return bayar;
    }

    public double getKembalian() {
        return kembalian;
    }

    @Override
    public String formatStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       KASIR SUPERMARKET SEDERHANA      \n");
        sb.append("========================================\n");
        sb.append("No. Transaksi : ").append(noTrx).append("\n");
        sb.append("Tanggal       : ").append(tanggal.format(FORMAT_TANGGAL)).append("\n");
        sb.append("----------------------------------------\n");
        for (ItemKeranjang item : daftarItem) {
            sb.append(item.getProduk().getNama()).append("\n");
            sb.append(String.format(
                    "  %d x Rp%,.0f = Rp%,.0f%n",
                    item.getJumlah(),
                    item.getProduk().getHarga(),
                    item.hitungSubtotal()
            ));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Total     : Rp%,.0f%n", total));
        sb.append(String.format("Bayar     : Rp%,.0f%n", bayar));
        sb.append(String.format("Kembalian : Rp%,.0f%n", kembalian));
        sb.append("========================================\n");
        sb.append("     Terima kasih telah berbelanja!     \n");
        sb.append("========================================");
        return sb.toString();
    }
}
