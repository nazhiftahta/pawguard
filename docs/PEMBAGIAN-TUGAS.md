# Pembagian pekerjaan PawGuard

Pembagian ini mengikuti enam PIC pada proposal. Kode awal sudah tersedia pada `main`. Setiap anggota mengambil pekerjaan lanjutan di bawah, meninjau kode terkait, dan mencatat perubahan yang benar-benar dibuat sendiri.

| PIC | Branch | Pekerjaan dan bukti yang dapat didemokan |
|---|---|---|
| Nazhif Tahta ‘Aunillah | `feature/auth-admin` | Integrasi autentikasi, akun staf, ruang admin dan kapasitas shelter. Demo login dan dashboard admin. |
| Juandika Akmal Farros | `feature/animal-catalog` | Model Animal/Dog, biaya perawatan, CRUD dan filter katalog. Demo perubahan data dan biaya. |
| Azka Syamil Deswandi | `feature/medical-data` | JDBC, MedicalRecord, pencatatan dokter dan jadwal imunisasi, ekspor CSV. Demo catatan medis yang tersimpan. |
| Gabriel Dwight Wendell Siburian | `feature/adoption-flow` | Profil gaya hidup, skor kecocokan, pengajuan dan status adopsi. Demo dari akun adopter. |
| Farrel Vandin Ardiwinata | `feature/dashboard-ui` | Cat dan Bird, tampilan katalog, visualisasi dashboard dan antarmuka verifikasi. Demo keputusan admin. |
| Ghazy Abdad Taqiyuddin | `feature/volunteer-tasks` | Rabbit, CareTask, pengambilan dan penyelesaian tugas, durasi, pengujian dan dokumentasi. Demo tugas relawan. |

## Alur kerja tiap anggota

1. Clone repository jika belum memiliki salinan lokal. Buka folder hasil clone di NetBeans.
2. Jalankan perintah berikut, lalu ganti nama branch sesuai tabel.

```powershell
git switch main
git pull --ff-only origin main
git switch -c feature/nama-tugas
```

3. Kerjakan bagian yang ditugaskan. Periksa perubahan dengan `git status` dan `git diff`.
4. Tambahkan berkas yang benar-benar diubah, jalankan build, dan buat commit dengan pesan sesuai pekerjaan.

```powershell
git add path/ke/berkas
git commit -m "Implement medical record form and persistence"
git push -u origin feature/nama-tugas
```

5. Buat Pull Request menuju `main`. Cantumkan ringkasan, cara menjalankan, screenshot, dan hasil pengujian yang benar-benar dilakukan. Project Lead meninjau dan menggabungkan PR.
6. Setelah PR digabung, sinkronkan `main` sebelum memulai pekerjaan berikutnya.

## Bukti penilaian

Setiap anggota menyiapkan tautan PR dan commit, penjelasan kelas atau metode yang dikerjakan, serta demonstrasi fitur. Riwayat awal memiliki satu commit bersama. Pembagian di atas adalah rencana pekerjaan lanjutan. Jangan membuat commit kosong atau mengklaim kode lama sebagai pekerjaan baru.

Rubrik juga menilai penjelasan individu, pertanyaan logika dan coding langsung. Latih penjelasan konsep PBO, alur MVC, dan JDBC pada modul masing-masing. Lengkapi diagram kelas, dokumentasi, video demo, serta bukti SonarQube sesuai ketentuan kelas.
