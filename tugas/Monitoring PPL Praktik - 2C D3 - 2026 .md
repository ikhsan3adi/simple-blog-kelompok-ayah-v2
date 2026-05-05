# Monitoring PPL Praktik - 2C D3 - 2026

## Informasi Kelompok

| Nama Anggota          | Kelompok                |
| --------------------- | ----------------------- |
| Nazzala; Rahma; Zahra | alama (for reference)   |
| Ikhsan; Syahid; Alex  | kelompok ayah v2 (saya) |

Status:
- True: sudah
- False: belum

Time: waktu pengerjaan

---

## 1. Static Testing - Implementasi SonarQube

| Kelompok         | Status | Time     | Jml Bugs | Vulnerabilities | Code Smells |
| ---------------- | ------ | -------- | -------- | --------------- | ----------- |
| alama            | True   | 40 menit | 8        | 3               | 30          |
| kelompok ayah v2 | True   | 45 menit | 12       | 2               | 24          |

## 2. Dynamic Testing → White Box

### 2.1 Unit Testing (JUnit/Mockito)

| Kelompok         | Status | Time     | Jml Test Case | % Code Coverage                      |
| ---------------- | ------ | -------- | ------------- | ------------------------------------ |
| alama            | True   | 50 menit | 14            | 80%                                  |
| kelompok ayah v2 | True   | 45 menit | 43            | Instructions: 67% <br> Branches: 85% |

### 2.2 Integration Testing

| Kelompok         | Status | Time     | Jml Skenario (Lulus/Gagal) | Komponen diintegrasi                      |
| ---------------- | ------ | -------- | -------------------------- | ----------------------------------------- |
| alama            | True   | 40 menit | Lulus: 6<br>Gagal: 0       | Controller, Service, Repository, Database |
| kelompok ayah v2 | True   | 60 menit | Lulus: 7<br>Gagal: 0       | Controller, Service, Repository, Database |

---

## 3. Dynamic Testing → Black Box

### 3.1 Functional Testing

| Kelompok         | Status | Time     | Jml Skenario (Lulus/Gagal) |
| ---------------- | ------ | -------- | -------------------------- |
| alama            | True   | 30 menit | Lulus: 10<br>Gagal: 0      |
| kelompok ayah v2 | True   | 15 menit | Lulus: 14<br>Gagal: 0      |

### 3.2 Performance Testing

| Kelompok         | Status | Time     | Keterangan                                    |
| ---------------- | ------ | -------- | --------------------------------------------- |
| alama            | True   | 15 menit | Response Time: ±61 ms<br>Error Rate: 0%       |
| kelompok ayah v2 | True   | 10 menit | Response Time: avg 27 ms ms<br>Error Rate: 0% |

### 3.3 Security Testing

| Kelompok         | Status | Time     | Keterangan                                                                                                                                                                                                                                          |
| ---------------- | ------ | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| alama            | True   | 15 menit | Sistem berhasil menangani input karakter khusus (SQL Injection). Aplikasi tidak crash, tidak terjadi manipulasi query, dan hanya mengembalikan data yang valid.                                                                                     |
| kelompok ayah v2 | True   | 30 menit | SQL Injection: Sistem menggunakan Spring Data JPA yang secara otomatis meng-escape input <br> XSS: Input yang mengandung tag HTML di-handle sebagai plain text <br> Hardcoded Password: Sudah diperbaiki dengan environment variable ${DB_PASSWORD} |

### 3.4 Usability Testing

| Kelompok         | Status | Time     | Keterangan                                                                                                                                                                                                                                      |
| ---------------- | ------ | -------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| alama            | True   | 10 menit | Antarmuka aplikasi mudah dipahami, navigasi jelas, dan fitur dapat diakses dengan baik tanpa kendala.                                                                                                                                           |
| kelompok ayah v2 | True   | 15 menit | API endpoints konsisten dengan naming convention (GET /posts, POST /post). Error response menggunakan format JSON yang jelas dengan field "code" dan "message". Response time API rata-rata <50ms. Dokumentasi API lengkap di Bruno Collection. |

### 3.5 Compatibilty Testing

| Kelompok         | Status | Time     | Keterangan                                                                                                                                                         |
| ---------------- | ------ | -------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| alama            | True   | 10 menit | Aplikasi dapat berjalan dengan baik di Postman dan browser tanpa error, serta kompatibel dengan lingkungan pengujian.                                              |
| kelompok ayah v2 | True   | 15 menit | Aplikasi dapat berjalan dengan baik di Postman dan Bruno tanpa error. Compatible dengan MySQL database. Tested on Linux environment dengan Java 17 dan Maven 3.8+. |

