
package Kelola;

import Model.Produk;
import Exception.StokGaValid;

public class KelolaStok {

    // Menambahkan jumlah stok produk
    public void tambahStok(Produk produk, int jumlah)
            throws StokGaValid {

        if (produk == null) {
            throw new StokGaValid("Produk tidak ditemukan.");
        }

        if (jumlah <= 0) {
            throw new StokGaValid("Jumlah stok harus lebih dari 0.");
        }

        produk.setStok(produk.getStok() + jumlah);
    }

    // Mengurangi jumlah stok produk
    public void kurangiStok(Produk produk, int jumlah)
            throws StokGaValid {

        if (produk == null) {
            throw new StokGaValid("Produk tidak ditemukan.");
        }

        if (jumlah <= 0) {
            throw new StokGaValid("Jumlah pengurangan stok harus lebih dari 0.");
        }

        if (produk.getStok() < jumlah) {
            throw new StokGaValid("Stok produk tidak mencukupi.");
        }

        produk.setStok(produk.getStok() - jumlah);
    }

    // Memeriksa ketersediaan stok produk
    public boolean cekKetersediaanStok(Produk produk, int jumlah) {

        if (produk == null || jumlah <= 0) {
            return false;
        }

        return produk.getStok() >= jumlah;
    }
}
