# Dokumen Test Case - Spring Simple Blog
## Kelompok: kelompok ayah v2 (Ikhsan; Syahid; Alex)

---

## Ringkasan

| Kategori                     | Jumlah Test Case | Status                  |
| ---------------------------- | ---------------- | ----------------------- |
| White-box (Unit Test)        | 5                | PASSED                  |
| White-box (Integration Test) | 3                | PASSED                  |
| Black-box (Functional)       | 3                | PASSED                  |
| Black-box (Security)         | 1                | PASSED                  |
| **Total**                    | **12**           | **12 PASSED, 0 FAILED** |

---

## Tabel Test Case

| Test Case ID | Tipe Pengujian | Deskripsi / Skenario                                                 | Pre-Condition                              | Langkah Eksekusi (Steps)                                                                                                                     | Expected Result                                                       | Actual Result                                                   | Status |
| ------------ | -------------- | -------------------------------------------------------------------- | ------------------------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------- | --------------------------------------------------------------- | ------ |
| TC-UNIT-01   | White-box      | Unit Test: Membuat post baru dengan data valid                       | Service dan Repository di-mock             | 1. Buat objek Post dengan data valid<br>2. Mock repository.save() mengembalikan Post yang tersimpan<br>3. Panggil postService.savePost(post) | Method mengembalikan `true` dan repository.save() dipanggil 1 kali    | Method mengembalikan `true`, repository.save() dipanggil 1 kali | PASSED |
| TC-UNIT-02   | White-box      | Unit Test: Membuat post dengan input null                            | Service dan Repository di-mock             | 1. Panggil postService.savePost(null)                                                                                                        | Method mengembalikan `false` tanpa memanggil repository               | Method mengembalikan `false`, repository.save() tidak dipanggil | PASSED |
| TC-UNIT-03   | White-box      | Unit Test: Update post dengan data valid                             | Post existing di database                  | 1. Mock repository.findOneById() mengembalikan Post existing<br>2. Panggil postService.updatePost(post)                                      | Method mengembalikan `true` dan repository.save() dipanggil           | Method mengembalikan `true`, data berhasil diupdate             | PASSED |
| TC-UNIT-04   | White-box      | Unit Test: Membuat komentar dengan karakter spesial (emoji, unicode) | Service dan Repository di-mock             | 1. Buat komentar dengan emoji "Great post! 🔥🚀👍"<br>2. Panggil commentService.saveComment()                                                   | Method mengembalikan `true` dan komentar tersimpan                    | Method mengembalikan `true`, emoji berhasil disimpan            | PASSED |
| TC-UNIT-05   | White-box      | Unit Test: Get komentar berdasarkan post_id                          | Repository di-mock dengan list komentar    | 1. Mock repository.findAllByPostIdOrderByRegDateDesc()<br>2. Panggil commentService.getCommentList(postId)                                   | Mengembalikan list komentar terurut descending                        | Mengembalikan list komentar dengan urutan benar                 | PASSED |
| TC-INT-01    | White-box      | Integration Test: Full flow Create Post → Database                   | Database MySQL running                     | 1. Kirim POST request ke /post dengan JSON body<br>2. Verifikasi response API<br>3. Query database untuk memastikan data tersimpan           | Response status 200 dengan code: 200, data tersimpan di database      | Response 200, post tersimpan dengan data lengkap                | PASSED |
| TC-INT-02    | White-box      | Integration Test: Full flow Update Post → Database                   | Post existing di database                  | 1. Buat post terlebih dahulu<br>2. Kirim PUT request ke /post dengan data update<br>3. Verifikasi data di database berubah                   | Response status 200, data di database terupdate                       | Response 200, title dan content berhasil diupdate               | PASSED |
| TC-INT-03    | White-box      | Integration Test: Full flow Create Post + Add Comment                | Database MySQL running                     | 1. Buat post via API<br>2. Tambahkan komentar ke post tersebut via /comment<br>3. Verifikasi komentar tersimpan dengan post_id benar         | Response 200 untuk kedua API, komentar terkait dengan post yang benar | Post dan komentar tersimpan, relasi post_id benar               | PASSED |
| TC-FUNC-01   | Black-box      | Functional Test: Get All Posts via API                               | Server running, minimal 2 post di database | 1. Kirim GET request ke /posts<br>2. Verifikasi response body                                                                                | Response status 200 dengan array JSON berisi semua post               | Response 200, mengembalikan list post dengan format JSON        | PASSED |
| TC-FUNC-02   | Black-box      | Functional Test: Search Posts by Title                               | Server running, data test tersedia         | 1. Kirim GET request ke /posts/search/title?query=Test<br>2. Verifikasi hasil pencarian                                                      | Response 200 dengan list post yang mengandung "Test" di title         | Response 200, list filtered sesuai query                        | PASSED |
| TC-FUNC-03   | Black-box      | Functional Test: Delete Post via API                                 | Post dengan ID 1 tersedia di database      | 1. Kirim DELETE request ke /post?id=1<br>2. Verifikasi response<br>3. Verifikasi post tidak ada di database                                  | Response 200 dengan code: 200, post terhapus dari database            | Response 200, post berhasil dihapus, query return null          | PASSED |
| TC-SEC-01    | Black-box      | Security Test: Input SQL Injection pada search query                 | Server running                             | 1. Kirim GET request dengan query: "'; DROP TABLE post; --"<br>2. Periksa response dan struktur database                                     | Aplikasi tidak crash, tidak ada manipulasi query, data tetap aman     | Response 200 (empty list), tabel post masih ada, sistem aman    | PASSED |

