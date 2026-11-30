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
            double uangDibayar) {

        if (keranjang.isKosong()) {
            throw new IllegalArgumentException(
                    "Keranjang masih kosong."
            );
        }

        this.idTransaksi = idTransaksi;
        this.tanggal = LocalDateTime.now();
        this.daftarDetail = new ArrayList<>();
        this.total = keranjang.hitungTotal();
        this.uangDibayar = uangDibayar;

        if (uangDibayar < total) {
            throw new IllegalArgumentException(
                    "Uang pembayaran tidak mencukupi."
            );
        }

        this.kembalian = uangDibayar - total;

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
