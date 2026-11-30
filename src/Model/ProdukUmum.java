package Model;
public class ProdukUmum extends Produk{

    public ProdukUmum(int id, String nama, double harga, int stok) {
        super(id, nama, harga, stok);
    }

    @Override
    public void tampilkanInfo() {
        System.out.println("ID Produk : " + getId());
        System.out.println("Nama      : " + getNama());
        System.out.println("Harga     : Rp" + getHarga());
        System.out.println("Stok      : " + getStok());
    }
}
