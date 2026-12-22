package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

/** Minggu 14: adapter repository API ke DAO JDBC dari modul core. */
@Repository
@Profile("jdbc")
@Primary
public class JdbcAsetRepository implements AsetRepository {

    private final JdbcAsetDAO dao = new JdbcAsetDAO(Koneksi::baru);

    @Override
    public void simpan(Aset aset) {
        dao.simpan(aset);
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        return dao.cariByKode(kode);
    }

    @Override
    public List<Aset> semua() {
        return dao.semua();
    }

    @Override
    public boolean hapus(String kode) {
        return dao.hapus(kode);
    }
}
