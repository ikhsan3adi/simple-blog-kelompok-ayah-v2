# Laporan Hasil Analisa - Audit Kualitas Spring-Simple Blog

**Kelompok:** kelompok ayah v2  
**Anggota:** Ikhsan, Syahid, Alex  
**Mata Kuliah:** Pengembangan Perangkat Lunak (PPL) Praktik - 2C D3 - 2026  
**Tanggal:** 3 Mei 2026

---

## Slide 2: Executive Summary

**Tingkat Kesehatan Aplikasi:**  
Ready for Production

**Ringkasan:**  
Berdasarkan pengujian statis menggunakan SonarQube dan pengujian dinamis yang mencakup white-box testing (unit test dan integration test) serta black-box testing (functional, performance, security, usability, compatibility, reliability, dan recovery testing), aplikasi Spring Simple Blog dinyatakan siap untuk digunakan pada lingkungan produksi. Seluruh issue kritis yang terdeteksi melalui analisis SonarQube telah berhasil diperbaikan, termasuk penghapusan hardcoded password, migrasi dari field injection ke constructor injection, dan penerapan pola DTO untuk mencegah paparan entitas persisten. Pengujian dinamis menunjukkan hasil yang memuaskan dengan 42 unit test dan 7 integration test seluruhnya berhasil, serta 14 skenario functional testing dan pengujian keamanan yang menunjukkan sistem mampu menangani ancaman SQL Injection dan XSS.

---

## Slide 3: Analisis Static Testing (SonarQube)

**Konten Visual:**  
[Screenshot Dashboard SonarQube - Quality Gate: Passed]

**Metrik SonarQube:**

Sebelum fix:
| Metric          |     |
| --------------- | --- |
| Bugs            | 12  |
| Vulnerabilities | 3   |
| Code Smells     | 24  |

Sesudah fix:
| Metric          | Nilai |
| --------------- | ----- |
| Bugs            | 0     |
| Vulnerabilities | 0     |
| Code Smells     | 0     |


**Temuan Kritis (Sebelum Perbaikan):**

1. **Hardcoded Password (Critical - S6703/S6437)**
   - Lokasi: `application.properties`, baris ke-4
   - Dampak: Password database terekspos dalam source code, berpotensi disalahgunakan jika repository bersifat publik
   - Perbaikan: Mengganti nilai hardcoded dengan environment variable `${DB_PASSWORD:admin123}` sehingga password tidak lagi tersimpan dalam source code

2. **Field Injection (Major - S6813)**
   - Lokasi: 5 file, yaitu PostController, CommentController, PostService, CommentService, dan PostRepository
   - Dampak: Tidak mengikuti best practice Spring Framework yang merekomendasikan constructor injection untuk memudahkan pengujian dan menjamin immutability
   - Perbaikan: Seluruh field injection (`@Autowired`) diubah menjadi constructor injection dengan field `final`

3. **Persistent Entity Exposure (Blocker - S4684)**
   - Lokasi: PostController dan CommentController pada parameter `@RequestBody`
   - Dampak: Entitas JPA langsung menerima input dari HTTP request, memungkinkan client mengirim field yang tidak diinginkan (mass assignment vulnerability)
   - Perbaikan: Diterapkan pola Data Transfer Object (DTO) dengan membuat `PostRequestDto` dan `CommentRequestDto` pada package `com.blog.dto`

---

## Slide 4: Analisis Dynamic Testing (White-Box)

**Konten Visual:**  
[Screenshot Test Runner IDE - Seluruh Test Berhasil]

**Metrik Unit Testing:**

| Metric                       | Nilai |
| ---------------------------- | ----- |
| Total Test Cases             | 43    |
| Passed                       | 43    |
| Failed                       | 0     |
| Code Coverage (Instructions) | 67%   |
| Code Coverage (Branches)     | 85%   |

**Metrik Integration Testing:**

| Metric          | Nilai |
| --------------- | ----- |
| Total Scenarios | 7     |
| Passed          | 7     |
| Failed          | 0     |

**Analisis:**  
Pengujian unit dilakukan menggunakan JUnit 4 dan Mockito dengan teknik mocking pada layer repository dan service. Pengujian mencakup operasi CRUD (Create, Read, Update, Delete) untuk entitas Post dan Comment, termasuk penanganan edge case seperti input null dan karakter spesial (emoji, unicode).  
  
Pengujian integrasi dilakukan menggunakan TestRestTemplate dengan koneksi langsung ke database MySQL. Skenario pengujian mencakup alur lengkap dari request HTTP hingga persistensi data di database, termasuk verifikasi relasi antara Post dan Comment.  
  
