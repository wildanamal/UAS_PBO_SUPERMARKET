package model;

import exception.KasirException;

import java.time.LocalDate;

public class ProdukKedaluwarsa extends Produk {

    private LocalDate tanggalKedaluwarsa;

    public ProdukKedaluwarsa(
            String id,
            String nama,
            double harga,
            int stok,
            LocalDate tanggalKedaluwarsa
    ) throws KasirException {
        super(id, nama, harga, stok);
        this.tanggalKedaluwarsa = validasiTanggal(tanggalKedaluwarsa);
    }

    public LocalDate getTanggalKedaluwarsa() {
        return tanggalKedaluwarsa;
    }

    public void setTanggalKedaluwarsa(LocalDate tanggalKedaluwarsa) throws KasirException {
        this.tanggalKedaluwarsa = validasiTanggal(tanggalKedaluwarsa);
    }

    @Override
    public boolean isKedaluwarsa() {
        return tanggalKedaluwarsa.isBefore(LocalDate.now());
    }

    @Override
    public String getJenis() {
        return "Kedaluwarsa";
    }

    @Override
    public String getInfo() {
        return "Exp: " + tanggalKedaluwarsa + (isKedaluwarsa() ? " [KEDALUWARSA]" : "");
    }

    private static LocalDate validasiTanggal(LocalDate tanggal) throws KasirException {
        if (tanggal == null) {
            throw new KasirException("Tanggal kedaluwarsa tidak boleh kosong.");
        }
        return tanggal;
    }
}
