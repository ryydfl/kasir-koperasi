package kasir.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak CRUD generik, diimplementasikan PelangganDao dan ProdukDao. */
public interface Dao<T> {

    void simpan(T objek) throws SQLException;

    void ubah(T objek) throws SQLException;

    void hapus(int id) throws SQLException;

    List<T> cariSemua() throws SQLException;
}
