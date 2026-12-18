# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan

Pada minggu ini saya menambahkan validasi request, penanganan error API yang seragam, dan laporan jumlah aset per jenis. `AsetRequest` memakai anotasi Jakarta Validation, controller mengaktifkan `@Valid`, dan `GlobalExceptionHandler` mengubah error menjadi `KesalahanApi` dengan status HTTP yang sesuai.

Saya juga membuat endpoint `/api/laporan/aset-per-jenis` menggunakan stream dan `Collectors.groupingBy`. Repository tetap in-memory; database belum diperlukan.

## Keputusan desain

- Validasi umum memakai `@NotNull` untuk `jenis` dan `@NotBlank` untuk `kode` serta `nama`.
- Atribut khusus yang bergantung pada jenis tidak diberi `@NotNull` global. Factory memvalidasi atribut yang relevan setelah jenis diketahui.
- Error validasi field dipetakan ke map `kesalahan`, sedangkan error domain memakai `pesan`.
- Kode ganda menjadi HTTP 409; aset tidak ditemukan menjadi HTTP 404; input/domain invalid menjadi HTTP 400.
- Laporan memakai stream dengan grouping berdasarkan `aset.getJenis().name()`.
- Generics bermakna sudah tersedia melalui `KesalahanApi` yang memakai `Map<String, String>` untuk error per field; saya tidak menambah wrapper generik baru yang belum dipakai.

## Kendala

Yang perlu diperhatikan adalah urutan handler validasi dan exception domain. Validasi request terjadi sebelum service, sedangkan kapasitas negatif baru ditolak saat Factory/model memproses request. Keduanya harus menghasilkan bentuk JSON yang konsisten.

## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: anotasi validasi, `@Valid`, handler exception, laporan stream, dokumentasi, dan pengujian MockMvc.
- Prompt utama, diringkas berdasarkan topik pembahasan:
  1. "Penjelasan materi minggu 13 tentang REST API lanjutan dan modern OOP".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: atribut khusus tidak diwajibkan secara global karena kebutuhannya berbeda menurut jenis aset, validasi per jenis tetap ditangani Factory.
- Satu hal yang saya pahami lebih baik sekarang: `@Valid` menangani kesalahan format request sebelum service dijalankan, sedangkan aturan seperti kapasitas negatif ditangani oleh domain.

## Hasil pengujian
```
mvn install -DskipTests
mvn -pl api test "-Dgroups=week12 | week13"
```

13 tes lulus, 0 gagal/error/skipped. BUILD SUCCESS.

Jalankan web:
```
mvn install -DskipTests
mvn -pl api spring-boot:run
```

Buka:
http://localhost:8080/swagger-ui.html
http://localhost:8080/v3/api-docs

## Berkas terkait

- `api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetRequest.java`
- `api/src/main/java/id/ac/upb/asetpinjam/api/aset/AsetController.java`
- `api/src/main/java/id/ac/upb/asetpinjam/api/error/GlobalExceptionHandler.java`
- `api/src/main/java/id/ac/upb/asetpinjam/api/laporan/LaporanController.java`


## Praktikum API
### 1. POST aset

Endpoint:

```text
POST http://localhost:8080/api/aset
```

Body:

```json
{
  "jenis": "RUANG",
  "kode": "R001",
  "nama": "Lab Programing",
  "kapasitas": 40,
  "spesifikasi": null,
  "nomorInventaris": null,
  "laboratorium": null,
  "tingkatRisiko": null
}
```

Aset berhasil dibuat dengan kode `R001`.

![Bukti POST aset](assets/minggu-13-1.png)

### 2. GET semua aset

Endpoint:

```text
GET http://localhost:8080/api/aset
```

Endpoint ini menampilkan daftar aset yang sudah dibuat.

![Bukti GET aset](assets/minggu-13-2.png)

### 3. GET aset berdasarkan kode

Endpoint:

```text
GET http://localhost:8080/api/aset/R001
```

Endpoint ini menampilkan aset dengan kode `R001`.

![Bukti GET kode aset](assets/minggu-13-3.png)

### 4. Laporan aset per jenis

Endpoint:

```text
GET http://localhost:8080/api/laporan/aset-per-jenis
```

Endpoint ini menampilkan jumlah aset berdasarkan jenis, misalnya jumlah `RUANG`.

![Bukti laporan](assets/minggu-13-4.png)

### 5. DELETE aset

Endpoint:

```text
DELETE http://localhost:8080/api/aset/R001
```

Aset dengan kode `R001` berhasil dihapus dan API mengembalikan status `204 No Content`.

![Bukti DELETE aset](assets/minggu-13-5.png)
