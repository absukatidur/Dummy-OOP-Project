CREATE DATABASE IF NOT EXISTS siujian CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE siujian;

CREATE TABLE IF NOT EXISTS users (
  id_user INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(120) NOT NULL,
  username VARCHAR(60) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS admin (id_user INT PRIMARY KEY,
  CONSTRAINT fk_admin_user FOREIGN KEY(id_user) REFERENCES users(id_user) ON DELETE CASCADE) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS dosen (id_user INT PRIMARY KEY,
  CONSTRAINT fk_dosen_user FOREIGN KEY(id_user) REFERENCES users(id_user) ON DELETE CASCADE) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS mahasiswa (id_user INT PRIMARY KEY,
  CONSTRAINT fk_mhs_user FOREIGN KEY(id_user) REFERENCES users(id_user) ON DELETE CASCADE) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mata_kuliah (
  id_matkul INT AUTO_INCREMENT PRIMARY KEY,
  id_dosen INT NOT NULL,
  kode_matkul VARCHAR(30) NOT NULL UNIQUE,
  nama_matkul VARCHAR(150) NOT NULL,
  CONSTRAINT fk_matkul_dosen FOREIGN KEY(id_dosen) REFERENCES dosen(id_user)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mahasiswa_matkul (
  id_mahasiswa INT NOT NULL,
  id_matkul INT NOT NULL,
  PRIMARY KEY(id_mahasiswa,id_matkul),
  CONSTRAINT fk_mm_mhs FOREIGN KEY(id_mahasiswa) REFERENCES mahasiswa(id_user) ON DELETE CASCADE,
  CONSTRAINT fk_mm_matkul FOREIGN KEY(id_matkul) REFERENCES mata_kuliah(id_matkul) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS quizzes (
  id_quiz INT AUTO_INCREMENT PRIMARY KEY,
  id_matkul INT NOT NULL,
  judul VARCHAR(180) NOT NULL,
  deskripsi TEXT,
  durasi INT NOT NULL,
  status ENUM('DRAFT','PUBLISHED') NOT NULL DEFAULT 'DRAFT',
  CONSTRAINT fk_quiz_matkul FOREIGN KEY(id_matkul) REFERENCES mata_kuliah(id_matkul) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS questions (
  id_question INT AUTO_INCREMENT PRIMARY KEY,
  id_quiz INT NOT NULL,
  pertanyaan TEXT NOT NULL,
  tipe_soal ENUM('PILIHAN_GANDA','BENAR_SALAH') NOT NULL,
  CONSTRAINT fk_question_quiz FOREIGN KEY(id_quiz) REFERENCES quizzes(id_quiz) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS question_options (
  id_option INT AUTO_INCREMENT PRIMARY KEY,
  id_question INT NOT NULL,
  teks_pilihan TEXT NOT NULL,
  is_correct BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_option_question FOREIGN KEY(id_question) REFERENCES questions(id_question) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS attempts (
  id_attempt INT AUTO_INCREMENT PRIMARY KEY,
  id_mahasiswa INT NOT NULL,
  id_quiz INT NOT NULL,
  waktu_mulai DATETIME NOT NULL,
  batas_waktu DATETIME NOT NULL,
  waktu_selesai DATETIME NULL,
  nilai DECIMAL(5,2) NOT NULL DEFAULT 0,
  status ENUM('IN_PROGRESS','SUBMITTED','TIME_UP') NOT NULL DEFAULT 'IN_PROGRESS',
  UNIQUE KEY uq_attempt_student_quiz(id_mahasiswa,id_quiz),
  CONSTRAINT fk_attempt_mhs FOREIGN KEY(id_mahasiswa) REFERENCES mahasiswa(id_user) ON DELETE CASCADE,
  CONSTRAINT fk_attempt_quiz FOREIGN KEY(id_quiz) REFERENCES quizzes(id_quiz) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS answers (
  id_answer INT AUTO_INCREMENT PRIMARY KEY,
  id_attempt INT NOT NULL,
  id_question INT NOT NULL,
  id_option INT NULL,
  UNIQUE KEY uq_answer_attempt_question(id_attempt,id_question),
  CONSTRAINT fk_answer_attempt FOREIGN KEY(id_attempt) REFERENCES attempts(id_attempt) ON DELETE CASCADE,
  CONSTRAINT fk_answer_question FOREIGN KEY(id_question) REFERENCES questions(id_question) ON DELETE CASCADE,
  CONSTRAINT fk_answer_option FOREIGN KEY(id_option) REFERENCES question_options(id_option) ON DELETE SET NULL
) ENGINE=InnoDB;


-- Akun awal administrator dibuat hanya jika belum ada.
INSERT IGNORE INTO users(nama,username,password)
VALUES('Administrator','admin','admin123');
INSERT IGNORE INTO admin(id_user)
SELECT id_user FROM users WHERE username='admin';
