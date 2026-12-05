package Kelola;

import Model.TransaksiPenjualan;
import java.util.ArrayList;
import java.util.List;

public class KelolaTransaksi {

    private ArrayList<TransaksiPenjualan> daftarTransaksi;

    public KelolaTransaksi() {
        daftarTransaksi = new ArrayList<>();
    }

    // Menambahkan transaksi baru
    public void tambahTransaksi(TransaksiPenjualan transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException(
                    "Transaksi tidak boleh kosong."
            );
        }

        if (cariTransaksi(transaksi.getIdTransaksi()) != null) {
            throw new IllegalArgumentException(
                    "ID transaksi sudah digunakan."
            );
        }

        daftarTransaksi.add(transaksi);
    }

    // Mencari transaksi berdasarkan ID
    public TransaksiPenjualan cariTransaksi(String id) {
        for (TransaksiPenjualan transaksi : daftarTransaksi) {
            if (transaksi.getIdTransaksi() == id) {
                return transaksi;
            }
        }

        return null;
    }

    // Mengambil seluruh daftar transaksi
    public List<TransaksiPenjualan> getDaftarTransaksi() {
        return new ArrayList<>(daftarTransaksi);
    }
}
