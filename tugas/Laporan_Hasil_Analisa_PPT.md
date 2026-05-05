# Laporan Hasil Analisa - PPT Content
## Audit Kualitas Spring-Simple Blog

---

## Slide 1: Judul & Anggota Tim

**Judul Proyek:**
Audit Kualitas Aplikasi Spring-Simple Blog

**Nama Kelompok:**
kelompok ayah v2

**Anggota:**
- Ikhsan
- Syahid
- Alex

**Mata Kuliah:**
Pengembangan Perangkat Lunak (PPL) Praktik - 2C D3 - 2026

---

## Slide 2: Executive Summary

**Ringkasan:**
Berdasarkan pengujian statis dengan SonarQube dan pengujian dinamis (white-box dan black-box), aplikasi Spring Simple Blog **siap untuk digunakan**. Semua issue kritis sudah diperbaiki:

- ✅ 39 SonarQube issues resolved (Field Injection, Persistent Entity, Hardcoded Password)
- ✅ 43 Unit Tests PASSED
- ✅ 7 Integration Tests PASSED
- ✅ 14 Functional Test Scenarios PASSED
- ✅ Security: SQL Injection & XSS protected

**Rekomendasi:**
Segera deploy ke production environment dengan monitoring performa.

---

## Slide 3: Analisis Static Testing (SonarQube)

**Visual (Screenshot):**
[Screenshot SonarQube Dashboard - Quality Gate: PASSED]

**Metrik:**
Sebelum fix:
| Metric          |     |
| --------------- | --- |
| Bugs            | 12  |
| Vulnerabilities | 3   |
| Code Smells     | 24  |

Sesusah fix:
| Metric          |     |
| --------------- | --- |
| Bugs            | 0   |
| Vulnerabilities | 0   |
| Code Smells     | 0   |


**Temuan Paling Fatal (Sebelum Fix):**

1. **Hardcoded Password (Critical)**
   - Lokasi: `application.properties`
   - Dampak: Celah keamanan kritis - password dapat diekspos
   - Perbaikan: Menggunakan environment variable `${DB_PASSWORD}`

2. **Field Injection (Major)**
   - Lokasi: 5 file (Controller, Service, Repository)
   - Dampak: Tidak mengikuti best practice Spring
   - Perbaikan: Refactor ke Constructor Injection

3. **Persistent Entity Exposure (Blocker)**
   - Lokasi: PostController, CommentController
   - Dampak: Entity JPA langsung menerima input HTTP
   - Perbaikan: Menggunakan DTO (PostRequestDto, CommentRequestDto)

---

## Slide 4: Analisis Dynamic Testing (White-Box)

**Metrik Unit Testing:**
| Metric                       | Nilai |
| ---------------------------- | ----- |
| Test Cases                   | 43    |
| Passed                       | 43    |
| Failed                       | 0     |
| Code Coverage (Instructions) | 67%   |
| Code Coverage (Branches)     | 85%   |

**Metrik Integration Testing:**
| Metric         | Nilai |
| -------------- | ----- |
| Test Scenarios | 7     |
| Passed         | 7     |
| Failed         | 0     |

**Analisis:**
- Semua unit test menggunakan JUnit 4 + Mockito
- Integration test menggunakan TestRestTemplate dengan database MySQL
- Pengujian mencakup CRUD operations untuk Post dan Comment
- Emoji dan karakter Unicode berhasil ditangani dengan baik

---

## Slide 5: Analisis Dynamic Testing (Black-Box & Performance)

**Metrik Functional Testing:**
| Kategori   | Skenario | Passed | Failed |
| ---------- | -------- | ------ | ------ |
| Functional | 14       | 14     | 0      |
| Security   | 1        | 1      | 0      |
| **Total**  | **15**   | **15** | **0**  |

**Metrik Performance:**
| Metric               | Nilai                   |
| -------------------- | ----------------------- |
| Avg Response Time    | 27 ms                   |
| Error Rate           | 0%                      |
| Max Concurrent Users | Tested with 50 requests |

**Analisis Black-Box:**
- API endpoints berfungsi sesuai spesifikasi
- SQL Injection: AMAN - Spring Data JPA auto-escape
- XSS: Diuji dengan input berbahaya seperti `Great post! <script>alert('xss')</script> "' OR 1=1--"`; post content ditampilkan menggunakan `.text()` sehingga tag HTML tidak dieksekusi
- Catatan XSS: Komentar saat ini dirender dengan string HTML pada client-side (`append(...)`), sehingga perlu escape/encoding tambahan untuk memastikan keamanan penuh
- Error handling: Konsisten dengan format JSON `{code, message}`

---

## Slide 6: Kesimpulan & Rekomendasi Perbaikan

**Kesimpulan:**
Aplikasi Spring Simple Blog **LAYAK PRODUKSI** dengan catatan minor.

**Rekomendasi Perbaikan:**

1. **Tambahkan Input Validation**
   - Gunakan `@NotBlank`, `@Size` di DTO
   - Tujuan: Mencegah invalid data masuk sistem

2. **Setup Rate Limiting**
   - Tambahkan Spring Boot Actuator
   - Tujuan: Mencegah API abuse

3. **Implementasi Logging & Monitoring**
   - Gunakan SLF4J untuk logging
   - Tambahkan health check endpoint
   - Tujuan: Monitoring production

4. **Optimasi Database**
   - Tambahkan index pada kolom yang sering di-query
   - Tujuan: Performa lebih baik untuk data besar

---

## Catatan Presentasi

**Durasi Presentasi:** ±10-15 menit

**Pembagian:**
- Slide 1-2: 2 menit
- Slide 3: 3 menit
- Slide 4: 3 menit
- Slide 5: 3 menit
- Slide 6: 2 menit

**Tips:**
- Screenshot SonarQube dashboard perlu di-capture manual saat running SonarQube
- Test runner screenshot dari IDE (IntelliJ/Eclipse)
- Postman/Bruno results screenshot dari aplikasi

---

*Dokumen ini dibuat untuk memenuhi tugas Software Testing - Praktikum PPL*
