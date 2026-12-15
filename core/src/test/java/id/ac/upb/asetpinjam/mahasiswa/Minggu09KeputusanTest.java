package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week9")
class Minggu09KeputusanTest {

    @Test
    void ditolakDanDibatalkanTidakMenghalangiJadwal() {
        for (StatusPeminjaman status : new StatusPeminjaman[] {
                StatusPeminjaman.DITOLAK, StatusPeminjaman.DIBATALKAN}) {
            JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
            var lama = pinjam("lama", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
            if (status == StatusPeminjaman.DIBATALKAN) {
                lama.ubahStatus(StatusPeminjaman.DISETUJUI);
            }
            lama.ubahStatus(status);
            jadwal.tambah(lama);
            var baru = pinjam("baru", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 10, 12);

            assertThat(jadwal.bentrok(baru)).isFalse();
            jadwal.ajukan(baru);
            assertThat(jadwal.semuaUrutMulai()).containsExactly(lama, baru);
        }
    }

    @Test
    void diajukanTidakMenghabiskanKuotaLaptop() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        var peminjam = TestSupport.peminjam("P1");
        jadwal.ajukan(pinjam("1", peminjam, TestSupport.laptop("L-1"), 9, 11));
        jadwal.ajukan(pinjam("2", peminjam, TestSupport.laptop("L-2"), 9, 11));
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void disetujuiDanDipinjamMenghabiskanKuotaTanpaMengubahJadwalSaatGagal() {
        for (StatusPeminjaman status : new StatusPeminjaman[] {
                StatusPeminjaman.DISETUJUI, StatusPeminjaman.DIPINJAM}) {
            JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
            var peminjam = TestSupport.peminjam("P1");
            var lama = pinjam("1", peminjam, TestSupport.laptop("L-1"), 9, 11);
            lama.ubahStatus(StatusPeminjaman.DISETUJUI);
            if (status == StatusPeminjaman.DIPINJAM) {
                lama.ubahStatus(status);
            }
            jadwal.tambah(lama);
            var baru = pinjam("2", peminjam, TestSupport.laptop("L-2"), 9, 11);

            assertThatThrownBy(() -> jadwal.ajukan(baru))
                    .isInstanceOf(KuotaHabisException.class)
                    .hasMessageContaining("P1").hasMessageContaining("1");
            assertThat(jadwal.semuaUrutMulai()).containsExactly(lama);
            assertThat(baru.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
        }
    }

    @Test
    void statusSelainAktifTidakMenghabiskanKuota() {
        for (StatusPeminjaman status : StatusPeminjaman.values()) {
            if (status == StatusPeminjaman.DISETUJUI || status == StatusPeminjaman.DIPINJAM) {
                continue;
            }
            JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
            var peminjam = TestSupport.peminjam("P1");
            var lama = pinjam("1", peminjam, TestSupport.laptop("L-1"), 9, 11);
            lama.setStatusDariPenyimpanan(status);
            jadwal.tambah(lama);
            jadwal.ajukan(pinjam("2", peminjam, TestSupport.laptop("L-2"), 9, 11));
            assertThat(jadwal.semuaUrutMulai()).hasSize(2);
        }
    }

    @Test
    void semuaPasanganStatusMengikutiAturanDanGagalTanpaMengubahStatus() {
        for (StatusPeminjaman asal : StatusPeminjaman.values()) {
            for (StatusPeminjaman tujuan : StatusPeminjaman.values()) {
                var p = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
                p.setStatusDariPenyimpanan(asal);
                boolean sah = switch (asal) {
                    case DIAJUKAN -> tujuan == StatusPeminjaman.DISETUJUI || tujuan == StatusPeminjaman.DITOLAK;
                    case DISETUJUI -> tujuan == StatusPeminjaman.DIPINJAM || tujuan == StatusPeminjaman.DIBATALKAN;
                    case DIPINJAM -> tujuan == StatusPeminjaman.DIKEMBALIKAN || tujuan == StatusPeminjaman.TERLAMBAT;
                    case TERLAMBAT -> tujuan == StatusPeminjaman.DIKEMBALIKAN;
                    default -> false;
                };
                if (sah) {
                    p.ubahStatus(tujuan);
                    assertThat(p.getStatus()).isEqualTo(tujuan);
                } else {
                    assertThatThrownBy(() -> p.ubahStatus(tujuan))
                            .isInstanceOf(StatusTidakSahException.class)
                            .hasMessageContaining(asal.name()).hasMessageContaining(tujuan.name());
                    assertThat(p.getStatus()).isEqualTo(asal);
                }
            }
        }
    }

    @Test
    void inputNullDitolakTanpaMengubahData() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        var p = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        jadwal.tambah(p);
        assertThatThrownBy(() -> jadwal.ajukan(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> jadwal.bentrok(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> p.ubahStatus(null)).isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(StatusPeminjaman.DIAJUKAN);
        assertThat(jadwal.semuaUrutMulai()).containsExactly(p);
    }
}
