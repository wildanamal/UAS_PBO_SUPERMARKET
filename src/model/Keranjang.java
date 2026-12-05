package model;

import exception.KasirException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Keranjang {

    private final List<ItemKeranjang> daftarItem = new ArrayList<>();

    public void tambah(Produk produk, int qty) throws KasirException {
        if (produk == null) {
            throw new KasirException("Produk tidak boleh kosong.");
        }
        if (qty <= 0) {
            throw new KasirException("Kuantitas pembelian harus lebih dari 0.");
        }
        if (produk.isKedaluwarsa()) {
            throw new KasirException("Produk '" + produk.getNama() + "' sudah kedaluwarsa dan tidak dapat dijual.");
        }

        ItemKeranjang itemAda = cariItem(produk.getId());
        int totalQty = qty + (itemAda != null ? itemAda.getJumlah() : 0);
        if (!produk.cekStokCukup(totalQty)) {
            throw new KasirException(
                    "Stok produk '" + produk.getNama() + "' tidak mencukupi. Tersedia: " + produk.getStok()
            );
        }

        if (itemAda != null) {
            itemAda.setJumlah(totalQty);
        } else {
            daftarItem.add(new ItemKeranjang(produk, qty));
        }
    }

    public void ubahJumlah(String idProduk, int jumlahBaru) throws KasirException {
        ItemKeranjang item = cariItem(idProduk);
        if (item == null) {
            throw new KasirException("Produk '" + idProduk + "' tidak ada di keranjang.");
        }
        if (jumlahBaru <= 0) {
            throw new KasirException("Jumlah barang harus lebih dari 0.");
        }
        if (item.getProduk().isKedaluwarsa()) {
            throw new KasirException("Produk '" + item.getProduk().getNama() + "' sudah kedaluwarsa.");
        }
        if (!item.getProduk().cekStokCukup(jumlahBaru)) {
            throw new KasirException(
                    "Stok produk '" + item.getProduk().getNama()
                            + "' tidak mencukupi. Tersedia: " + item.getProduk().getStok()
            );
        }
        item.setJumlah(jumlahBaru);
    }

    public void hapus(String idProduk) throws KasirException {
        if (idProduk == null || idProduk.isBlank()) {
            throw new KasirException("ID produk tidak boleh kosong.");
        }
        boolean terhapus = daftarItem.removeIf(i -> i.getProduk().getId().equalsIgnoreCase(idProduk.trim()));
        if (!terhapus) {
            throw new KasirException("Produk '" + idProduk.trim() + "' tidak ditemukan di keranjang.");
        }
    }

    public void kosongkan() {
        daftarItem.clear();
    }

    public double hitungTotal() {
        double total = 0;
        for (ItemKeranjang item : daftarItem) {
            total += item.hitungSubtotal();
        }
        return total;
    }

    public List<ItemKeranjang> getDaftarItem() {
        return Collections.unmodifiableList(new ArrayList<>(daftarItem));
    }

    public boolean isKosong() {
        return daftarItem.isEmpty();
    }

    private ItemKeranjang cariItem(String idProduk) {
        if (idProduk == null || idProduk.isBlank()) {
            return null;
        }
        for (ItemKeranjang item : daftarItem) {
            if (item.getProduk().getId().equalsIgnoreCase(idProduk.trim())) {
                return item;
            }
        }
        return null;
    }
}
