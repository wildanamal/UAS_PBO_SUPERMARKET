
package Model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransaksiPenjualan {

    private int idTransaksi;
    private LocalDateTime tanggal;
    private ArrayList<DetailTransaksi> daftarDetail;
    private double total;
    private double uangDibayar;
    private double kembalian;

    public TransaksiPenjualan(
            int idTransaksi,
            Keranjang keranjang,
            double uangDibayar
    ) {
        if (idTransaksi <= 0) {
            throw new IllegalArgumentException("ID transaksi harus lebih dari 0.");
        }

        if (keranjang == null || keranjang.isKosong()) {
            throw new IllegalArgumentException("Keranjang masih kosong.");
        }

        this.total = keranjang.hitungTotal();

        if (uangDibayar < total) {
            throw new IllegalArgumentException("Uang pembayaran tidak mencukupi.");
        }

        this.idTransaksi = idTransaksi;
        this.tanggal = LocalDateTime.now();
        this.uangDibayar = uangDibayar;
        this.kembalian = uangDibayar - total;

        this.daftarDetail = new ArrayList<>();

        for (ItemDiKeranjang item : keranjang.getDaftarItem()) {
            daftarDetail.add(new DetailTransaksi(item));
        }
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public List<DetailTransaksi> getDaftarDetail() {
        return new ArrayList<>(daftarDetail);
    }

    public double getTotal() {
        return total;
    }

    public double getUangDibayar() {
        return uangDibayar;
    }

    public double getKembalian() {
        return kembalian;
    }
}
