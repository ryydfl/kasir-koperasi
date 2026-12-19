package kasir.service;

/** Pelanggaran aturan bisnis (stok kurang, batas jenis item terlampaui, dll). */
public class AturanBisnisException extends RuntimeException {

    public AturanBisnisException(String pesan) {
        super(pesan);
    }
}
