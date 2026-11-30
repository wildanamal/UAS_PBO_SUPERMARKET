package Model;

public class ItemDiKeranjang {

        private Produk produk;
        private int jumlah;

        public ItemDiKeranjang(Produk produk, int jumlah) {
            this.produk = produk;
            this.jumlah = jumlah;
        }

        public Produk getProduk() {
            return produk;
        }

        public int getJumlah() {
            return jumlah;
        }

        public void setJumlah(int jumlah) {
            this.jumlah = jumlah;
        }

        public double hitungSubtotal() {
            return produk.getHarga() * jumlah;
        }
    }
