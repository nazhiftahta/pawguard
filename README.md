# PawGuard Web

Aplikasi web shelter dengan Java 17, Servlet/JSP Jakarta, JDBC, MySQL, HTML, CSS, dan JavaScript. Dibungkus sebagai WAR untuk Tomcat 11. Katalog publik memakai palet terracotta/oranye gelap dan memperlihatkan profil hewan, pencarian, serta filter spesies.

## Jalankan dengan XAMPP dan Tomcat

1. Nyalakan MySQL di XAMPP. Impor `pawguard-mysql.sql` melalui tab Import phpMyAdmin untuk membuat database `pawguard` dan tabelnya.
2. Atur `PAWGUARD_DB_USER` dan `PAWGUARD_DB_PASSWORD` sesuai akun MySQL Anda. URL default: `jdbc:mysql://localhost:3306/pawguard?useSSL=false&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8`.
3. Untuk membuat admin pertama, sebelum Tomcat dimulai atur `PAWGUARD_BOOTSTRAP_ADMIN_USER` dan `PAWGUARD_BOOTSTRAP_ADMIN_PASSWORD` (minimal 10 karakter). Saat halaman katalog pertama kali dibuka, PawGuard membuat akun admin hanya jika username itu belum ada. Setelah akun dibuat, hapus variabel bootstrap dan restart Tomcat. Jangan memakai password contoh atau membagikan password melalui laporan/chat.
4. Buat WAR dengan `mvn clean package -DskipTests`, deploy `target/pawguard.war` ke Tomcat 11 atau jalankan proyek melalui NetBeans, lalu buka `http://localhost:8080/pawguard/`.

Tomcat 11 menyediakan Servlet 6.1. Connector/J 8.0.27 disertakan di `src/main/webapp/WEB-INF/lib`. phpMyAdmin digunakan untuk mengelola/memeriksa MySQL; aplikasi terhubung langsung ke MySQL. File SQLite lama tidak dihapus atau diimpor.

## Autentikasi dan otorisasi

- Katalog dapat dilihat tanpa login. Pendaftaran publik selalu membuat akun `ADOPTER`; formulir publik tidak menerima pilihan role.
- Semua aktor memakai `/login`. Sesudah autentikasi, `/dashboard` mengarahkan `ADMIN` ke `/admin/dashboard`, `VET` ke `/vet/dashboard`, `VOLUNTEER` ke `/volunteer/tasks`, dan `ADOPTER` ke `/animals`.
- Admin membuat akun dokter hewan/relawan dari `/admin/users`. Admin pertama dibuat satu kali melalui environment variables bootstrap di atas.
- `RoleAuthorizationFilter` memverifikasi role di server untuk namespace admin, vet, relawan, profil, dan adopsi. POST katalog memverifikasi lagi bahwa aktor adalah admin. Menyembunyikan tombol di UI bukan satu-satunya kontrol akses.
- Password baru memakai PBKDF2-HMAC-SHA256 dengan salt acak. Login juga menerima hash SHA-256 lama dan menaikkannya ke format baru setelah login berhasil jika panjang password memenuhi aturan baru.
- Sesi per pengguna memakai `HttpSession`, ID sesi dirotasi setelah login, sesi berakhir saat logout, seluruh POST memakai token CSRF, dan response diberi beberapa security header.

## Ruang operasional

Setelah login, buka ruang kerja sesuai peran. Admin mengelola katalog, tugas, verifikasi adopsi, ringkasan status dan ekspor CSV. Dokter mencatat pemeriksaan dan jadwal imunisasi. Relawan mengambil tugas lalu mencatat durasi penyelesaian. Adopter mengisi profil, melihat rekomendasi dan mengajukan adopsi. Kapasitas awal shelter adalah 100 hewan aktif dan tersimpan pada tabel `shelter_settings`.

Skema tambahan dibuat saat aplikasi membuka katalog. Pengguna MySQL memerlukan izin membuat dan mengubah tabel saat migrasi pertama. Gunakan cadangan sebelum memperbarui instalasi yang sudah berisi data.

Pembagian enam PIC dan alur Git terdapat di [docs/PEMBAGIAN-TUGAS.md](docs/PEMBAGIAN-TUGAS.md). Diagram kelas awal untuk implementasi ini ada di [docs/arsitektur.puml](docs/arsitektur.puml). Lengkapi diagram, dokumentasi demo, dan hasil SonarQube dengan bukti pengerjaan kelompok sebelum penilaian.

Tarif burung menggunakan Rp800 per kg sesuai spesifikasi awal di percakapan. Proposal menulis Rp8.000 per kg dan contoh Rp8.900 untuk 0,3 kg. Sepakati tarif akhir dengan dosen dan samakan kode, pengujian, serta laporan.

MVC memisahkan model/service/repository, Servlet controller, dan JSP view. Operasi database memakai JDBC `PreparedStatement` serta try-with-resources. JSTL/EL menampilkan data tanpa query/kalkulasi domain di JSP.
