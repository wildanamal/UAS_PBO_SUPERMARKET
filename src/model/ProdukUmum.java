package model;

import exception.KasirException;

public class ProdukUmum extends Produk {

    public ProdukUmum(String id, String nama, double harga, int stok) throws KasirException {
        super(id, nama, harga, stok);
    }

    @Override
    public String getJenis() {
        return "Umum";
    }

    @Override
    public String getInfo() {
        return "Produk Reguler";
    }
}