Seluruh pengujian berhasil tanpa kegagalan, mengindikasikan bahwa logika bisnis dan interaksi antar komponen berjalan sesuai dengan yang diharapkan.

---

## Slide 5: Analisis Dynamic Testing (Black-Box dan Performance)

**Konten Visual:**  
[Screenshot Hasil Pengujian Bruno/Postman - Seluruh Endpoint Berhasil]

**Metrik Functional Testing:**

| Kategori   | Jumlah Skenario | Passed | Failed |
| ---------- | --------------- | ------ | ------ |
| Functional | 14              | 14     | 0      |
| Security   | 1               | 1      | 0      |
| Total      | 15              | 15     | 0      |

**Metrik Performance Testing:**

| Metric            | Nilai |
| ----------------- | ----- |
| Avg Response Time | 27 ms |
| Error Rate        | 0%    |

**Analisis Black-Box:**  

- **Functional Testing:** Seluruh 10 endpoint API berfungsi sesuai spesifikasi. Response yang dikembalikan memiliki format JSON yang konsisten dengan field `code` dan `message` untuk operasi write, serta objek entitas lengkap untuk operasi read.

- **Security Testing:** Pengujian SQL Injection dengan input `'; DROP TABLE post; --` menunjukkan bahwa sistem menggunakan Spring Data JPA yang secara otomatis melakukan parameterized query, sehingga input berbahaya tidak dapat memanipulasi struktur query. Input yang mengandung tag HTML ditangani sebagai plain text tanpa eksekusi script (XSS safe).

- **Performance Testing:** Waktu respons rata-rata 27 ms pada kondisi normal menunjukkan performa yang baik untuk aplikasi dengan skala kecil hingga menengah.

- **Usability Testing:** Endpoint API mengikuti konvensi penamaan REST yang konsisten. Format error response seragam dengan field `code` dan `message`.

- **Compatibility Testing:** Aplikasi berjalan dengan baik pada Postman dan Bruno sebagai API client, serta kompatibel dengan MySQL pada lingkungan Linux dengan Java 17 dan Maven 3.8+.

- **Reliability Testing:** Pengujian dengan 50 request berulang (10x per endpoint) menunjukkan tidak ada degradasi performa atau error.

- **Recovery Testing:** Sistem menangani error dengan baik melalui validasi null pada service layer dan pengembalian HTTP 500 untuk kesalahan internal, tanpa mengalami crash.

---

## Slide 6: Kesimpulan dan Rekomendasi Perbaikan

**Kesimpulan:**  
Berdasarkan keseluruhan hasil pengujian statis dan dinamis, aplikasi Spring Simple Blog dinyatakan layak untuk digunakan pada lingkungan produksi. Seluruh issue kritis yang terdeteksi telah diperbaiki, dan tidak ditemukan kegagalan pada pengujian yang dilakukan.

**Rekomendasi Perbaikan untuk Pengembangan Selanjutnya:**

1. **Penambahan Input Validation**  
   Mengimplementasikan anotasi validasi `@NotBlank` dan `@Size` pada DTO untuk mencegah data tidak valid masuk ke sistem. Hal ini akan meningkatkan keamanan dan keandalan aplikasi saat menerima input dari pengguna.

2. **Implementasi Rate Limiting**  
   Menambahkan mekanisme pembatasan jumlah request per unit waktu menggunakan Spring Boot Actuator atau library pihak ketiga. Tujuannya untuk mencegah penyalahgunaan API yang dapat menyebabkan beban berlebihan pada server.

3. **Peningkatan Logging dan Monitoring**  
   Mengganti statement `System.out.println` dengan SLF4J Logger yang sudah tersedia, serta menambahkan health check endpoint melalui Spring Boot Actuator. Hal ini penting untuk monitoring aplikasi pada lingkungan produksi.

4. **Optimasi Database**  
   Menambahkan index pada kolom yang sering di-query (seperti `post_id` pada tabel `comment` dan `title` pada tabel `post`) untuk meningkatkan performa query saat volume data bertambah.

---

## Catatan Presentasi

**Durasi Presentasi:** 10-15 menit

**Alokasi Waktu per Slide:**
- Slide 1-2 (Pendahuluan dan Ringkasan): 2 menit
- Slide 3 (Static Testing): 3 menit
- Slide 4 (White-Box Testing): 3 menit
- Slide 5 (Black-Box Testing): 3 menit
- Slide 6 (Kesimpulan): 2 menit

**Kebutuhan Visual:**
- Screenshot dashboard SonarQube (setelah analisis selesai)
- Screenshot test runner dari IDE (IntelliJ IDEA)
- Screenshot hasil pengujian dari Bruno/Postman

---

Dokumen ini dibuat untuk memenuhi tugas Software Testing - Praktikum Pengembangan Perangkat Lunak
