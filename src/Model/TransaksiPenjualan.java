package Model;

import java.util.ArrayList;
import java.util.List;

public class TransaksiPenjualan {

    private String idTransaksi;
    private int tanggal;
    private ArrayList<DetailTransaksi> daftarDetail;
    private double total;
    private double uangDibayar;
    private double kembalian;

    public TransaksiPenjualan(
            String idTransaksi,
            int tanggal,
            Keranjang keranjang,
            double uangDibayar
    ) {
        if (idTransaksi == null || idTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException("ID transaksi tidak boleh kosong.");
        }

        if (tanggal <= 0) {
            throw new IllegalArgumentException("Tanggal transaksi tidak valid.");
        }

        if (keranjang == null || keranjang.isKosong()) {
            throw new IllegalArgumentException("Keranjang masih kosong.");
        }

        this.total = keranjang.hitungTotal();

        if (uangDibayar < total) {
            throw new IllegalArgumentException("Uang pembayaran tidak mencukupi.");
        }

        this.idTransaksi = idTransaksi;
        this.tanggal = tanggal;
        this.uangDibayar = uangDibayar;
        this.kembalian = uangDibayar - total;

        this.daftarDetail = new ArrayList<>();

        for (ItemDiKeranjang item : keranjang.getDaftarItem()) {
            daftarDetail.add(new DetailTransaksi(item));
        }
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public int getTanggal() {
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
