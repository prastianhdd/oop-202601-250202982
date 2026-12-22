# Catatan Minggu 14: Integrasi Individu

## Yang saya kerjakan

Pada minggu ini saya mulai menyambungkan API dengan DAO JDBC dan PostgreSQL. Saya membuat `JdbcAsetRepository` sebagai adapter dari `AsetRepository` ke `JdbcAsetDAO`, lalu mengaktifkannya hanya pada profile `jdbc` agar tes API in-memory minggu 12–13 tetap memakai repository yang disediakan dosen.

Saya juga menambahkan `Dockerfile`, `.dockerignore`, healthcheck PostgreSQL, serta service `api` pada `docker-compose.yml`. Endpoint peminjaman lengkap belum dibuat karena modul `api` belum menyediakan DTO/controller/service peminjaman; saya tidak mengarang kontrak endpoint baru di luar skeleton yang tersedia.

## Keputusan desain

- `JdbcAsetRepository` memakai `@Profile("jdbc")` dan `@Primary`. Profile default tetap menggunakan `InMemoryAsetRepository`; profile jdbc memakai PostgreSQL.
- DAO dari `core` tetap menjadi satu-satunya tempat SQL. Repository API hanya meneruskan operasi ke DAO.
- `docker-compose.yml` memakai host database `db`, bukan `localhost`, karena API berjalan di container terpisah.
- API menunggu PostgreSQL sehat melalui `healthcheck` dan `depends_on.condition: service_healthy`.
- Password database tetap dibaca dari `.env`; tidak ditulis ke Dockerfile atau compose.
- FR-1 aset sudah memiliki jalur CRUD JDBC melalui repository adapter. FR-2 sampai FR-6 belum memiliki endpoint API minggu 14 dan perlu dicatat sebagai pekerjaan tersisa.

## Kendala

- Tes API default membutuhkan repository in-memory, sedangkan runtime Docker membutuhkan JDBC. Profile Spring memisahkan dua kebutuhan tersebut.
- Container API tidak boleh memakai `localhost` untuk database. Nama service Compose `db` menjadi host JDBC.
- Build Docker membutuhkan `core` dan `api`, sehingga Dockerfile memakai multi-stage Maven build.

Kendala pribadi saat menjalankan Docker dan koneksi PostgreSQL: [isi sesuai pengalaman sendiri].

## Penggunaan AI

- Alat yang dipakai: Claude.
- Bagian yang dibantu AI: adapter repository JDBC, profile Spring, Dockerfile, Docker Compose healthcheck, dokumentasi, dan pemeriksaan build.
- Prompt utama, diringkas berdasarkan topik pembahasan:
  1. "Penjelasan materi minggu 14 tentang integrasi individu dan Docker Compose".
- Yang saya ubah atau tolak dari saran AI, dan alasannya: saya tidak membuat endpoint peminjaman baru karena skeleton controller/service peminjaman belum tersedia di modul API; bagian tersebut dicatat sebagai belum selesai, bukan diklaim selesai.
- Satu hal yang saya pahami lebih baik sekarang: profile Spring dapat memisahkan repository in-memory untuk tes dari repository JDBC untuk runtime Docker.

## Hasil pengujian

Tes end-to-end Docker belum dijalankan karena Docker/PostgreSQL belum aktif. Percobaan `mvn install -DskipTests` juga terhenti saat Maven memasang artifact core ke local repository karena file JAR sedang terkunci oleh Windows. Tidak ada klaim tes integrasi atau CI lulus.

Setelah Docker aktif, jalankan:

```powershell
Copy-Item .env.example .env
# isi DB_PASSWORD di .env
docker compose down -v
docker compose up --build
```

