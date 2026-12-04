
package Kelola;

import Model.Produk;
import java.util.ArrayList;
import java.util.List;

public class KelolaProduk {

    private ArrayList<Produk> daftarProduk;

    public KelolaProduk() {
        daftarProduk = new ArrayList<>();
    }

    // Menambahkan produk
    public void tambahProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }

        if (cariProduk(produk.getId()) != null) {
            throw new IllegalArgumentException("ID produk sudah digunakan.");
        }

        daftarProduk.add(produk);
    }

    // Mengubah informasi produk
    public void ubahProduk(int id, String nama, double harga) {
        Produk produk = cariProduk(id);

        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak ditemukan.");
        }

        produk.setNama(nama);
        produk.setHarga(harga);
    }

    // Menghapus produk
    public void hapusProduk(int id) {
        Produk produk = cariProduk(id);

        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak ditemukan.");
        }

        daftarProduk.remove(produk);
    }

    // Mencari produk berdasarkan ID
    public Produk cariProduk(int id) {
        for (Produk produk : daftarProduk) {
            if (produk.getId() == id) {
                return produk;
            }
        }

        return null;
    }

    // Mengambil seluruh daftar produk
    public List<Produk> getDaftarProduk() {
        return new ArrayList<>(daftarProduk);
    }
}
