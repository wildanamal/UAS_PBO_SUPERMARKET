package Model;

import java.util.ArrayList;
import java.util.List;

public class Keranjang {

    private ArrayList<ItemDiKeranjang> daftarItem;

    public Keranjang() {
        daftarItem = new ArrayList<>();
    }

    public void tambahProduk(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah produk harus lebih dari 0.");
        }

        for (ItemDiKeranjang item : daftarItem) {
            if (item.getProduk().getId() == produk.getId()) {
                item.setJumlah(item.getJumlah() + jumlah);
                return;
            }
        }

        daftarItem.add(new ItemDiKeranjang(produk, jumlah));
    }

    public void hapusProduk(int idProduk) {
        daftarItem.removeIf(
                item -> item.getProduk().getId() == idProduk
        );
    }

    public void kosongkanKeranjang() {
        daftarItem.clear();
    }

    public double hitungTotal() {
        double total = 0;

        for (ItemDiKeranjang item : daftarItem) {
            total += item.hitungSubtotal();
        }

        return total;
    }

    public List<ItemDiKeranjang> getDaftarItem() {
        return new ArrayList<>(daftarItem);
    }

    public boolean isKosong() {
        return daftarItem.isEmpty();
    }
}