---

## Detail Tambahan

### 1. White-box Testing (Unit + Integration)
- **Framework**: JUnit 4, Mockito, MockMvc
- **Total Test Case**: 42 unit test + 7 integration test
- **Code Coverage**: Instructions 67%, Branches 85%
- **Lokasi Kode**: 
  - Unit: `src/test/java/com/blog/service/`, `src/test/java/com/blog/controller/`
  - Integration: `src/test/java/com/blog/integration/`

### 2. Black-box Testing (Functional + Security)
- **Tools**: Bruno/Postman untuk API testing
- **Base URL**: http://localhost:8080/
- **Collection**: `tugas/bruno_collection/Simple Blog API/`

### 3. Temuan Security Testing
- **SQL Injection**: Sistem menggunakan Spring Data JPA yang secara otomatis meng-escape input
- **XSS**: Input yang mengandung tag HTML di-handle sebagai plain text
- **Hardcoded Password**: Sudah diperbaiki dengan environment variable `${DB_PASSWORD}`

### 4. Endpoint API yang Diuji

| Method | Endpoint                        | Deskripsi            |
| ------ | ------------------------------- | -------------------- |
| GET    | /posts                          | Get semua post       |
| GET    | /post?id={id}                   | Get post by ID       |
| POST   | /post                           | Create post baru     |
| PUT    | /post                           | Update post          |
| DELETE | /post?id={id}                   | Delete post          |
| GET    | /posts/search/title?query={q}   | Search by title      |
| GET    | /posts/search/content?query={q} | Search by content    |
| GET    | /comments?post_id={id}          | Get komentar by post |
| POST   | /comment                        | Create komentar      |
| DELETE | /comment?id={id}                | Delete komentar      |

---

## Kesimpulan

Semua 12 test case yang direncanakan telah **BERHASIL (PASSED)**. Aplikasi Spring Simple Blog telah memenuhi requirement functional dan keamanan dasar. Rekomendasi untuk production:

1. ✅ Tambahkan input validation (@NotBlank, @Size) di DTO
2. ✅ Implementasikan rate limiting untuk API endpoints
3. ✅ Setup monitoring dan logging (Spring Boot Actuator)

---

*Dokumen ini dibuat untuk memenuhi tugas Software Testing - Praktikum PPL*

