
package Model;

public class DetailTransaksi {

    private int idProduk;
    private String namaProduk;
    private double hargaSatuan;
    private int jumlah;

    public DetailTransaksi(ItemDiKeranjang item) {
        if (item == null) {
            throw new IllegalArgumentException("Item transaksi tidak boleh kosong.");
        }

        this.idProduk = item.getProduk().getId();
        this.namaProduk = item.getProduk().getNama();
        this.hargaSatuan = item.getProduk().getHarga();
        this.jumlah = item.getJumlah();
    }

    public int getIdProduk() {
        return idProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double hitungSubtotal() {
        return hargaSatuan * jumlah;
    }
}
