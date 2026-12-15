# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan

Pada minggu ini saya menghubungkan object Java dengan PostgreSQL melalui JDBC. Saya melengkapi `JdbcAsetDAO` untuk menyimpan, mencari, membaca semua, memperbarui, dan menghapus aset. Saya juga melengkapi `JdbcPeminjamanDAO` untuk menyimpan, mencari, dan memperbarui status peminjaman.

SQL dipisahkan di dalam class DAO. Input diberikan melalui `PreparedStatement`, resource JDBC memakai try-with-resources, dan `SQLException` dibungkus menjadi `DataAksesException`.

## DB_PASSWORD

`DB_PASSWORD` adalah kata sandi lokal PostgreSQL untuk user database `asetpinjam`. Buat sendiri, misalnya password lokal yang kuat:

```env
DB_PASSWORD=kata-sandi-lokal-kuat
```

## Keputusan desain

- Hierarki aset dipetakan ke satu tabel `aset`; kolom khusus jenis lain dibiarkan `NULL`.
- Pembuatan object dari baris database menggunakan `AsetFactory`, bukan `new Ruang`/`new Laptop` langsung di method pembacaan utama.
- `JdbcPeminjamanDAO` menggunakan `AsetDAO` yang diberikan untuk memuat aset berdasarkan kode. Data peminjam dibaca melalui join tabel `peminjam`.
- Peminjam disimpan dengan `INSERT ... ON CONFLICT DO NOTHING` sebelum baris peminjaman. Peminjam yang sama tidak dibuat dua kali.
- `simpan` tetap membiarkan database menangani konflik ID aset/peminjaman, lalu membungkus `SQLException` sebagai `DataAksesException`.
- Tidak ada kode SQL di model atau service; SQL hanya ada pada class DAO.
- Tes database tidak dijalankan pada sesi ini karena Docker/PostgreSQL belum aktif. Saya akan menjalankannya sendiri setelah database tersedia.

## Kendala

Bagian yang perlu diperhatikan adalah mengubah kolom database menjadi tipe object yang benar. Kolom `jenis`, `status`, `kondisi`, dan `tingkat_risiko` dibaca sebagai nama enum, sedangkan timestamp diubah menjadi `LocalDateTime`.

## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: implementasi dua DAO, pemetaan baris database melalui `AsetFactory`, penjelasan PreparedStatement/try-with-resources, dokumentasi, dan panduan pengujian.
- Prompt utama, diringkas berdasarkan topik pembahasan:
  1. "Penjelasan materi minggu 11 tentang persistensi data DAO dan JDBC".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya memilih tidak menjalankan tes database karena Docker belum aktif. Saya akan menguji sendiri setelah PostgreSQL tersedia.
- Satu hal yang saya pahami lebih baik sekarang: DAO bertugas mengakses dan menyimpan data ke database, sedangkan model hanya mewakili data serta perilaku objek di dalam program.