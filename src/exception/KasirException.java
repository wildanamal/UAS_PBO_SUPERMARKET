package exception;

public class KasirException extends Exception {

    private static final long serialVersionUID = 1L;

    public KasirException(String pesan) {
        super(pesan);
    }

    public KasirException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }
}