### 3.6 Reliability Testing

| Kelompok         | Status | Time     | Keterangan                                                                                                                                                                       |
| ---------------- | ------ | -------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| alama            | True   | 10 menit | Pengujian menunjukkan bahwa sistem memiliki tingkat kestabilan yang baik, dimana request berulang tidak menyebabkan error dan performa tetap konsisten.                          |
| kelompok ayah v2 | True   | 15 menit | Sistem menunjukkan stabilitas tinggi dengan 50 request berulang (10x per endpoint). Tidak ada error atau degradation performa. Semua 42 unit test dan 7 integration test passed. |

### 3.7 Recovery Testing

| Kelompok         | Status | Time     | Keterangan                                                                                                                                                |
| ---------------- | ------ | -------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- |
| alama            | True   | 10 menit | Pengujian menunjukkan bahwa sistem dapat memulihkan kondisi setelah terjadi error tanpa mengalami crash, serta tetap berfungsi normal.                    |
| kelompok ayah v2 | True   | 10 menit | Sistem menangani error dengan baik: validasi null di service layer, HTTP 500 untuk database error, aplikasi tetap berjalan setelah exception tanpa crash. |

---

## 4. Dokumen Test Case

Konten Dokumen Test Case, memilih 10-15 skenario kombinasi yang paling mewakili fitur utama (Functional, Security, dan Integration)  dengan melampirkan struktur tabel berikut ini:
- Test Case ID (Kode unik, misal: TC-UI-01)
- Tipe Pengujian (Black-box / White-box)
- Deskripsi / Skenario (Apa yang mau diuji?)
- Pre-Condition (Syarat sebelum tes dimulai)
- Langkah Eksekusi (Steps) (Cara melakukan tes)
- Expected Result (Harapan sistem merespons seperti apa)
- Actual Result (Kenyataan saat sistem dites)
- Status (PASSED / FAILED)

<!-- akan dibuat -->

## 5. Laporan Hasil Analisa

- Slide 1: Judul & Anggota Tim
  - Nama Proyek (Audit Kualitas Spring-Simple Blog), Nama Kelompok, NIM.

- Slide 2: Executive Summary (Kesimpulan Eksekutif)
  - Deskripsi: 1 paragraf rangkuman tingkat kesehatan aplikasi.
  - Contoh Konten: "Berdasarkan pengujian statis dan dinamis, aplikasi Simple Blog belum siap rilis (Not Ready for Production). Ditemukan 1 celah keamanan kritis pada konfigurasi API dan kegagalan sistem menangani input kosong, meskipun logika bisnis dasar (Unit Test) sudah berjalan baik."

- Slide 3: Analisis Static Testing (SonarQube)
  - Konten Visual: Screenshot dashboard SonarQube (Quality Gate: Passed/Failed, Angka Bugs, Vuln, Smells).
  - Konten Analisis: Mahasiswa menyoroti 1 atau 2 temuan paling fatal dan menjelaskan artinya.
  - Contoh Konten: "Terdeteksi 45 Code Smells. Yang paling parah adalah banyak variabel yang dideklarasikan tapi tidak dipakai di PostController. Ini membuang-buang memori server."

- Slide 4: Analisis Dynamic Testing (White-Box)
  - Konten Visual: Screenshot test runner di IDE yang berwarna hijau/merah, atau angka Code Coverage (misal: 60% kode teruji).
  - Konten Analisis: "Kami membuat 5 skenario Integration Test. 4 Lulus, 1 Gagal. Kegagalan terjadi saat Service mencoba menyimpan data komentar dengan karakter Emoji (Database menolak format UTF-8 tersebut)."

- Slide 5: Analisis Dynamic Testing (Black-Box & Performance)
  - Konten Visual: Grafik Response Time dari JMeter atau rekap kelulusan dari Postman.
  - Konten Analisis: "Saat dilakukan Stress Testing dengan 100 user bersamaan (JMeter), aplikasi mulai melambat drastis dari 200ms menjadi 3000ms. Error rate 5%. Terbukti database lokal kewalahan menangani transaksi massal."

- Slide 6: Kesimpulan & Rekomendasi Perbaikan
  - Deskripsi: Tindakan nyata apa yang harus dilakukan developer besok pagi?
  - Contoh Konten: 
    1.  Developer harus menambahkan validasi @NotBlank di entitas Java agar UI tidak crash saat form kosong.
    2.  Hapus password hardcoded di application.properties sesuai temuan SonarQube.
    3.  Lakukan optimasi (indexing) pada database untuk mengatasi penurunan performa.

<!-- akan dibuat -->

## 6. Presentation / PPT

<!-- akan dibuat -->
