package model;

import exception.KasirException;

public abstract class Produk {

    private final String id;
    private String nama;
    private double harga;
    private int stok;

    public Produk(String id, String nama, double harga, int stok) throws KasirException {
        if (id == null || id.isBlank()) {
            throw new KasirException("ID produk tidak boleh kosong.");
        }
        this.id = id.trim();
        this.nama = validasiNama(nama);
        this.harga = validasiHarga(harga);
        this.stok = validasiStok(stok);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) throws KasirException {
        this.nama = validasiNama(nama);
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) throws KasirException {
        this.harga = validasiHarga(harga);
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) throws KasirException {
        this.stok = validasiStok(stok);
    }

    public void tambahStok(int jumlah) throws KasirException {
        if (jumlah <= 0) {
            throw new KasirException("Jumlah penambahan stok harus lebih dari 0.");
        }
        this.stok += jumlah;
    }

    public void kurangiStok(int jumlah) throws KasirException {
        if (jumlah <= 0) {
            throw new KasirException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (jumlah > this.stok) {
            throw new KasirException("Stok produk '" + nama + "' tidak mencukupi. Tersedia: " + this.stok);
        }
        this.stok -= jumlah;
    }

    public boolean cekStokCukup(int jumlah) {
        return jumlah > 0 && this.stok >= jumlah;
    }

    public boolean isKedaluwarsa() {
        return false;
    }

    public abstract String getJenis();

    public String getInfo() {
        return "-";
    }

    private static String validasiNama(String nama) throws KasirException {
        if (nama == null || nama.isBlank()) {
            throw new KasirException("Nama produk tidak boleh kosong.");
        }
        return nama.trim();
    }

    private static double validasiHarga(double harga) throws KasirException {
        if (harga <= 0) {
            throw new KasirException("Harga produk harus lebih dari 0.");
        }
        return harga;
    }

    private static int validasiStok(int stok) throws KasirException {
        if (stok < 0) {
            throw new KasirException("Stok produk tidak boleh negatif.");
        }
        return stok;
    }
}
