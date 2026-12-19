package kasir.util;

import kasir.model.Petugas;

/** Menyimpan petugas yang sedang login. */
public final class Session {

    private static Petugas petugas;

    private Session() {
    }

    public static Petugas getPetugas() {
        return petugas;
    }

    public static void setPetugas(Petugas p) {
        petugas = p;
    }
}
