# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Pada minggu ini saya menerapkan exception untuk menolak pengajuan yang bentrok, kuota laptop yang habis, dan perubahan status yang tidak sah. Constructor tiga exception diubah agar pesannya menunjukkan data penyebab masalah. Saya juga melengkapi `Peminjaman.ubahStatus()` dan `JadwalPeminjaman.ajukan()`.

Pemeriksaan dilakukan sebelum data diubah. Jika pengajuan ditolak, daftar jadwal tetap sama. Jika perpindahan status tidak sah, status sebelumnya tetap dipertahankan.

## Keputusan desain

- Exception tetap menjadi turunan `AsetPinjamException` yang disediakan dosen. Tidak perlu membuat hierarki exception baru.
- Pesan bentrok menyebut kode aset, pesan kuota menyebut ID peminjam dan angka kuota, pesan status menyebut asal dan tujuan.
- Saya memilih agar pengajuan berstatus DITOLAK atau DIBATALKAN tidak menghalangi jadwal. Catatan lamanya tetap disimpan, tetapi dilewati saat pemeriksaan bentrok. Pilihan ini dicatat pada A-03 di `docs/asumsi.md`.
- DIAJUKAN tidak dihitung dalam kuota laptop. Hanya DISETUJUI dan DIPINJAM yang dihitung, mengikuti aturan pasti minggu 9.
- Pemeriksaan kuota berlaku untuk laptop milik peminjam ber-ID sama. Ruang dan alat lab tidak terkena kuota laptop.
- Urutan `ajukan()` adalah validasi input, pemeriksaan bentrok, pemeriksaan kuota, lalu penambahan. Pengajuan berhasil tidak otomatis mengubah status menjadi DISETUJUI.
- Batas waktu pada A-01 tetap berlaku: selesai tepat saat peminjaman berikutnya mulai tidak bentrok.

## Kendala

Bagian pentingnya bukan hanya melempar exception, tetapi memastikan kegagalan tidak meninggalkan perubahan sebagian. Karena itu, assignment status dan penambahan jadwal ditempatkan setelah semua pemeriksaan berhasil.


## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: implementasi tiga exception, perubahan status, pengajuan dan penyaringan jadwal batal/ditolak, tes tambahan, pengujian lokal, serta panduan penjelasan kode.
- Prompt utama, diringkas berdasarkan topik pembahasan:
  1. "Penjelasan materi minggu 09 tentang exception handling".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya memilih opsi DITOLAK/DIBATALKAN tidak menghalangi jadwal. Alasannya, pengajuan yang sudah ditolak atau dibatalkan tidak lagi memesan aset. Pengecualian tersebut dicatat agar berbeda jelas dari aturan pasti dosen.
- Satu hal yang saya pahami lebih baik sekarang: [jelaskan dengan bahasa sendiri setelah mencoba, misalnya mengapa `status = baru` harus diletakkan setelah validasi].