```text
PS C:\Users\PrastianHD\OneDrive\Dokumen\Ilmu Kom\Semester 3\OOP\oop-202601-250202982> docker compose down -v
[+] down 2/2
 ✔ Container oop-202601-250202982-db-1 Removed 0.1s
 ✔ Network oop-202601-250202982_default Removed 0.3s
PS C:\Users\PrastianHD\OneDrive\Dokumen\Ilmu Kom\Semester 3\OOP\oop-202601-250202982> docker compose up --build
[+] Building 482.4s (21/21) FINISHED 
 => [internal] load local bake definitions 0.0s
 => => reading from stdin 645B 0.0s
 => [internal] load build definition from Dockerfile 0.6s
 => => transferring dockerfile: 393B 0.0s
 => [internal] load metadata for docker.io/library/eclipse-temurin:21-jre 5.0s
 => [internal] load metadata for docker.io/library/maven:3-eclipse-temurin-21 9.9s
 => [auth] library/eclipse-temurin:pull token for registry-1.docker.io 0.0s
 => [auth] library/maven:pull token for registry-1.docker.io 0.0s
 => [internal] load .dockerignore 0.1s
 => => transferring context: 64B 0.0s
 => [build 1/8] FROM docker.io/library/maven:3-eclipse-temurin-21@sha256:f730a52ec8fe6a7d1de467e7e06f5dc002691ef6c631ef6b7fb166f56b6e1ba2 342.6s
 => => resolve docker.io/library/maven:3-eclipse-temurin-21@sha256:f730a52ec8fe6a7d1de467e7e06f5dc002691ef6c631ef6b7fb166f56b6e1ba2 0.0s
 => => sha256:9f3079cb05583bc7bafa1b729c08ac88777a27c8a93a7cbeacfbbe5595236fdc 154B / 154B 0.3s
 => => sha256:3da7e7fe2699774076d08b4eff16c40675c5d8a50fb8280cf8acb6a2d1aff124 881B / 881B 0.5s
 => => sha256:aa574a547312405047da576a257b8a89eed3306482deb249f1e14056aa190764 9.40MB / 9.40MB 45.0s
 => => sha256:619a61a7b2cb25e244ce03eb76b3383d088c985549cf767b8ddddee7e1873ad2 26.98MB / 26.98MB 85.6s
 => => sha256:78e594794b53497d1e5e7807ee23cacca13ec281911cc072be90fd532f61c938 2.46kB / 2.46kB 10.9s
 => => sha256:ef04798806ab313f17cd5684ab8ad0b1f70b70d565a74b28af32e560f82d237e 159B / 159B 0.3s
 => => sha256:0e20baa97572538fbca11a9f73b56a39b0baccd43066474d400801af39ef6a2e 158.45MB / 158.45MB 216.2s
 => => sha256:9a5b281a5d17877b8669dbe2497b47e5e5afdc43e59347bfc361bc48cbf25ca5 24.06MB / 24.06MB 82.1s
 => => extracting sha256:9a5b281a5d17877b8669dbe2497b47e5e5afdc43e59347bfc361bc48cbf25ca5 1.8s
 => => extracting sha256:0e20baa97572538fbca11a9f73b56a39b0baccd43066474d400801af39ef6a2e 4.9s
 => => extracting sha256:ef04798806ab313f17cd5684ab8ad0b1f70b70d565a74b28af32e560f82d237e 0.3s
 => => extracting sha256:78e594794b53497d1e5e7807ee23cacca13ec281911cc072be90fd532f61c938 0.2s
 => => extracting sha256:619a61a7b2cb25e244ce03eb76b3383d088c985549cf767b8ddddee7e1873ad2 2.6s
 => => extracting sha256:aa574a547312405047da576a257b8a89eed3306482deb249f1e14056aa190764 0.2s
 => => extracting sha256:3da7e7fe2699774076d08b4eff16c40675c5d8a50fb8280cf8acb6a2d1aff124 0.1s
 => => extracting sha256:9f3079cb05583bc7bafa1b729c08ac88777a27c8a93a7cbeacfbbe5595236fdc 0.0s
 => [internal] load build context 0.2s
 => => transferring context: 124.02kB 0.1s
 => [stage-1 1/3] FROM docker.io/library/eclipse-temurin:21-jre@sha256:29a28010cbba870b62ada5c495c258393aef8476c9ba886059de4901024bbd6b 204.1s
 => => resolve docker.io/library/eclipse-temurin:21-jre@sha256:29a28010cbba870b62ada5c495c258393aef8476c9ba886059de4901024bbd6b 0.0s
 => => sha256:8b57624ddccb995b389eece328582f77c3eac860d97b85518ee91e4b44e4852d 2.46kB / 2.46kB 0.4s
 => => sha256:e47a06f485bbdbc76e9878afd041f0bf74d0384807c52c8973c09eb4f460ed9e 158B / 158B 0.6s
 => => sha256:7665f818ddd2248c67cdf45e5b8142596baf1092aa85cebb35c24e28133d3ac5 53.23MB / 53.23MB 201.7s
 => => sha256:c2d34507a29aed8a4733f9f854cc7e81fa9cb27ee8c29923bfcd8770ff548b99 20.14MB / 20.14MB 106.2s
 => => sha256:061e132f606220c8d42ae98242ab863bbc69f6f6c8c843fe203da74664d22264 407B / 407B 1.3s
 => => sha256:07873f573b71b12308b6c7fe38318dd9970613a2c6bc77b3bfe5cb60a7bee04f 42.17MB / 42.17MB 169.7s
 => => extracting sha256:07873f573b71b12308b6c7fe38318dd9970613a2c6bc77b3bfe5cb60a7bee04f 2.9s
 => => extracting sha256:061e132f606220c8d42ae98242ab863bbc69f6f6c8c843fe203da74664d22264 0.0s
 => => extracting sha256:c2d34507a29aed8a4733f9f854cc7e81fa9cb27ee8c29923bfcd8770ff548b99 1.2s
 => => extracting sha256:7665f818ddd2248c67cdf45e5b8142596baf1092aa85cebb35c24e28133d3ac5 2.0s
 => => extracting sha256:e47a06f485bbdbc76e9878afd041f0bf74d0384807c52c8973c09eb4f460ed9e 0.0s
 => => extracting sha256:8b57624ddccb995b389eece328582f77c3eac860d97b85518ee91e4b44e4852d 0.0s
 => [stage-1 2/3] WORKDIR /app 11.7s
 => [build 2/8] WORKDIR /src 30.2s
 => [build 3/8] COPY pom.xml . 0.1s
 => [build 4/8] COPY core/pom.xml core/pom.xml 0.1s
 => [build 5/8] COPY api/pom.xml api/pom.xml 0.1s
 => [build 6/8] COPY core/src core/src 1.0s
 => [build 7/8] COPY api/src api/src 0.7s
 => [build 8/8] RUN mvn -pl api -am package -DskipTests 84.8s
 => [stage-1 3/3] COPY --from=build /src/api/target/*.jar app.jar 3.5s
 => exporting to image 6.5s
 => => exporting layers 3.8s
 => => exporting manifest sha256:9278b293efdf4cb31d914281bcba9bea439676ff4c4c631122321e882556114c 0.3s
 => => exporting config sha256:c26bc407f4e8a443ac64779abb0c9c2f4fc6c3169f7f8418a2af3486fb3c9755 0.3s
 => => exporting attestation manifest sha256:025410d6123535d2947e0ca25ecbfb08591de8535a2a6cb97aab7dacbe1b51c9 0.6s
 => => exporting manifest list sha256:37b78155fb620c63b62b44f51064006949680ed68f79690863d1dd8b8ac4f0d3 0.3s
 => => naming to docker.io/library/oop-202601-250202982-api:latest 0.0s
 => => unpacking to docker.io/library/oop-202601-250202982-api:latest 0.8s
 => resolving provenance for metadata file 0.0s
[+] up 4/4
 ✔ Image oop-202601-250202982-api Built 482.6s
 ✔ Network oop-202601-250202982_default Created 0.1s
 ✔ Container oop-202601-250202982-db-1 Created 0.3s
 ✔ Container oop-202601-250202982-api-1 Created 0.1s
Attaching to api-1, db-1
Container oop-202601-250202982-db-1 Waiting 
db-1 | PostgreSQL init process complete; ready for start up.
db-1 | 
db-1 | 2026-12-22 17:02:40.796 UTC [1] LOG: starting PostgreSQL 16.16 (Debian 16.16-1.pgdg13+1) on x86_64-pc-linux-gnu, compiled by gcc (Debian 14.2.0-19) 14.2.0, 64-bit
db-1 | 2026-12-22 17:02:40.797 UTC [1] LOG: listening on IPv4 address "0.0.0.0", port 5432
db-1 | 2026-12-22 17:02:40.797 UTC [1] LOG: listening on IPv6 address "::", port 5432
db-1 | 2026-12-22 17:02:40.806 UTC [1] LOG: listening on Unix socket "/var/run/postgresql/.s.PGSQL.5432"
db-1 | 2026-12-22 17:02:40.823 UTC [82] LOG: database system was shut down at 2026-12-22 17:02:40 UTC
db-1 | 2026-12-22 17:02:40.836 UTC [1] LOG: database system is ready to accept connections
Container oop-202601-250202982-db-1 Healthy 
```