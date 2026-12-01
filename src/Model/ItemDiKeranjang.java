
package Model;

public class ItemDiKeranjang {

    private Produk produk;
    private int jumlah;

    public ItemDiKeranjang(Produk produk, int jumlah) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }

        this.produk = produk;
        setJumlah(jumlah);
    }

    public Produk getProduk() {
        return produk;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah produk harus lebih dari 0.");
        }

        this.jumlah = jumlah;
    }

    public double hitungSubtotal() {
        return produk.getHarga() * jumlah;
    }
}
