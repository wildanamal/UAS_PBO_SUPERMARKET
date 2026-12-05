package model;

import exception.KasirException;

public class ItemKeranjang {

    private final Produk produk;
    private int jumlah;

    public ItemKeranjang(Produk produk, int jumlah) throws KasirException {
        if (produk == null) {
            throw new KasirException("Produk tidak boleh kosong.");
        }
        this.produk = produk;
        this.jumlah = validasiJumlah(jumlah);
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) throws KasirException {
        this.jumlah = validasiJumlah(jumlah);
    }

    public double hitungSubtotal() {
        return produk.getHarga() * jumlah;
    }

    private static int validasiJumlah(int jumlah) throws KasirException {
        if (jumlah <= 0) {
            throw new KasirException("Jumlah barang harus lebih dari 0.");
        }
        return jumlah;
    }
}
