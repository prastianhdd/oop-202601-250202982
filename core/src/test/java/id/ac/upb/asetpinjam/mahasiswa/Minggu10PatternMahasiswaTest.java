package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class Minggu10PatternMahasiswaTest {

    @Test
    void factoryMeneruskanDataKetigaJenis() {
        var ruang = (Ruang) AsetFactory.buat(JenisAset.RUANG, "R", "Aula", "20");
        var laptop = (Laptop) AsetFactory.buat(JenisAset.LAPTOP, "L", "Laptop", "i5", "INV-1");
        var alat = (AlatLab) AsetFactory.buat(JenisAset.ALAT_LAB, "A", "Alat", "Kimia", "SEDANG");
        assertThat(ruang.getKode()).isEqualTo("R");
        assertThat(ruang.getNama()).isEqualTo("Aula");
        assertThat(ruang.getKapasitas()).isEqualTo(20);
        assertThat(laptop.getSpesifikasi()).isEqualTo("i5");
        assertThat(laptop.getNomorInventaris()).isEqualTo("INV-1");
        assertThat(alat.getLaboratorium()).isEqualTo("Kimia");
        assertThat(alat.getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
    }

    @Test
    void factoryMenolakJumlahAtributKurangDanLebih() {
        for (JenisAset jenis : JenisAset.values()) {
            assertThatThrownBy(() -> AsetFactory.buat(jenis, "X", "Aset"))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> AsetFactory.buat(jenis, "X", "Aset", "1", "2", "3"))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void factoryMenolakNullDanAtributKosong() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X", "Aset", "1"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "X", "Aset", (String[]) null))
                .isInstanceOf(IllegalArgumentException.class);
        for (String nilai : new String[] {null, "", "   "}) {
            assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L", "Laptop", "i5", nilai))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void factoryMenolakKapasitasTidakValid() {
        for (String kapasitas : new String[] {"0", "-1", "banyak", "1.5", "2147483648"}) {
            assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R", "Aula", kapasitas))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Test
    void factoryMenolakRisikoDanIdentitasTidakValid() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "A", "Alat", "Lab", "TINGGI-SEKALI"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, null, "Aula", "10"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R", " ", "10"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananMemakaiParameterDanHasilStrategiSuntikan() {
        var ruang = new Ruang("R", "Aula", 10);
        var layanan = new LayananDenda((aset, hari) -> {
            assertThat(aset).isSameAs(ruang);
            assertThat(hari).isEqualTo(8);
            return 123L;
        });
        assertThat(layanan.hitung(ruang, 8)).isEqualTo(123L);
    }

    @Test
    void layananMenolakInputTidakValidSebelumMemanggilStrategi() {
        assertThatThrownBy(() -> new LayananDenda(null)).isInstanceOf(IllegalArgumentException.class);
        var layanan = new LayananDenda((aset, hari) -> {
            throw new AssertionError("Strategi tidak boleh dipanggil untuk input tidak valid");
        });
        assertThatThrownBy(() -> layanan.hitung(null, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> layanan.hitung(new Ruang("R", "Aula", 10), -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void strategiLayananMengikutiAsumsiProgresifTujuhHari() {
        var ruang = new Ruang("R", "Aula", 10);
        var flat = new LayananDenda(new DendaFlat());
        var progresif = new LayananDenda(new DendaProgresif());
        assertThat(progresif.hitung(ruang, 0)).isZero();
        assertThat(progresif.hitung(ruang, 7)).isEqualTo(flat.hitung(ruang, 7));
        assertThat(progresif.hitung(ruang, 8)).isEqualTo(flat.hitung(ruang, 9));
        assertThat(progresif.hitung(ruang, 30)).isEqualTo(flat.hitung(ruang, 53));
    }
}
