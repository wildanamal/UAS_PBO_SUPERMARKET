package storage;

import exception.KasirException;
import model.Produk;
import model.Transaksi;

import java.util.List;

public interface PenyimpananData {

    List<Produk> ambilSemuaProduk() throws KasirException;

    Produk cariProdukById(String id) throws KasirException;

    void simpanProduk(Produk produk) throws KasirException;

    void hapusProduk(String id) throws KasirException;

    void simpanTransaksiDanKurangiStok(Transaksi transaksi) throws KasirException;

    List<Transaksi> ambilSemuaTransaksi() throws KasirException;

    String buatNomorTransaksiBerikutnya() throws KasirException;
}
