# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan

Pada minggu ini saya menghubungkan model aset dari modul `core` ke REST API Spring Boot pada modul `api`. Saya melengkapi `AsetService` untuk membuat, mencari, mengambil semua, dan menghapus aset melalui `InMemoryAsetRepository`. Saya juga melengkapi `AsetController` agar endpoint HTTP mengembalikan status yang diminta, serta `GlobalExceptionHandler` untuk error aset yang tidak ditemukan dan input tidak valid.

Repository masih memakai memori sesuai tugas minggu 12. PostgreSQL dan Docker belum diperlukan pada minggu ini; perpindahan ke JDBC dilakukan pada integrasi minggu 14.

## Keputusan desain

- `AsetController` hanya mengurus HTTP dan meneruskan pekerjaan ke service.
- `AsetService` memetakan `AsetRequest` menjadi atribut `AsetFactory` sesuai `jenis`.
- Atribut yang tidak cocok untuk jenis tertentu dibiarkan tidak dipakai; Factory tetap memvalidasi atribut yang dibutuhkan jenis tersebut.
- `kapasitas` untuk RUANG diubah dengan `String.valueOf`; jika null, nilai menjadi string `"null"` dan ditolak oleh aturan kapasitas melalui exception.
- Kode ganda diperiksa di service dan menghasilkan `AsetSudahAdaException`.
- Error tidak ditemukan menghasilkan HTTP 404; IllegalArgumentException menghasilkan HTTP 400.
- Penyimpanan tetap in-memory agar tidak menambah kebutuhan database di minggu 12.

## Kendala

Bagian yang perlu diperhatikan adalah memisahkan tanggung jawab controller dan service. Controller tidak boleh membuat `Ruang`, `Laptop`, atau `AlatLab` langsung; semua pembuatan diteruskan ke `AsetFactory` di service.

Kendala pribadi saat mencoba endpoint lokal: [isi sesuai pengalaman sendiri].

## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: implementasi controller, service, mapping request ke `AsetFactory`, handler exception, dokumentasi, dan pengujian lokal.
- Prompt utama, diringkas berdasarkan topik pembahasan:
  1. "Penjelasan materi minggu 12 tentang REST API dasar Spring Boot".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya tetap memakai `InMemoryAsetRepository` sesuai dokumen minggu 12 dan tidak menghubungkannya ke PostgreSQL sebelum minggu integrasi.
- Satu hal yang saya pahami lebih baik sekarang: controller menerima request HTTP, sedangkan service menjalankan logika pembuatan dan pencarian aset.

## Hasil pengujian

Pengujian lokal pada 15 Desember 2026 menggunakan tes khusus minggu 12 menghasilkan **BUILD SUCCESS**: 6 tes, 0 gagal, 0 error, dan 0 skipped. Core dipasang ke local Maven repository terlebih dahulu karena modul API bergantung pada artifact core.

Perintah:

```powershell
mvn install -DskipTests
mvn -pl api test "-Dgroups=week12"
mvn -pl api spring-boot:run
```

Kemudian Test ke http://localhost:8080/swagger-ui/index.html#/

## Dokumentasi
![Bukti Running](assets/minggu-12-1.png)

---

![Bukti Running](assets/minggu-12-2.png)