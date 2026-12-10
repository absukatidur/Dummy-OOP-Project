# SiUjian - Sistem Ujian Online

Aplikasi desktop Java (Swing) + MySQL untuk tugas akhir Pemrograman Berorientasi Objek.
Tanpa build tool: cukup JDK dan driver MySQL (.jar).

## Kebutuhan
- JDK 17 atau lebih baru
- MySQL 8 / MariaDB (misalnya dari XAMPP)
- Driver MySQL Connector/J (`mysql-connector-j-x.x.x.jar`), taruh di folder `lib/`
  (unduh di https://dev.mysql.com/downloads/connector/j/ , pilih "Platform Independent")

## Cara menjalankan
1. Jalankan MySQL.
2. Impor database (lewat phpMyAdmin tab Import, atau terminal):
   ```
   mysql -u root -p < db/schema.sql
   mysql -u root -p < db/seed.sql
   ```
3. Sesuaikan `db.properties` (user/password MySQL Anda).
4. Kompilasi dan jalankan:
   - Windows: klik `compile.bat`, lalu `run.bat`
   - Linux/Mac: `./compile.sh` lalu `./run.sh`

   Atau manual:
   ```
   javac -encoding UTF-8 -d out <semua file .java di src>
   java -cp "out;lib/*" siujian.Main      (Windows)
   java -cp "out:lib/*" siujian.Main      (Linux/Mac)
   ```

### Memakai NetBeans / IntelliJ (opsional)
Buat project Java biasa (bukan Maven/Gradle), jadikan folder `src` sebagai source folder,
tambahkan jar di `lib/` ke Libraries, set main class `siujian.Main`.
Pastikan working directory = folder project agar `db.properties` terbaca.

## Akun contoh (dari seed.sql)
| Peran     | Username | Password |
|-----------|----------|----------|
| Admin     | admin    | admin123 |
| Dosen     | dosen1   | dosen123 |
| Mahasiswa | mhs1     | mhs123   |
| Mahasiswa | mhs2     | mhs123   |

Seed sudah berisi satu ujian yang sedang dibuka ("Kuis 1 - Dasar OOP Java", 5 soal, 15 menit)
dan satu ujian berstatus Draft.

## Struktur kode
```
src/siujian/
  Main.java            titik masuk aplikasi
  model/               entitas: User (abstract) -> Mahasiswa, Dosen, Admin
                       Question (abstract) -> PilihanGanda, BenarSalah
                       Quiz, QuestionOption, Attempt, Answer, enum Role/Status/TipeSoal
  dao/                 akses database: BaseDAO<T> (interface generic), DatabaseConnection (Singleton),
                       UserDAO, QuizDAO, QuestionDAO, AttemptDAO, AnswerDAO
  service/             logika bisnis: AuthService, UserService, QuizService, ExamService,
                       Grading + AutoGradingService, QuizTimer (Runnable) + TimerListener
  exception/           LoginGagal, UjianTidakTersedia, WaktuHabis, Validasi, DataAccess
  util/PasswordUtil    hash password PBKDF2 + salt
  gui/                 LoginPage, DashboardPage (abstract) -> MahasiswaPage, DosenPage, AdminPage
db/                    schema.sql, seed.sql
docs/                  diagram PlantUML (class, EERD, ERD relasional, use case, sequence)
```

## Konsep OOP yang dipakai (untuk laporan)
| Konsep | Contoh di kode |
|---|---|
| Encapsulation | semua field `private` + getter/setter; `Attempt.addAnswer()` mengganti jawaban lama |
| Inheritance | `User` -> `Mahasiswa/Dosen/Admin`, `Question` -> `PilihanGanda/BenarSalah`, `DashboardPage` -> 3 halaman |
| Abstraction | abstract class `User`, `Question`, `DashboardPage`; interface `Grading`, `TimerListener`, `BaseDAO<T>` |
| Polymorphism | `getRole()`, `getNomorInduk()`, `validasiOpsi()`, `getOpsiUntukDitampilkan()` (PG mengacak opsi) |
| Interface + generic | `BaseDAO<T>` diimplementasi 4 DAO |
| Design pattern | Singleton (`DatabaseConnection`), Observer (`QuizTimer` -> `TimerListener`), Strategy (`Grading`), Factory (`Question.create`), DAO |
| Multithreading | `QuizTimer implements Runnable`, update GUI lewat `SwingUtilities.invokeLater` |
| Exception handling | 4 checked exception buatan sendiri + `DataAccessException` (unchecked) |
| Enum | `Role`, `StatusQuiz`, `StatusAttempt`, `TipeSoal` |

## Aturan bisnis
- Dosen: ujian baru berstatus **Draft**. Soal hanya bisa ditambah/diubah saat Draft.
  Publikasikan -> mahasiswa bisa mengerjakan sesuai jadwal. Tutup -> ujian selesai.
  Ujian hanya bisa dihapus saat Draft.
- Soal pilihan ganda: 2-5 pilihan, tepat 1 kunci. Benar/Salah: tepat 2 pilihan.
- Mahasiswa hanya bisa mengerjakan satu kali per ujian.
- Batas waktu = waktu mulai + durasi, tapi tidak melewati waktu tutup ujian.
- Jawaban disimpan setiap kali dipilih. Jika aplikasi tertutup, ujian bisa dilanjutkan
  selama waktu masih ada; jika waktu sudah habis, jawaban yang tersimpan dinilai otomatis (TIMEOUT).
- Nilai = (jumlah bobot soal benar / total bobot) x 100.
- Akun yang sudah punya data ujian tidak bisa dihapus.
