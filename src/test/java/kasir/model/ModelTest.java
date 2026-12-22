package kasir.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import kasir.util.Format;
import kasir.util.Hash;
import kasir.util.ModelFactory;

/** Pengujian logika model tanpa database (F1-F4). */
class ModelTest {

    private Produk indomie() {
        return new ProdukSatuan(1, "P001", "Indomie Goreng", 3500, 100);
    }

    private Produk beras() {
        return new ProdukTimbang(2, "P005", "Beras Premium", 14000, 40);
    }

    @Test
    void subtotalSatuanHargaKaliJumlah() {
        assertEquals(14000, indomie().hitungSubtotal(4));
    }

    @Test
    void subtotalTimbangDibulatkanKeRatusan() {
        Produk gula = new ProdukTimbang(3, "P006", "Gula Pasir", 17000, 30);
        assertEquals(21000, beras().hitungSubtotal(1.5));
        assertEquals(12800, gula.hitungSubtotal(0.75));   // 12.750 -> 12.800
    }

    @Test
    void totalMemakaiPolimorfismeTanpaInstanceOf() {
        Penjualan p = new Penjualan(new PelangganUmum(1, "Umum", ""), null);
        p.tambahDetail(indomie(), 4);   // 14.000
        p.tambahDetail(beras(), 1.5);   // 21.000
        assertEquals(35000, p.getTotal());
    }

    @Test
    void anggotaMendapatDiskon10Persen() {
        Penjualan p = new Penjualan(new AnggotaKoperasi(2, "Dirova", "", "202351001", "SI"), null);
        p.tambahDetail(indomie(), 4);
        p.tambahDetail(beras(), 1.5);
        assertEquals(3500, p.getDiskon());
        assertEquals(31500, p.getTotalBayar());
    }

    @Test
    void pelangganUmumTanpaDiskonDanBatasLima() {
        Pelanggan umum = new PelangganUmum(1, "Umum", "");
        assertEquals(0, umum.getDiskonPersen());
        assertEquals(5, umum.getMaksJenisItem());
        assertEquals(15, new AnggotaKoperasi(2, "A", "", "12345", "SI").getMaksJenisItem());
    }

    @Test
    void produkSamaDigabungDiKeranjang() {
        Penjualan p = new Penjualan(new PelangganUmum(1, "Umum", ""), null);
        Produk mie = indomie();
        p.tambahDetail(mie, 2);
        p.tambahDetail(mie, 3);
        assertEquals(1, p.getDetail().size());
        assertEquals(5, p.getDetail().get(0).getJumlah());
    }

    @Test
    void setterMenolakNilaiTidakSah() {
        assertThrows(IllegalArgumentException.class, () -> new ProdukSatuan(1, "P1", " ", 1000, 1));
        assertThrows(IllegalArgumentException.class, () -> new ProdukSatuan(1, "P1", "Mie", 1000, -1));
        assertThrows(IllegalArgumentException.class, () -> new ProdukSatuan(1, "P1", "Mie", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new PelangganUmum(1, "", ""));
        assertThrows(IllegalArgumentException.class, () -> new PelangganUmum(1, "Budi", "abc"));
    }

    @Test
    void jumlahProdukSatuanHarusBulatDanPositif() {
        Produk mie = indomie();
        assertThrows(IllegalArgumentException.class, () -> mie.validasiJumlah(1.5));
        assertThrows(IllegalArgumentException.class, () -> mie.validasiJumlah(0));
        assertThrows(IllegalArgumentException.class, () -> new DetailPenjualan(mie, -1));
        beras().validasiJumlah(0.25);   // timbang boleh pecahan
    }

    @Test
    void anggotaWajibPunyaNimAngka() {
        assertThrows(IllegalArgumentException.class, () -> new AnggotaKoperasi(1, "A", "", "", "SI"));
        assertThrows(IllegalArgumentException.class, () -> new AnggotaKoperasi(1, "A", "", "abc12", "SI"));
    }

    @Test
    void factoryMembuatSubclassSesuaiJenis() {
        assertTrue(ModelFactory.produk(1, "A", "B", "TIMBANG", 1000, 1) instanceof ProdukTimbang);
        assertTrue(ModelFactory.produk(1, "A", "B", "SATUAN", 1000, 1) instanceof ProdukSatuan);
        assertTrue(ModelFactory.pelanggan(1, "A", "", "ANGGOTA", "12345", "SI") instanceof AnggotaKoperasi);
        assertTrue(ModelFactory.pelanggan(1, "A", "", "UMUM", null, null) instanceof PelangganUmum);
    }

    @Test
    void formatDanHash() {
        assertEquals("Rp1.234.567", Format.rupiah(1234567));
        assertEquals("1,5", Format.jumlah(1.5));
        assertEquals("4", Format.jumlah(4.0));
        assertEquals("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9", Hash.sha256("admin123"));
    }
}
