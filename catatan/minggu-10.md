# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan

Pada minggu ini saya melengkapi `AsetFactory.buat()` untuk membuat ruang, laptop, atau alat lab berdasarkan jenis dan atribut yang diberikan. Saya juga melengkapi `LayananDenda` agar menerima `AturanDenda` melalui constructor. Dengan demikian, pembuatan aset dipusatkan di factory, sedangkan pilihan perhitungan denda diberikan dari luar layanan.

Saya menambahkan delapan tes pada `Minggu10PatternMahasiswaTest`. Tes keputusan sebelumnya tetap dijalankan, termasuk batas waktu tidak bentrok, progresif setelah tujuh hari, dan jadwal yang ditolak/dibatalkan. Laporan singkat tersedia di `catatan/laporan-minggu-10.md`.

## Keputusan desain

- Factory menggunakan satu `switch` sesuai tiga jenis aset yang sudah tersedia. Tidak perlu membuat class factory terpisah untuk setiap jenis.
- Jumlah atribut, array atribut null, dan nilai atribut kosong diperiksa sebelum membuat object. Validasi identitas serta aturan khusus tetap memanfaatkan constructor model yang sudah ada.
- Kapasitas diubah dengan `Integer.parseInt`; risiko dengan `TingkatRisiko.valueOf`. Risiko harus memakai nama enum yang tepat, misalnya TINGGI, tanpa normalisasi otomatis.
- `LayananDenda` menyimpan satu strategi dalam field final. Layanan tidak membuat `DendaFlat` atau `DendaProgresif` sendiri.
- Strategi null, aset null, dan hari negatif ditolak dengan `IllegalArgumentException`.
- Tes dipilih untuk memeriksa input valid, input tidak valid, delegasi strategi, dan keputusan batas yang rawan salah.

## Kendala

Perbedaan yang perlu diperhatikan adalah Factory memilih object yang dibuat, sedangkan Strategy memilih perilaku perhitungan. Keduanya tidak menggantikan satu sama lain. Pengujian lambda juga membantu memastikan layanan benar-benar memakai strategi suntikan, bukan diam-diam menghitung dengan rumus tetap.


## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: implementasi `AsetFactory`, `LayananDenda`, delapan tes baru, pengujian lokal, panduan, dan draf laporan.
- Prompt utama, diringkas berdasarkan topik pembahasan:
  1. "Penjelasan materi minggu 10 tentang design pattern dan testing".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: [isi jika ada saran yang benar-benar diubah atau ditolak setelah memeriksa kode; tidak perlu mengarang penolakan].
- Satu hal yang saya pahami lebih baik sekarang: [jelaskan dengan bahasa sendiri setelah mencoba, misalnya mengapa layanan menerima interface melalui constructor].
